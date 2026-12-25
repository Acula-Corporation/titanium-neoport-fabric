package com.acula.neoport.transfer;

import com.acula.neoport.neoforge.capabilities.Capabilities;
import com.acula.neoport.neoforge.fluids.FluidStack;
import com.acula.neoport.neoforge.fluids.capability.IFluidHandler;
import com.acula.neoport.neoforge.fluids.capability.IFluidHandlerItem;
import com.google.common.collect.MapMaker;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Translates between {@link IFluidHandler}, which counts in millibuckets, and Fabric's {@code Storage<FluidVariant>},
 * which counts in droplets. Only whole millibuckets are ever moved.
 */
public final class FluidBridge {
    public static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000;

    private static final Map<Object, Pending> PENDING = new MapMaker().weakKeys().makeMap();

    private FluidBridge() {}

    public static FluidVariant toVariant(FluidStack stack) {
        return stack.isEmpty() ? FluidVariant.blank() : FluidVariant.of(stack.getFluid(), stack.getComponentsPatch());
    }

    public static FluidStack toStack(FluidVariant variant, int amount) {
        return variant.isBlank() || amount <= 0 ? FluidStack.EMPTY : new FluidStack(variant.getFluid().builtInRegistryHolder(), amount, variant.getComponents());
    }

    private static int toMillibuckets(long droplets) {
        return (int) Math.min(Integer.MAX_VALUE, droplets / DROPLETS_PER_MB);
    }

    @Nullable
    public static IFluidHandler findBlock(Level level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Direction side) {
        Storage<FluidVariant> storage = FluidStorage.SIDED.find(level, pos, null, blockEntity, side);
        return storage == null ? null : new StorageFluidHandler(storage);
    }

    @Nullable
    public static IFluidHandlerItem findItem(ItemStack stack) {
        StackSlot slot = new StackSlot(stack.copyWithCount(1));
        Storage<FluidVariant> storage = ContainerItemContext.ofSingleSlot(slot).find(FluidStorage.ITEM);
        return storage == null ? null : new StorageFluidHandlerItem(slot);
    }

    public static void exposeBlockEntity(BlockEntityType<?> type) {
        FluidStorage.SIDED.registerForBlockEntity((blockEntity, side) -> {
            IFluidHandler handler = Capabilities.FluidHandler.BLOCK.getOwn(blockEntity, side);
            return handler == null ? null : new HandlerStorage(handler);
        }, type);
    }

    public static void exposeItem(Item item) {
        FluidStorage.ITEM.registerForItems((stack, context) -> Capabilities.FluidHandler.ITEM.getOwn(stack, null) == null ? null : new ItemHandlerStorage(context), item);
    }

    /** See the item bridge: changes are simulated in the transaction and executed when it commits. */
    private static final class Pending extends SnapshotParticipant<Pending.State> {
        /** A positive amount waits to be filled, a negative one to be drained. */
        private record State(IFluidHandler handler, FluidVariant variant, int amount) {}

        private static final State NOTHING = new State(null, FluidVariant.blank(), 0);
        private State state = NOTHING;

        @Override
        protected State createSnapshot() {
            return this.state;
        }

        @Override
        protected void readSnapshot(State snapshot) {
            this.state = snapshot;
        }

        void change(State state, TransactionContext transaction) {
            this.updateSnapshots(transaction);
            this.state = state;
        }

        @Override
        protected void onFinalCommit() {
            State done = this.state;
            this.state = NOTHING;
            if (done.amount > 0) done.handler.fill(toStack(done.variant, done.amount), IFluidHandler.FluidAction.EXECUTE);
            if (done.amount < 0) done.handler.drain(toStack(done.variant, -done.amount), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** One tank of a handler; the pending change is not reflected in the reported amount of a multi tank handler. */
    private record TankView(Storage<FluidVariant> storage, FluidStack fluid, int capacity, int pending) implements StorageView<FluidVariant> {
        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            return this.storage.extract(resource, maxAmount, transaction);
        }

        @Override
        public boolean isResourceBlank() {
            return this.getAmount() == 0;
        }

        @Override
        public FluidVariant getResource() {
            return this.isResourceBlank() ? FluidVariant.blank() : toVariant(this.fluid);
        }

        @Override
        public long getAmount() {
            return this.fluid.isEmpty() ? 0 : Math.max(0, this.fluid.getAmount() + this.pending) * DROPLETS_PER_MB;
        }

        @Override
        public long getCapacity() {
            return this.capacity * DROPLETS_PER_MB;
        }
    }

    private static Iterator<StorageView<FluidVariant>> views(Storage<FluidVariant> storage, IFluidHandler handler, FluidVariant pendingVariant, int pending) {
        List<StorageView<FluidVariant>> views = new ArrayList<>();
        for (int i = 0; i < handler.getTanks(); i++) {
            FluidStack fluid = handler.getFluidInTank(i);
            int change = 0;
            if (pending != 0 && toVariant(fluid).equals(pendingVariant)) {
                change = pending;
                pending = 0;
            }
            views.add(new TankView(storage, fluid, handler.getTankCapacity(i), change));
        }
        return views.iterator();
    }

    private static final class HandlerStorage implements Storage<FluidVariant> {
        private final IFluidHandler handler;
        private final Pending pending;

        private HandlerStorage(IFluidHandler handler) {
            this.handler = handler;
            Object key = handler instanceof TransactionKeyed keyed ? keyed.transactionKey() : handler;
            this.pending = PENDING.computeIfAbsent(key, unused -> new Pending());
        }

        @Override
        public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            Pending.State state = this.pending.state;
            int amount = toMillibuckets(maxAmount);
            if (resource.isBlank() || amount <= 0 || state.amount < 0) return 0;
            if (state.amount > 0 && !state.variant.equals(resource)) return 0;
            int total = (int) Math.min(Integer.MAX_VALUE, (long) state.amount + amount);
            int accepted = this.handler.fill(toStack(resource, total), IFluidHandler.FluidAction.SIMULATE) - state.amount;
            if (accepted <= 0) return 0;
            this.pending.change(new Pending.State(this.handler, resource, state.amount + accepted), transaction);
            return accepted * DROPLETS_PER_MB;
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            Pending.State state = this.pending.state;
            int amount = toMillibuckets(maxAmount);
            if (resource.isBlank() || amount <= 0 || state.amount > 0) return 0;
            if (state.amount < 0 && !state.variant.equals(resource)) return 0;
            int already = -state.amount;
            int total = (int) Math.min(Integer.MAX_VALUE, (long) already + amount);
            FluidStack drained = this.handler.drain(toStack(resource, total), IFluidHandler.FluidAction.SIMULATE);
            int accepted = drained.getAmount() - already;
            if (accepted <= 0 || !toVariant(drained).equals(resource)) return 0;
            this.pending.change(new Pending.State(this.handler, resource, -(already + accepted)), transaction);
            return accepted * DROPLETS_PER_MB;
        }

        @Override
        public Iterator<StorageView<FluidVariant>> iterator() {
            return views(this, this.handler, this.pending.state.variant, this.pending.state.amount);
        }
    }

    /** Works on a copy of the item and swaps it in, which the item context can undo. */
    private record ItemHandlerStorage(ContainerItemContext context) implements Storage<FluidVariant> {
        @Nullable
        private IFluidHandlerItem open() {
            return this.context.getItemVariant().isBlank() ? null : Capabilities.FluidHandler.ITEM.getOwn(this.context.getItemVariant().toStack(), null);
        }

        @Override
        public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            IFluidHandlerItem handler = this.open();
            int amount = toMillibuckets(maxAmount);
            if (handler == null || resource.isBlank() || amount <= 0) return 0;
            int filled = handler.fill(toStack(resource, amount), IFluidHandler.FluidAction.EXECUTE);
            return this.swap(handler, filled, transaction);
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            IFluidHandlerItem handler = this.open();
            int amount = toMillibuckets(maxAmount);
            if (handler == null || resource.isBlank() || amount <= 0) return 0;
            FluidStack drained = handler.drain(toStack(resource, amount), IFluidHandler.FluidAction.EXECUTE);
            return this.swap(handler, drained.getAmount(), transaction);
        }

        private long swap(IFluidHandlerItem handler, int moved, TransactionContext transaction) {
            if (moved <= 0) return 0;
            return this.context.exchange(ItemVariant.of(handler.getContainer()), 1, transaction) == 1 ? moved * DROPLETS_PER_MB : 0;
        }

        @Override
        public Iterator<StorageView<FluidVariant>> iterator() {
            IFluidHandlerItem handler = this.open();
            return handler == null ? List.<StorageView<FluidVariant>>of().iterator() : views(this, handler, FluidVariant.blank(), 0);
        }
    }

    /** Presents a Fabric storage as a fluid handler. */
    private static class StorageFluidHandler implements IFluidHandler {
        @Nullable
        private final Storage<FluidVariant> storage;

        private StorageFluidHandler(@Nullable Storage<FluidVariant> storage) {
            this.storage = storage;
        }

        @Nullable
        protected Storage<FluidVariant> storage() {
            return this.storage;
        }

        private List<StorageView<FluidVariant>> tanks() {
            List<StorageView<FluidVariant>> tanks = new ArrayList<>();
            Storage<FluidVariant> storage = this.storage();
            if (storage != null) storage.forEach(tanks::add);
            return tanks;
        }

        @Override
        public int getTanks() {
            return this.tanks().size();
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            List<StorageView<FluidVariant>> tanks = this.tanks();
            return tank >= tanks.size() ? FluidStack.EMPTY : toStack(tanks.get(tank).getResource(), toMillibuckets(tanks.get(tank).getAmount()));
        }

        @Override
        public int getTankCapacity(int tank) {
            List<StorageView<FluidVariant>> tanks = this.tanks();
            return tank >= tanks.size() ? 0 : toMillibuckets(tanks.get(tank).getCapacity());
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return true;
        }

        /** Moves as many whole millibuckets as the storage takes. */
        private int move(FluidVariant variant, int amount, boolean insert, FluidAction action) {
            Storage<FluidVariant> storage = this.storage();
            if (storage == null || variant.isBlank()) return 0;
            for (int attempt = 0; attempt < 2 && amount > 0; attempt++) {
                try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
                    long droplets = amount * DROPLETS_PER_MB;
                    long moved = insert ? storage.insert(variant, droplets, transaction) : storage.extract(variant, droplets, transaction);
                    if (moved % DROPLETS_PER_MB == 0) {
                        if (action.execute()) transaction.commit();
                        return toMillibuckets(moved);
                    }
                    amount = toMillibuckets(moved);
                }
            }
            return 0;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return resource.isEmpty() ? 0 : this.move(toVariant(resource), resource.getAmount(), true, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return resource.isEmpty() ? FluidStack.EMPTY : resource.copyWithAmount(this.move(toVariant(resource), resource.getAmount(), false, action));
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (StorageView<FluidVariant> tank : this.tanks()) {
                if (tank.isResourceBlank()) continue;
                FluidVariant variant = tank.getResource();
                int drained = this.move(variant, maxDrain, false, action);
                if (drained > 0) return toStack(variant, drained);
            }
            return FluidStack.EMPTY;
        }
    }

    private static final class StorageFluidHandlerItem extends StorageFluidHandler implements IFluidHandlerItem {
        private final StackSlot slot;

        private StorageFluidHandlerItem(StackSlot slot) {
            super(null);
            this.slot = slot;
        }

        @Nullable
        @Override
        protected Storage<FluidVariant> storage() {
            return ContainerItemContext.ofSingleSlot(this.slot).find(FluidStorage.ITEM);
        }

        @Override
        public ItemStack getContainer() {
            return this.slot.getStack();
        }
    }
}

package com.acula.neoport.transfer;

import com.acula.neoport.neoforge.capabilities.Capabilities;
import com.acula.neoport.neoforge.items.IItemHandler;
import com.google.common.collect.MapMaker;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedSlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Translates between {@link IItemHandler} and Fabric's {@code Storage<ItemVariant>}. */
public final class ItemBridge {
    /** Pending changes by the inventory that owns the slot. */
    private static final Map<Object, Map<Integer, PendingSlot>> PENDING = new MapMaker().weakKeys().makeMap();

    private ItemBridge() {}

    @Nullable
    public static IItemHandler findBlock(Level level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Direction side) {
        Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, pos, null, blockEntity, side);
        return storage == null ? null : new StorageItemHandler(storage);
    }

    public static void exposeBlockEntity(BlockEntityType<?> type) {
        ItemStorage.SIDED.registerForBlockEntity((blockEntity, side) -> {
            IItemHandler handler = Capabilities.ItemHandler.BLOCK.getOwn(blockEntity, side);
            return handler == null ? null : toStorage(handler);
        }, type);
    }

    public static SlottedStorage<ItemVariant> toStorage(IItemHandler handler) {
        List<SingleSlotStorage<ItemVariant>> slots = new ArrayList<>(handler.getSlots());
        for (int i = 0; i < handler.getSlots(); i++) slots.add(new HandlerSlot(handler, i));
        return new CombinedSlottedStorage<>(slots);
    }

    /**
     * An item handler can simulate but not undo a change. So within a transaction every change is only simulated,
     * together with everything that is already pending for that slot, and it is executed when the transaction commits.
     */
    private static final class PendingSlot extends SnapshotParticipant<PendingSlot.State> {
        /** A positive amount waits to be inserted, a negative one to be extracted. */
        private record State(IItemHandler handler, int slot, ItemVariant variant, int amount) {}

        private static final State NOTHING = new State(null, 0, ItemVariant.blank(), 0);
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
            if (done.amount > 0) done.handler.insertItem(done.slot, done.variant.toStack(done.amount), false);
            if (done.amount < 0) done.handler.extractItem(done.slot, -done.amount, false);
        }
    }

    private static final class HandlerSlot implements SingleSlotStorage<ItemVariant> {
        private final IItemHandler handler;
        private final int slot;
        private final PendingSlot pending;

        private HandlerSlot(IItemHandler handler, int slot) {
            this.handler = handler;
            this.slot = slot;
            Object owner = handler instanceof SlotMapped mapped ? mapped.slotOwner(slot) : handler;
            int ownerSlot = handler instanceof SlotMapped mapped ? mapped.ownerSlot(slot) : slot;
            this.pending = PENDING.computeIfAbsent(owner, key -> new java.util.concurrent.ConcurrentHashMap<>()).computeIfAbsent(ownerSlot, key -> new PendingSlot());
        }

        @Override
        public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            PendingSlot.State state = this.pending.state;
            if (resource.isBlank() || maxAmount <= 0 || state.amount < 0) return 0;
            if (state.amount > 0 && !state.variant.equals(resource)) return 0;
            int total = (int) Math.min(Integer.MAX_VALUE, state.amount + maxAmount);
            ItemStack rest = this.handler.insertItem(this.slot, resource.toStack(total), true);
            int accepted = total - rest.getCount() - state.amount;
            if (accepted <= 0) return 0;
            this.pending.change(new PendingSlot.State(this.handler, this.slot, resource, state.amount + accepted), transaction);
            return accepted;
        }

        @Override
        public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            PendingSlot.State state = this.pending.state;
            if (resource.isBlank() || maxAmount <= 0 || state.amount > 0) return 0;
            if (!resource.matches(this.handler.getStackInSlot(this.slot))) return 0;
            int already = -state.amount;
            int total = (int) Math.min(Integer.MAX_VALUE, already + maxAmount);
            ItemStack extracted = this.handler.extractItem(this.slot, total, true);
            int accepted = extracted.getCount() - already;
            if (accepted <= 0 || !resource.matches(extracted)) return 0;
            this.pending.change(new PendingSlot.State(this.handler, this.slot, resource, -(already + accepted)), transaction);
            return accepted;
        }

        @Override
        public boolean isResourceBlank() {
            return this.getResource().isBlank();
        }

        @Override
        public ItemVariant getResource() {
            if (this.pending.state.amount > 0) return this.pending.state.variant;
            return this.getAmount() == 0 ? ItemVariant.blank() : ItemVariant.of(this.handler.getStackInSlot(this.slot));
        }

        @Override
        public long getAmount() {
            return Math.max(0, this.handler.getStackInSlot(this.slot).getCount() + this.pending.state.amount);
        }

        @Override
        public long getCapacity() {
            ItemStack stack = this.handler.getStackInSlot(this.slot);
            int limit = this.handler.getSlotLimit(this.slot);
            return stack.isEmpty() ? limit : Math.max(stack.getCount(), Math.min(limit, limit > 64 ? limit : stack.getMaxStackSize()));
        }
    }

    /** Presents a Fabric storage as an item handler. */
    private static final class StorageItemHandler implements IItemHandler {
        private final Storage<ItemVariant> storage;
        private final List<StorageView<ItemVariant>> views = new ArrayList<>();
        /** Storages without fixed slots get one more, always empty slot that new items can go to. */
        private final boolean extraSlot;

        private StorageItemHandler(Storage<ItemVariant> storage) {
            this.storage = storage;
            if (storage instanceof SlottedStorage<ItemVariant> slotted) {
                for (int i = 0; i < slotted.getSlotCount(); i++) this.views.add(slotted.getSlot(i));
                this.extraSlot = false;
            } else {
                for (StorageView<ItemVariant> view : storage) this.views.add(view);
                this.extraSlot = storage.supportsInsertion();
            }
        }

        @Override
        public int getSlots() {
            return this.views.size() + (this.extraSlot ? 1 : 0);
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            if (slot >= this.views.size()) return ItemStack.EMPTY;
            StorageView<ItemVariant> view = this.views.get(slot);
            return view.isResourceBlank() ? ItemStack.EMPTY : view.getResource().toStack((int) Math.min(Integer.MAX_VALUE, view.getAmount()));
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty()) return ItemStack.EMPTY;
            try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
                Storage<ItemVariant> target = slot < this.views.size() && this.views.get(slot) instanceof SingleSlotStorage<ItemVariant> single ? single : this.storage;
                long inserted = target.insert(ItemVariant.of(stack), stack.getCount(), transaction);
                if (!simulate) transaction.commit();
                return inserted == 0 ? stack : stack.copyWithCount(stack.getCount() - (int) inserted);
            }
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0 || slot >= this.views.size()) return ItemStack.EMPTY;
            StorageView<ItemVariant> view = this.views.get(slot);
            if (view.isResourceBlank()) return ItemStack.EMPTY;
            ItemVariant variant = view.getResource();
            try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
                long extracted = view.extract(variant, Math.min(amount, variant.toStack().getMaxStackSize()), transaction);
                if (!simulate) transaction.commit();
                return extracted == 0 ? ItemStack.EMPTY : variant.toStack((int) extracted);
            }
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot >= this.views.size() ? 64 : (int) Math.min(Integer.MAX_VALUE, this.views.get(slot).getCapacity());
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return true;
        }
    }
}

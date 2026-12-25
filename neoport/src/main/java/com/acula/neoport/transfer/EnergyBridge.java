package com.acula.neoport.transfer;

import com.acula.neoport.neoforge.capabilities.Capabilities;
import com.acula.neoport.neoforge.energy.IEnergyStorage;
import com.google.common.collect.MapMaker;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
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
import team.reborn.energy.api.EnergyStorage;

import java.util.Map;

/** Translates between {@link IEnergyStorage} and the Team Reborn energy API; one FE equals one E. */
public final class EnergyBridge {
    private static final Map<IEnergyStorage, Pending> PENDING = new MapMaker().weakKeys().makeMap();

    private EnergyBridge() {}

    private static int clamp(long amount) {
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, amount));
    }

    @Nullable
    public static IEnergyStorage findBlock(Level level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Direction side) {
        EnergyStorage storage = EnergyStorage.SIDED.find(level, pos, null, blockEntity, side);
        return storage == null ? null : new StorageEnergy(storage);
    }

    @Nullable
    public static IEnergyStorage findItem(ItemStack stack) {
        EnergyStorage storage = ContainerItemContext.ofSingleSlot(new InPlaceSlot(stack)).find(EnergyStorage.ITEM);
        return storage == null ? null : new StorageEnergy(storage);
    }

    public static void exposeBlockEntity(BlockEntityType<?> type) {
        EnergyStorage.SIDED.registerForBlockEntity((blockEntity, side) -> {
            IEnergyStorage energy = Capabilities.EnergyStorage.BLOCK.getOwn(blockEntity, side);
            return energy == null ? null : new HandlerStorage(energy, PENDING.computeIfAbsent(energy, key -> new Pending()));
        }, type);
    }

    public static void exposeItem(Item item) {
        EnergyStorage.ITEM.registerForItems((stack, context) -> Capabilities.EnergyStorage.ITEM.getOwn(stack, null) == null ? null : new ItemStorage(context), item);
    }

    /** See the item bridge: changes are simulated in the transaction and executed when it commits. */
    private static final class Pending extends SnapshotParticipant<Pending.State> {
        private record State(@Nullable IEnergyStorage energy, int amount) {}

        private static final State NOTHING = new State(null, 0);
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
            if (done.amount > 0) done.energy.receiveEnergy(done.amount, false);
            if (done.amount < 0) done.energy.extractEnergy(-done.amount, false);
        }
    }

    private record HandlerStorage(IEnergyStorage energy, Pending pending) implements EnergyStorage {
        @Override
        public boolean supportsInsertion() {
            return this.energy.canReceive();
        }

        @Override
        public boolean supportsExtraction() {
            return this.energy.canExtract();
        }

        @Override
        public long insert(long maxAmount, TransactionContext transaction) {
            int already = this.pending.state.amount;
            if (already < 0 || maxAmount <= 0) return 0;
            int accepted = this.energy.receiveEnergy(clamp(already + maxAmount), true) - already;
            if (accepted <= 0) return 0;
            this.pending.change(new Pending.State(this.energy, already + accepted), transaction);
            return accepted;
        }

        @Override
        public long extract(long maxAmount, TransactionContext transaction) {
            int already = -this.pending.state.amount;
            if (already < 0 || maxAmount <= 0) return 0;
            int accepted = this.energy.extractEnergy(clamp(already + maxAmount), true) - already;
            if (accepted <= 0) return 0;
            this.pending.change(new Pending.State(this.energy, -(already + accepted)), transaction);
            return accepted;
        }

        @Override
        public long getAmount() {
            return Math.max(0L, (long) this.energy.getEnergyStored() + this.pending.state.amount);
        }

        @Override
        public long getCapacity() {
            return Math.max(this.getAmount(), this.energy.getMaxEnergyStored());
        }
    }

    /** Works on a copy of the item and swaps it in, which the item context can undo. */
    private record ItemStorage(ContainerItemContext context) implements EnergyStorage {
        private long move(long maxAmount, boolean insert, TransactionContext transaction) {
            if (this.context.getItemVariant().isBlank() || maxAmount <= 0) return 0;
            ItemStack stack = this.context.getItemVariant().toStack();
            IEnergyStorage energy = Capabilities.EnergyStorage.ITEM.getOwn(stack, null);
            if (energy == null) return 0;
            int moved = insert ? energy.receiveEnergy(clamp(maxAmount), false) : energy.extractEnergy(clamp(maxAmount), false);
            return moved > 0 && this.context.exchange(ItemVariant.of(stack), 1, transaction) == 1 ? moved : 0;
        }

        @Nullable
        private IEnergyStorage open() {
            return this.context.getItemVariant().isBlank() ? null : Capabilities.EnergyStorage.ITEM.getOwn(this.context.getItemVariant().toStack(), null);
        }

        @Override
        public long insert(long maxAmount, TransactionContext transaction) {
            return this.move(maxAmount, true, transaction);
        }

        @Override
        public long extract(long maxAmount, TransactionContext transaction) {
            return this.move(maxAmount, false, transaction);
        }

        @Override
        public long getAmount() {
            IEnergyStorage energy = this.open();
            return energy == null ? 0 : energy.getEnergyStored();
        }

        @Override
        public long getCapacity() {
            IEnergyStorage energy = this.open();
            return energy == null ? 0 : Math.max(energy.getEnergyStored(), energy.getMaxEnergyStored());
        }
    }

    private record StorageEnergy(EnergyStorage storage) implements IEnergyStorage {
        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
                long moved = this.storage.insert(Math.max(0, toReceive), transaction);
                if (!simulate) transaction.commit();
                return (int) moved;
            }
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
                long moved = this.storage.extract(Math.max(0, toExtract), transaction);
                if (!simulate) transaction.commit();
                return (int) moved;
            }
        }

        @Override
        public int getEnergyStored() {
            return clamp(this.storage.getAmount());
        }

        @Override
        public int getMaxEnergyStored() {
            return clamp(this.storage.getCapacity());
        }

        @Override
        public boolean canExtract() {
            return this.storage.supportsExtraction();
        }

        @Override
        public boolean canReceive() {
            return this.storage.supportsInsertion();
        }
    }

    /** NeoForge changes the energy of a stack in place, so the result is written back to the original stack. */
    private static final class InPlaceSlot extends StackSlot {
        private final ItemStack original;

        private InPlaceSlot(ItemStack original) {
            super(original.copyWithCount(1));
            this.original = original;
        }

        @Override
        protected boolean canInsert(ItemVariant variant) {
            return variant.isOf(this.original.getItem());
        }

        @Override
        protected void onFinalCommit() {
            this.original.components.restorePatch(this.getStack().getComponentsPatch());
        }
    }
}

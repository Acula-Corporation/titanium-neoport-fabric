package com.acula.neoport.neoforge.capabilities;

import com.acula.neoport.neoforge.energy.IEnergyStorage;
import com.acula.neoport.neoforge.fluids.capability.IFluidHandler;
import com.acula.neoport.neoforge.fluids.capability.IFluidHandlerItem;
import com.acula.neoport.neoforge.fluids.capability.wrappers.FluidBucketWrapper;
import com.acula.neoport.neoforge.items.IItemHandler;
import com.acula.neoport.neoforge.items.wrapper.InvWrapper;
import com.acula.neoport.neoforge.items.wrapper.PlayerInvWrapper;
import com.acula.neoport.transfer.EnergyBridge;
import com.acula.neoport.transfer.FluidBridge;
import com.acula.neoport.transfer.ItemBridge;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

public final class Capabilities {
    public static final class EnergyStorage {
        public static final BlockCapability<IEnergyStorage, @Nullable Direction> BLOCK = BlockCapability.createSided(create("energy"), IEnergyStorage.class, EnergyBridge::findBlock);
        public static final EntityCapability<IEnergyStorage, @Nullable Direction> ENTITY = new EntityCapability<>(create("energy"), IEnergyStorage.class, (entity, side) -> null);
        public static final ItemCapability<IEnergyStorage, Void> ITEM = ItemCapability.createVoid(create("energy"), IEnergyStorage.class, EnergyBridge::findItem);

        private EnergyStorage() {}
    }

    public static final class FluidHandler {
        public static final BlockCapability<IFluidHandler, @Nullable Direction> BLOCK = BlockCapability.createSided(create("fluid_handler"), IFluidHandler.class, FluidBridge::findBlock);
        public static final EntityCapability<IFluidHandler, @Nullable Direction> ENTITY = new EntityCapability<>(create("fluid_handler"), IFluidHandler.class, (entity, side) -> null);
        public static final ItemCapability<IFluidHandlerItem, Void> ITEM = ItemCapability.createVoid(create("fluid_handler"), IFluidHandlerItem.class, stack -> {
            if (stack.getItem() instanceof BucketItem || stack.is(Items.MILK_BUCKET)) return new FluidBucketWrapper(stack);
            return FluidBridge.findItem(stack);
        });

        private FluidHandler() {}
    }

    public static final class ItemHandler {
        public static final BlockCapability<IItemHandler, @Nullable Direction> BLOCK = BlockCapability.createSided(create("item_handler"), IItemHandler.class, ItemBridge::findBlock);
        /** The whole inventory of an entity. */
        public static final EntityCapability<IItemHandler, Void> ENTITY = new EntityCapability<>(create("item_handler"), IItemHandler.class, (entity, unused) -> findEntityInventory(entity));
        /** The inventory that automation may use, for example of a chest minecart. */
        public static final EntityCapability<IItemHandler, @Nullable Direction> ENTITY_AUTOMATION = new EntityCapability<>(create("item_handler_automation"), IItemHandler.class,
                (entity, side) -> entity instanceof Player ? null : findEntityInventory(entity));
        public static final ItemCapability<IItemHandler, Void> ITEM = ItemCapability.createVoid(create("item_handler"), IItemHandler.class);

        private ItemHandler() {}
    }

    private Capabilities() {}

    @Nullable
    private static IItemHandler findEntityInventory(Entity entity) {
        if (entity instanceof Player player) return new PlayerInvWrapper(player.getInventory());
        if (entity instanceof Container container) return new InvWrapper(container);
        return null;
    }

    private static ResourceLocation create(String path) {
        return ResourceLocation.fromNamespaceAndPath("neoport", path);
    }
}

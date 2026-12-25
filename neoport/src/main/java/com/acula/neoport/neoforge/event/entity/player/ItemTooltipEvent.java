package com.acula.neoport.neoforge.event.entity.player;

import com.acula.neoport.bus.api.Event;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class ItemTooltipEvent extends Event {
    private final ItemStack itemStack;
    private final List<Component> toolTip;

    public ItemTooltipEvent(ItemStack itemStack, List<Component> toolTip) {
        this.itemStack = itemStack;
        this.toolTip = toolTip;
    }

    public ItemStack getItemStack() {
        return this.itemStack;
    }

    public List<Component> getToolTip() {
        return this.toolTip;
    }
}

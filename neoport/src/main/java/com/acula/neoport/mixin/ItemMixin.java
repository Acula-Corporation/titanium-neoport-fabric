package com.acula.neoport.mixin;

import com.acula.neoport.neoforge.common.extensions.IItemExtension;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Item.class)
public abstract class ItemMixin implements IItemExtension {
}

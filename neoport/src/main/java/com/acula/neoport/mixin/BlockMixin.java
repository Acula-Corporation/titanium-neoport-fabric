package com.acula.neoport.mixin;

import com.acula.neoport.neoforge.common.extensions.IBlockExtension;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Block.class)
public abstract class BlockMixin implements IBlockExtension {
}

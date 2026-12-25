package com.acula.neoport.mixin;

import com.acula.neoport.neoforge.common.extensions.IBlockEntityExtension;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin implements IBlockEntityExtension {
}

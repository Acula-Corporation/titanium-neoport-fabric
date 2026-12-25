package com.acula.neoport.mixin;

import com.acula.neoport.neoforge.common.extensions.ILevelExtension;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Level.class)
public abstract class LevelMixin implements ILevelExtension {
}

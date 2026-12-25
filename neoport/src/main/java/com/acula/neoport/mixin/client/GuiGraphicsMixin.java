package com.acula.neoport.mixin.client;

import com.acula.neoport.neoforge.client.extensions.IGuiGraphicsExtension;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin implements IGuiGraphicsExtension {
}

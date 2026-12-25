package com.acula.neoport.neoforge.client.extensions;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import org.jetbrains.annotations.Nullable;

public interface IGuiGraphicsExtension {
    /** Draws text at a position between two pixels. */
    default int drawString(Font font, @Nullable String text, float x, float y, int color, boolean dropShadow) {
        if (text == null) return 0;
        GuiGraphics self = (GuiGraphics) this;
        int width = font.drawInBatch(text, x, y, color, dropShadow, self.pose().last().pose(), self.bufferSource(), Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT, font.isBidirectional());
        self.flush();
        return width;
    }
}

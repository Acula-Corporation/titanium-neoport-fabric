package com.acula.neoport.mixin.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderSystem.class, remap = false)
public abstract class RenderSystemMixin {
    @Unique
    private static final float[] NEOPORT$OPAQUE = {0, 0, 0, 1};

    /**
     * Makes the finished frame opaque. The game itself leaves an alpha of 0 in the window, and Sodium copies the one
     * of the world or shader pack there. Some desktops blend the window with it, which shows what is behind the game.
     */
    @Inject(method = "flipFrame", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwSwapBuffers(J)V"))
    private static void neoport$opaqueWindow(long window, CallbackInfo callback) {
        boolean scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        if (scissor) GlStateManager._disableScissorTest();
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, 0);
        GlStateManager._colorMask(false, false, false, true);
        GL30.glClearBufferfv(GL11.GL_COLOR, 0, NEOPORT$OPAQUE);
        GlStateManager._colorMask(true, true, true, true);
        if (scissor) GlStateManager._enableScissorTest();
    }
}

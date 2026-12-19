package com.example.autonomous;

import com.example.autonomous.gui.MenuScreen;
import com.example.autonomous.module.Module;
import com.example.autonomous.module.Modules;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

public class AutonomousClient implements ClientModInitializer {
    public static final Logger LOG = LogUtils.getLogger();
    private boolean menuKeyWasDown;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        HudRenderCallback.EVENT.register(this::onHud);
        LOG.info("Autonomous Client loaded, {} modules", Modules.ALL.size());
    }

    private void onTick(MinecraftClient mc) {
        boolean down = GLFW.glfwGetKey(mc.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (down && !menuKeyWasDown && mc.currentScreen == null && mc.player != null) {
            mc.setScreen(new MenuScreen());
        }
        menuKeyWasDown = down;

        if (mc.player == null || mc.world == null) return;

        for (Module m : Modules.ALL) {
            if (!m.isEnabled()) continue;
            try {
                m.onTick();
            } catch (Throwable t) {
                LOG.error("Module {} crashed and was disabled", m.name, t);
                m.setEnabled(false);
            }
        }
    }

    private void onHud(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;

        int y = 5;
        for (Module m : Modules.ALL) {
            if (!m.isEnabled()) continue;
            ctx.drawTextWithShadow(mc.textRenderer, m.name, 5, y, 0xFF55FF55);
            y += 10;
        }

        for (Module m : Modules.ALL) {
            if (!m.isEnabled()) continue;
            try {
                m.onHud(ctx);
            } catch (Throwable t) {
                LOG.error("Module {} HUD crashed and was disabled", m.name, t);
                m.setEnabled(false);
            }
        }
    }
}

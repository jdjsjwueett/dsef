package com.example.autonomous.hud;

import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

public class TargetHud extends HudElement {
    public static final HudElementInfo<TargetHud> INFO = new HudElementInfo<>(
        Hud.GROUP, "target-hud", "Shows HP, armor and held item of the nearest player.", TargetHud::new);

    private static final Color WHITE = new Color(255, 255, 255);
    private static final Color RED = new Color(255, 90, 90);

    public TargetHud() {
        super(INFO);
    }

    @Override
    public void render(HudRenderer renderer) {
        MinecraftClient mc = MinecraftClient.getInstance();
        PlayerEntity target = nearestPlayer(mc);

        String l1;
        String l2;
        String l3;

        if (target == null) {
            l1 = "Target: none";
            l2 = "HP: -   Armor: -";
            l3 = "Item: -";
        } else {
            l1 = target.getName().getString() + "  " + String.format("%.1fm", mc.player.distanceTo(target));
            l2 = String.format("HP: %.1f/%.0f   Armor: %d", target.getHealth(), target.getMaxHealth(), target.getArmor());
            l3 = "Item: " + (target.getMainHandStack().isEmpty() ? "-" : target.getMainHandStack().getName().getString());
        }

        double lineH = renderer.textHeight(true) + 2;
        double w = Math.max(renderer.textWidth(l1, true), Math.max(renderer.textWidth(l2, true), renderer.textWidth(l3, true)));
        setSize(w, lineH * 3);

        renderer.text(l1, x, y, WHITE, true);
        renderer.text(l2, x, y + lineH, target != null && target.getHealth() < 8 ? RED : WHITE, true);
        renderer.text(l3, x, y + lineH * 2, WHITE, true);
    }

    private PlayerEntity nearestPlayer(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return null;
        PlayerEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            double d = mc.player.distanceTo(p);
            if (d < bestDist) {
                bestDist = d;
                best = p;
            }
        }
        return best;
    }
}

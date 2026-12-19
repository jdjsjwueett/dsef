package com.example.autonomous.modules;

import com.example.autonomous.AutonomousAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public class PearlPredictor extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<SettingColor> color = sgGeneral.add(new ColorSetting.Builder()
        .name("color")
        .description("Trajectory color.")
        .defaultValue(new SettingColor(180, 80, 255, 255))
        .build());

    private final Setting<Integer> maxTicks = sgGeneral.add(new IntSetting.Builder()
        .name("max-ticks")
        .description("How many ticks of flight to simulate.")
        .defaultValue(120)
        .min(10)
        .sliderMax(300)
        .build());

    public PearlPredictor() {
        super(AutonomousAddon.CATEGORY, "pearl-predictor", "Draws the flight path and landing point of an ender pearl you are holding.");
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (!mc.player.getMainHandStack().isOf(Items.ENDER_PEARL) && !mc.player.getOffHandStack().isOf(Items.ENDER_PEARL)) return;

        Vec3d pos = mc.player.getLerpedPos(event.tickDelta).add(0, mc.player.getStandingEyeHeight() - 0.1, 0);
        Vec3d pv = mc.player.getVelocity();
        Vec3d vel = mc.player.getRotationVec(event.tickDelta).multiply(1.5)
            .add(pv.x, mc.player.isOnGround() ? 0 : pv.y, pv.z);

        SettingColor c = color.get();

        for (int i = 0; i < maxTicks.get(); i++) {
            Vec3d next = pos.add(vel);

            BlockHitResult hit = mc.world.raycast(new RaycastContext(
                pos, next, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, mc.player));

            if (hit.getType() != HitResult.Type.MISS) {
                Vec3d end = hit.getPos();
                event.renderer.line(pos.x, pos.y, pos.z, end.x, end.y, end.z, c);
                drawMarker(event, end, c);
                return;
            }

            event.renderer.line(pos.x, pos.y, pos.z, next.x, next.y, next.z, c);
            pos = next;
            vel = vel.multiply(0.99).subtract(0, 0.03, 0);
        }
    }

    private void drawMarker(Render3DEvent event, Vec3d p, SettingColor c) {
        double s = 0.3;
        event.renderer.line(p.x - s, p.y, p.z, p.x + s, p.y, p.z, c);
        event.renderer.line(p.x, p.y - s, p.z, p.x, p.y + s, p.z, c);
        event.renderer.line(p.x, p.y, p.z - s, p.x, p.y, p.z + s, c);
    }
}

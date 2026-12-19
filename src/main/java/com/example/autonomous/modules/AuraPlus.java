package com.example.autonomous.modules;

import com.example.autonomous.AutonomousAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.Rotations;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;

import java.util.Set;

public class AuraPlus extends Module {
    public enum SortMode { Closest, LowestHealth }

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Set<EntityType<?>>> entities = sgGeneral.add(new EntityTypeListSetting.Builder()
        .name("entities")
        .description("Which entities to attack.")
        .onlyAttackable()
        .defaultValue(EntityType.PLAYER)
        .build());

    private final Setting<Double> range = sgGeneral.add(new DoubleSetting.Builder()
        .name("range")
        .description("Maximum attack distance.")
        .defaultValue(3.8)
        .min(1.0)
        .sliderMax(6.0)
        .build());

    private final Setting<SortMode> sort = sgGeneral.add(new EnumSetting.Builder<SortMode>()
        .name("priority")
        .description("How to choose between several targets.")
        .defaultValue(SortMode.Closest)
        .build());

    private final Setting<Boolean> rotate = sgGeneral.add(new BoolSetting.Builder()
        .name("rotate")
        .description("Look at the target before hitting.")
        .defaultValue(true)
        .build());

    private final Setting<Boolean> ignoreFriends = sgGeneral.add(new BoolSetting.Builder()
        .name("ignore-friends")
        .description("Never attack players from your friends list.")
        .defaultValue(true)
        .build());

    private final Setting<Boolean> requireSight = sgGeneral.add(new BoolSetting.Builder()
        .name("require-line-of-sight")
        .description("Do not attack through walls.")
        .defaultValue(true)
        .build());

    public AuraPlus() {
        super(AutonomousAddon.CATEGORY, "aura-plus", "Attacks nearby entities when the attack cooldown is full.");
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (!mc.player.isAlive() || mc.player.isUsingItem()) return;
        if (mc.player.getAttackCooldownProgress(0.5f) < 1.0f) return;

        Entity target = findTarget();
        if (target == null) return;

        if (rotate.get()) {
            Rotations.rotate(Rotations.getYaw(target), Rotations.getPitch(target), () -> attack(target));
        } else {
            attack(target);
        }
    }

    private Entity findTarget() {
        Entity best = null;
        double bestScore = Double.MAX_VALUE;

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity living)) continue;
            if (e == mc.player || !living.isAlive()) continue;
            if (!entities.get().contains(e.getType())) continue;
            if (mc.player.distanceTo(e) > range.get()) continue;
            if (ignoreFriends.get() && e instanceof PlayerEntity p && Friends.get().isFriend(p)) continue;
            if (requireSight.get() && !mc.player.canSee(e)) continue;

            double score = sort.get() == SortMode.Closest ? mc.player.distanceTo(e) : living.getHealth();
            if (score < bestScore) {
                bestScore = score;
                best = e;
            }
        }
        return best;
    }

    private void attack(Entity target) {
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    @Override
    public String getInfoString() {
        return sort.get().name();
    }
}

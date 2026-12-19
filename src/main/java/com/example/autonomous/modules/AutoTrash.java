package com.example.autonomous.modules;

import com.example.autonomous.AutonomousAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

import java.util.List;

public class AutoTrash extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<List<Item>> items = sgGeneral.add(new ItemListSetting.Builder()
        .name("items")
        .description("Items that get dropped from your inventory.")
        .defaultValue(Items.ROTTEN_FLESH, Items.SPIDER_EYE, Items.POISONOUS_POTATO, Items.COBBLESTONE)
        .build());

    private final Setting<Integer> delay = sgGeneral.add(new IntSetting.Builder()
        .name("delay")
        .description("Ticks between drops.")
        .defaultValue(4)
        .min(0)
        .sliderMax(20)
        .build());

    private int timer;

    public AutoTrash() {
        super(AutonomousAddon.CATEGORY, "auto-trash", "Drops unwanted items from your inventory automatically.");
    }

    @Override
    public void onActivate() {
        timer = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.interactionManager == null) return;
        if (mc.currentScreen != null) return;

        if (timer > 0) {
            timer--;
            return;
        }

        ScreenHandler handler = mc.player.playerScreenHandler;
        // Slots 9..35 = main inventory, 36..44 = hotbar.
        for (int i = 9; i <= 44; i++) {
            ItemStack stack = handler.getSlot(i).getStack();
            if (stack.isEmpty() || !items.get().contains(stack.getItem())) continue;

            // button 1 + THROW drops the whole stack (Ctrl+Q behaviour).
            mc.interactionManager.clickSlot(handler.syncId, i, 1, SlotActionType.THROW, mc.player);
            timer = delay.get();
            return;
        }
    }
}

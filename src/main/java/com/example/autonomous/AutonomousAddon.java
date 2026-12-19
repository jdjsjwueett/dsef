package com.example.autonomous;

import com.example.autonomous.hud.TargetHud;
import com.example.autonomous.modules.AuraPlus;
import com.example.autonomous.modules.AutoTrash;
import com.example.autonomous.modules.PearlPredictor;
import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;

public class AutonomousAddon extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();
    public static final Category CATEGORY = new Category("Autonomous");

    @Override
    public void onInitialize() {
        LOG.info("Autonomous Addon loading");

        Modules.get().add(new AuraPlus());
        Modules.get().add(new AutoTrash());
        Modules.get().add(new PearlPredictor());

        Hud.get().register(TargetHud.INFO);
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "com.example.autonomous";
    }
}

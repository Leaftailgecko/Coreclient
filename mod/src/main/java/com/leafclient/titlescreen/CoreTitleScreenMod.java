package com.coreclient.titlescreen;

import com.coreclient.titlescreen.hud.HudManager;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CoreTitleScreenMod implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("leaf-titlescreen");

    @Override
    public void onInitializeClient() {
        HudManager.init();
        LOGGER.info("Core Client mod loaded — HUD system ready");
    }
}

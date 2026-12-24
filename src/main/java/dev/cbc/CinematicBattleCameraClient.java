package dev.cbc;

import net.fabricmc.api.ClientModInitializer;

public final class CinematicBattleCameraClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModConfig.load();
        KeyInputHandler.register();
    }
}

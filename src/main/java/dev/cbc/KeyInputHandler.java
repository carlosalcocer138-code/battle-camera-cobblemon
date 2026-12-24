package dev.cbc;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;

/**
 * La R es de Cobblemon y aquí no se intercepta.
 * Solo se registra un interruptor opcional, sin tecla asignada.
 */
public final class KeyInputHandler {
    private KeyInputHandler() {}

    public static void register() {
        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.cbc.toggle", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), "category.cbc"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) CameraController.INSTANCE.toggleEnabled();
        });
    }
}

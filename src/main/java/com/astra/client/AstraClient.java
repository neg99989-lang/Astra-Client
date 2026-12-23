
package com.astra.client;

import com.astra.client.gui.ClickGui;
import com.astra.client.modules.AutoSprint;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AstraClient implements ClientModInitializer {

    public static KeyBinding OPEN_GUI;
    public static boolean autoSprint = false;

    @Override
    public void onInitializeClient() {

        OPEN_GUI = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.astra.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            while (OPEN_GUI.wasPressed()) {
                if (client.currentScreen instanceof ClickGui) {
                    client.setScreen(null);
                } else {
                    client.setScreen(new ClickGui());
                }
            }

            AutoSprint.tick(client);
        });
    }
}

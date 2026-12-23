
package com.astra.client.modules;

import com.astra.client.AstraClient;
import net.minecraft.client.MinecraftClient;

public class AutoSprint {

    public static void tick(MinecraftClient client) {

        if (!AstraClient.autoSprint) return;
        if (client.player == null) return;
        if (client.currentScreen != null) return;

        if (client.options.forwardKey.isPressed()
                && !client.options.sneakKey.isPressed()
                && !client.player.isUsingItem()) {

            client.player.setSprinting(true);
        }
    }
}

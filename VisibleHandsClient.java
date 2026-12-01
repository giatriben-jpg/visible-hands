package com.example.visiblehands;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.client.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.TranslatableText;
import org.lwjgl.glfw.GLFW;

public class VisibleHandsClient implements ClientModInitializer {
    public static final String MOD_ID = "visiblehands";
    private static final String CATEGORY = "key.categories.visiblehands";

    private static KeyBinding toggleKey;
    private static KeyBinding reloadKey;

    @Override
    public void onInitializeClient() {
        VisibleHandsConfig.load();

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visiblehands.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                CATEGORY
        ));

        reloadKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visiblehands.reload",
                InputUtil.Type.KEYSYM,
                InputUtil.UNKNOWN_KEY.getCode(),
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                VisibleHandsConfig cfg = VisibleHandsConfig.get();
                cfg.enabled = !cfg.enabled;
                VisibleHandsConfig.save();
                notify(client, cfg.enabled ? "message.visiblehands.enabled" : "message.visiblehands.disabled");
            }
            while (reloadKey.wasPressed()) {
                VisibleHandsConfig.load();
                notify(client, "message.visiblehands.reloaded");
            }
        });
    }

    private static void notify(MinecraftClient client, String translationKey) {
        if (client.player != null) {
            client.player.sendMessage(new TranslatableText(translationKey), true);
        }
    }
}

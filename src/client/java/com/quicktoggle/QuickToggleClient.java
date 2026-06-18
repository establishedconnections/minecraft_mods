package com.quicktoggle;

import com.quicktoggle.config.ConfigManager;
import com.quicktoggle.gui.MainScreen;
import com.quicktoggle.mods.ModManager;
import com.quicktoggle.profiles.ProfileManager;
import com.quicktoggle.restart.RestartManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Client entry point for QuickToggle.
 */
public final class QuickToggleClient implements ClientModInitializer {
    private static KeyMapping openQuickToggleKey;

    @Override
    public void onInitializeClient() {
        QuickToggle.LOGGER.info("Initializing QuickToggle client");

        ConfigManager.getInstance().load();
        ProfileManager.getInstance().load();
        ModManager.getInstance().getDependencyAnalyzer().rebuild();
        RestartManager.getInstance().clearRestartRequired();

        registerHotkey();
    }

    private static void registerHotkey() {
        openQuickToggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.quicktoggle.open",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.quicktoggle"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openQuickToggleKey.consumeClick()) {
                openMainScreen(client);
            }
        });
    }

    /**
     * Opens the QuickToggle main screen.
     *
     * @param client minecraft client instance
     */
    public static void openMainScreen(Minecraft client) {
        client.setScreen(new MainScreen());
    }
}

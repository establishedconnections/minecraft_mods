package com.quicktoggle.integration;

import com.quicktoggle.config.ConfigManager;
import com.quicktoggle.config.QuickToggleConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Cloth Config integration for QuickToggle settings.
 */
public final class ClothConfigIntegration {
    private ClothConfigIntegration() {
    }

    /**
     * Creates a Cloth Config screen backed by {@link QuickToggleConfig}.
     *
     * @param parent parent screen
     * @return config screen or null when Cloth Config is unavailable
     */
    public static Screen createConfigScreen(Screen parent) {
        if (!FabricLoader.getInstance().isModLoaded("cloth-config")) {
            return null;
        }

        QuickToggleConfig config = ConfigManager.getInstance().getConfig();
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("QuickToggle Settings"))
                .setSavingRunnable(ConfigManager.getInstance()::save);

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));

        general.addEntry(entryBuilder.startEnumSelector(
                        Component.translatable("screen.quicktoggle.settings.restart_behavior"),
                        QuickToggleConfig.RestartBehavior.class,
                        config.getRestartBehavior())
                .setDefaultValue(QuickToggleConfig.RestartBehavior.ASK)
                .setSaveConsumer(value -> ConfigManager.getInstance().update(cfg -> cfg.setRestartBehavior(value)))
                .build());

        general.addEntry(entryBuilder.startEnumSelector(
                        Component.translatable("screen.quicktoggle.settings.ui_scale"),
                        QuickToggleConfig.UiScale.class,
                        config.getUiScale())
                .setDefaultValue(QuickToggleConfig.UiScale.AUTO)
                .setSaveConsumer(value -> ConfigManager.getInstance().update(cfg -> cfg.setUiScale(value)))
                .build());

        general.addEntry(entryBuilder.startBooleanToggle(
                        Component.translatable("screen.quicktoggle.settings.favorites_first"),
                        config.isFavoritesFirst())
                .setDefaultValue(true)
                .setSaveConsumer(value -> ConfigManager.getInstance().update(cfg -> cfg.setFavoritesFirst(value)))
                .build());

        general.addEntry(entryBuilder.startBooleanToggle(
                        Component.translatable("screen.quicktoggle.settings.confirm_mod_disable"),
                        config.isConfirmModDisable())
                .setDefaultValue(true)
                .setSaveConsumer(value -> ConfigManager.getInstance().update(cfg -> cfg.setConfirmModDisable(value)))
                .build());

        return builder.build();
    }
}

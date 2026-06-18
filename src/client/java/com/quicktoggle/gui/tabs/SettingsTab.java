package com.quicktoggle.gui.tabs;

import com.quicktoggle.config.ConfigManager;
import com.quicktoggle.config.QuickToggleConfig;
import com.quicktoggle.gui.MainScreen;
import com.quicktoggle.util.LayoutHelper;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.Component;

/**
 * Settings tab for QuickToggle preferences.
 */
public final class SettingsTab extends AbstractTabPanel {
    public SettingsTab(MainScreen screen) {
        super(screen);
    }

    @Override
    public void init() {
        clearWidgets();
        QuickToggleConfig config = ConfigManager.getInstance().getConfig();
        int rowHeight = LayoutHelper.rowHeight(screen, screen.getUiScale());
        int left = contentLeft();
        int width = contentWidth();
        int y = contentTop();

        widgets.add(CycleButton.<QuickToggleConfig.RestartBehavior>builder(value -> Component.literal(formatBehavior(value)))
                .withValues(QuickToggleConfig.RestartBehavior.values())
                .withInitialValue(config.getRestartBehavior())
                .create(left, y, width, rowHeight, Component.translatable("screen.quicktoggle.settings.restart_behavior"),
                        (button, value) -> ConfigManager.getInstance().update(cfg -> cfg.setRestartBehavior(value))));
        y += rowHeight + 4;

        widgets.add(CycleButton.<QuickToggleConfig.UiScale>builder(value -> Component.literal(value.name()))
                .withValues(QuickToggleConfig.UiScale.values())
                .withInitialValue(config.getUiScale())
                .create(left, y, width, rowHeight, Component.translatable("screen.quicktoggle.settings.ui_scale"),
                        (button, value) -> {
                            ConfigManager.getInstance().update(cfg -> cfg.setUiScale(value));
                            screen.reloadLayout();
                        }));
        y += rowHeight + 4;

        widgets.add(CycleButton.<Boolean>builder(value -> Component.literal(String.valueOf(value)))
                .withValues(Boolean.TRUE, Boolean.FALSE)
                .withInitialValue(config.isFavoritesFirst())
                .create(left, y, width, rowHeight, Component.translatable("screen.quicktoggle.settings.favorites_first"),
                        (button, value) -> ConfigManager.getInstance().update(cfg -> cfg.setFavoritesFirst(value))));
        y += rowHeight + 4;

        widgets.add(CycleButton.<Boolean>builder(value -> Component.literal(String.valueOf(value)))
                .withValues(Boolean.TRUE, Boolean.FALSE)
                .withInitialValue(config.isConfirmModDisable())
                .create(left, y, width, rowHeight, Component.translatable("screen.quicktoggle.settings.confirm_mod_disable"),
                        (button, value) -> ConfigManager.getInstance().update(cfg -> cfg.setConfirmModDisable(value))));
        y += rowHeight + 12;

        widgets.add(Button.builder(Component.literal("Open Cloth Config"), button -> screen.openClothConfig())
                .bounds(left, y, width, rowHeight)
                .build());
    }

    private static String formatBehavior(QuickToggleConfig.RestartBehavior behavior) {
        return switch (behavior) {
            case ASK -> "Ask";
            case AUTOMATIC -> "Automatic";
            case MANUAL -> "Manual";
        };
    }
}

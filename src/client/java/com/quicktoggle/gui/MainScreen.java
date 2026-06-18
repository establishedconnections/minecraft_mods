package com.quicktoggle.gui;

import com.quicktoggle.config.ConfigManager;
import com.quicktoggle.config.QuickToggleConfig;
import com.quicktoggle.gui.tabs.AbstractTabPanel;
import com.quicktoggle.gui.tabs.ModsTab;
import com.quicktoggle.gui.tabs.ProfilesTab;
import com.quicktoggle.gui.tabs.ResourcePacksTab;
import com.quicktoggle.gui.tabs.SettingsTab;
import com.quicktoggle.gui.widgets.RestartBannerWidget;
import com.quicktoggle.gui.widgets.TabBarWidget;
import com.quicktoggle.integration.ClothConfigIntegration;
import com.quicktoggle.restart.RestartManager;
import com.quicktoggle.util.LayoutHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Root QuickToggle screen with tabbed navigation.
 */
public final class MainScreen extends Screen {
    private final List<AbstractTabPanel> tabs = List.of(
            new ResourcePacksTab(this),
            new ModsTab(this),
            new ProfilesTab(this),
            new SettingsTab(this)
    );

    private final TabBarWidget tabBar = new TabBarWidget(this, 1.0f);
    private RestartBannerWidget restartBanner;
    private AbstractTabPanel activeTab;
    private float uiScale = 1.0f;
    private int currentTabIndex = 0;

    public MainScreen() {
        super(Component.translatable("screen.quicktoggle.title"));
    }

    @Override
    protected void init() {
        uiScale = resolveUiScale();
        tabBar.buildTabs(List.of(
                Component.translatable("screen.quicktoggle.tab.resource_packs"),
                Component.translatable("screen.quicktoggle.tab.mods"),
                Component.translatable("screen.quicktoggle.tab.profiles"),
                Component.translatable("screen.quicktoggle.tab.settings")
        ), currentTabIndex, index -> {
            currentTabIndex = index;
            activeTab = tabs.get(index);
            activeTab.onShow();
            rebuildTabWidgets();
        }).forEach(this::addRenderableWidget);

        if (RestartManager.getInstance().isRestartRequired()) {
            restartBanner = new RestartBannerWidget(this, uiScale);
            addRenderableWidget(restartBanner.buildApplyButton(button -> {
                RestartManager.RestartResult result = RestartManager.getInstance().applyAndRestart();
                if (!result.successful()) {
                    showWarning(result.message());
                }
            }));
        } else {
            restartBanner = null;
        }

        activeTab = tabs.get(currentTabIndex);
        activeTab.init();
        activeTab.getWidgets().forEach(this::addRenderableWidget);

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(width / 2 - 50, height - LayoutHelper.padding(this, uiScale) - 20, 100, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        super.render(graphics, mouseX, mouseY, delta);

        if (restartBanner != null) {
            restartBanner.render(graphics);
        }
        tabBar.render(graphics);

        int left = getPanelLeft();
        int top = getPanelTop();
        int panelWidth = getPanelWidth();
        int panelHeight = getPanelHeight();
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0x88000000);

        if (activeTab != null) {
            activeTab.render(graphics, mouseX, mouseY, delta);
        }
    }

    /**
     * Rebuilds widgets for the active tab after data changes.
     */
    public void rebuildTabWidgets() {
        if (minecraft != null) {
            clearWidgets();
            init(minecraft, width, height);
        }
    }

    /**
     * Reloads the entire screen layout after settings changes.
     */
    public void reloadLayout() {
        rebuildTabWidgets();
    }

    /**
     * Opens Cloth Config screen when available.
     */
    public void openClothConfig() {
        Screen cloth = ClothConfigIntegration.createConfigScreen(this);
        if (cloth != null) {
            minecraft.setScreen(cloth);
        } else {
            showWarning(Component.literal("Cloth Config is not installed."));
        }
    }

    /**
     * Shows a warning message dialog.
     *
     * @param message warning text
     */
    public void showWarning(Component message) {
        minecraft.setScreen(new ConfirmScreen(
                confirmed -> minecraft.setScreen(this),
                Component.translatable("screen.quicktoggle.warning"),
                message
        ));
    }

    /**
     * Shows a confirmation dialog before executing an action.
     *
     * @param message confirmation message
     * @param onConfirm action to run when confirmed
     */
    public void showConfirm(Component message, Runnable onConfirm) {
        minecraft.setScreen(new ConfirmScreen(
                confirmed -> {
                    if (confirmed) {
                        onConfirm.run();
                    }
                    minecraft.setScreen(this);
                },
                Component.translatable("screen.quicktoggle.confirm"),
                message
        ));
    }

    /**
     * @return screen font renderer
     */
    public Font getFontRenderer() {
        return font;
    }

    /**
     * @return configured UI scale multiplier
     */
    public float getUiScale() {
        return uiScale;
    }

    /**
     * @return left edge of the main content panel
     */
    public int getPanelLeft() {
        return LayoutHelper.contentLeft(this, uiScale);
    }

    /**
     * @return top edge of the main content panel
     */
    public int getPanelTop() {
        int bannerOffset = restartBanner != null ? LayoutHelper.rowHeight(this, uiScale) + LayoutHelper.padding(this, uiScale) : 0;
        return LayoutHelper.contentTop(this, uiScale,
                LayoutHelper.tabHeight(this, uiScale) + LayoutHelper.padding(this, uiScale) * 3 + bannerOffset);
    }

    /**
     * @return width of the main content panel
     */
    public int getPanelWidth() {
        return LayoutHelper.contentWidth(this, uiScale);
    }

    /**
     * @return height of the main content panel
     */
    public int getPanelHeight() {
        return LayoutHelper.contentHeight(this, uiScale,
                LayoutHelper.tabHeight(this, uiScale) + LayoutHelper.padding(this, uiScale) * 3,
                LayoutHelper.padding(this, uiScale) + 28);
    }

    private float resolveUiScale() {
        QuickToggleConfig.UiScale scale = ConfigManager.getInstance().getConfig().getUiScale();
        return scale.multiplier();
    }
}

package com.quicktoggle.gui.tabs;

import com.quicktoggle.gui.MainScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for QuickToggle tab content panels.
 */
public abstract class AbstractTabPanel {
    protected final MainScreen screen;
    protected final List<AbstractWidget> widgets = new ArrayList<>();

    protected AbstractTabPanel(MainScreen screen) {
        this.screen = screen;
    }

    /**
     * Rebuilds tab widgets for the current screen dimensions.
     */
    public abstract void init();

    /**
     * Renders tab content below the tab bar.
     *
     * @param graphics draw context
     * @param mouseX   mouse x
     * @param mouseY   mouse y
     * @param delta    frame delta
     */
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
    }

    /**
     * @return widgets that should be registered on the parent screen
     */
    public List<AbstractWidget> getWidgets() {
        return widgets;
    }

    /**
     * Called when the tab becomes visible.
     */
    public void onShow() {
    }

    protected void clearWidgets() {
        widgets.clear();
    }

    protected int contentTop() {
        return screen.getPanelTop();
    }

    protected int contentLeft() {
        return screen.getPanelLeft();
    }

    protected int contentWidth() {
        return screen.getPanelWidth();
    }

    protected int contentHeight() {
        return screen.getPanelHeight();
    }
}

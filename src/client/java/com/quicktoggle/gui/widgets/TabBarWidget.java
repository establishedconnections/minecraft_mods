package com.quicktoggle.gui.widgets;

import com.quicktoggle.util.LayoutHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Horizontal tab bar for QuickToggle main screen.
 */
public final class TabBarWidget {
    private final Screen screen;
    private final float scale;
    private final List<Button> tabButtons = new ArrayList<>();
    private int selectedIndex;

    public TabBarWidget(Screen screen, float scale) {
        this.screen = screen;
        this.scale = scale;
    }

    /**
     * Builds tab buttons for the provided labels.
     *
     * @param labels tab labels
     * @param initialIndex initially selected tab
     * @param onSelect callback receiving selected tab index
     * @return list of tab buttons to register
     */
    public List<Button> buildTabs(List<Component> labels, int initialIndex, IntConsumer onSelect) {
        tabButtons.clear();
        int tabCount = labels.size();
        int totalWidth = LayoutHelper.contentWidth(screen, scale);
        int tabWidth = Math.max(80, totalWidth / tabCount);
        int left = LayoutHelper.contentLeft(screen, scale);
        int top = LayoutHelper.padding(screen, scale) * 2 + LayoutHelper.rowHeight(screen, scale);
        int height = LayoutHelper.tabHeight(screen, scale);

        for (int index = 0; index < tabCount; index++) {
            final int tabIndex = index;
            Button button = Button.builder(labels.get(index), btn -> {
                selectedIndex = tabIndex;
                onSelect.accept(tabIndex);
            }).bounds(left + index * tabWidth, top, tabWidth - 2, height).build();
            tabButtons.add(button);
        }

        selectedIndex = Math.max(0, Math.min(initialIndex, tabCount - 1));
        return tabButtons;
    }

    /**
     * @return currently selected tab index
     */
    public int getSelectedIndex() {
        return selectedIndex;
    }

    /**
     * Renders tab highlight for the active tab.
     *
     * @param graphics draw context
     */
    public void render(GuiGraphics graphics) {
        if (tabButtons.isEmpty()) {
            return;
        }
        Button selected = tabButtons.get(selectedIndex);
        graphics.fill(selected.getX(), selected.getY() + selected.getHeight() - 2,
                selected.getX() + selected.getWidth(), selected.getY() + selected.getHeight(), 0xFF55AAFF);
    }
}

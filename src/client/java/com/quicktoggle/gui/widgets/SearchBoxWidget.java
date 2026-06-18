package com.quicktoggle.gui.widgets;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

/**
 * Styled search field used across QuickToggle tabs.
 */
public class SearchBoxWidget extends EditBox {
    public SearchBoxWidget(Font font, int x, int y, int width, int height, Component placeholder) {
        super(font, x, y, width, height, placeholder);
        setHint(placeholder);
        setBordered(true);
        setMaxLength(128);
    }
}

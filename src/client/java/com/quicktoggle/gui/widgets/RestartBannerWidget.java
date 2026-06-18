package com.quicktoggle.gui.widgets;

import com.quicktoggle.util.LayoutHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * Banner shown when mod changes require a restart.
 */
public final class RestartBannerWidget {
    private final Screen screen;
    private final float scale;
    private Button applyButton;

    public RestartBannerWidget(Screen screen, float scale) {
        this.screen = screen;
        this.scale = scale;
    }

    /**
     * Builds the apply and restart button for registration on a screen.
     *
     * @param onRestart callback invoked when restart is requested
     * @return apply button widget
     */
    public Button buildApplyButton(Consumer<Button> onRestart) {
        int width = 140;
        int height = LayoutHelper.rowHeight(screen, scale);
        int x = LayoutHelper.contentLeft(screen, scale) + LayoutHelper.contentWidth(screen, scale) - width;
        int y = LayoutHelper.padding(screen, scale);

        applyButton = Button.builder(Component.translatable("screen.quicktoggle.apply_restart"), button -> onRestart.accept(button))
                .bounds(x, y, width, height)
                .build();
        return applyButton;
    }

    /**
     * Renders the restart banner background and message.
     *
     * @param graphics draw context
     */
    public void render(GuiGraphics graphics) {
        int left = LayoutHelper.contentLeft(screen, scale);
        int width = LayoutHelper.contentWidth(screen, scale);
        int top = LayoutHelper.padding(screen, scale);
        int height = LayoutHelper.rowHeight(screen, scale);

        graphics.fill(left, top, left + width, top + height, 0xAA8B0000);
        graphics.drawString(
                Minecraft.getInstance().font,
                Component.translatable("screen.quicktoggle.restart_required"),
                left + 8,
                top + (height - 8) / 2,
                0xFFFFFF
        );
    }
}

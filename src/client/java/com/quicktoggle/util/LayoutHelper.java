package com.quicktoggle.util;

import net.minecraft.client.gui.screens.Screen;

/**
 * Responsive layout helpers for QuickToggle screens.
 * All dimensions are derived from screen size — no hardcoded absolute coordinates.
 */
public final class LayoutHelper {
    private static final float CONTENT_WIDTH_RATIO = 0.72f;
    private static final float MIN_CONTENT_WIDTH = 320f;
    private static final float MAX_CONTENT_WIDTH = 900f;
    private static final int BASE_PADDING = 8;
    private static final int BASE_ROW_HEIGHT = 24;
    private static final int BASE_TAB_HEIGHT = 28;

    private LayoutHelper() {
    }

    /**
     * @param screen active screen
     * @param scale  user UI scale multiplier
     * @return horizontal padding in pixels
     */
    public static int padding(Screen screen, float scale) {
        return Math.round(BASE_PADDING * scaleFactor(screen, scale));
    }

    /**
     * @param screen active screen
     * @param scale  user UI scale multiplier
     * @return standard row height
     */
    public static int rowHeight(Screen screen, float scale) {
        return Math.round(BASE_ROW_HEIGHT * scaleFactor(screen, scale));
    }

    /**
     * @param screen active screen
     * @param scale  user UI scale multiplier
     * @return tab bar height
     */
    public static int tabHeight(Screen screen, float scale) {
        return Math.round(BASE_TAB_HEIGHT * scaleFactor(screen, scale));
    }

    /**
     * @param screen active screen
     * @param scale  user UI scale multiplier
     * @return centered content area width
     */
    public static int contentWidth(Screen screen, float scale) {
        float target = screen.width * CONTENT_WIDTH_RATIO;
        float scaled = target * scale;
        return Math.round(clamp(scaled, MIN_CONTENT_WIDTH, MAX_CONTENT_WIDTH));
    }

    /**
     * @param screen active screen
     * @param scale  user UI scale multiplier
     * @return left edge of centered content area
     */
    public static int contentLeft(Screen screen, float scale) {
        return (screen.width - contentWidth(screen, scale)) / 2;
    }

    /**
     * @param screen active screen
     * @param scale  user UI scale multiplier
     * @param topOffset offset below title/tabs
     * @return top edge of main content panel
     */
    public static int contentTop(Screen screen, float scale, int topOffset) {
        return padding(screen, scale) + topOffset;
    }

    /**
     * @param screen active screen
     * @param scale  user UI scale multiplier
     * @param topOffset offset below title/tabs
     * @param bottomReserve space reserved for footer buttons
     * @return height of scrollable content area
     */
    public static int contentHeight(Screen screen, float scale, int topOffset, int bottomReserve) {
        int top = contentTop(screen, scale, topOffset);
        return Math.max(80, screen.height - top - bottomReserve - padding(screen, scale));
    }

    /**
     * @param screen active screen
     * @param scale  user UI scale multiplier
     * @return number of columns for ultrawide-aware button groups
     */
    public static int buttonColumns(Screen screen, float scale) {
        float aspect = (float) screen.width / Math.max(1, screen.height);
        if (aspect > 2.0f) {
            return 4;
        }
        if (screen.width >= 2560) {
            return 3;
        }
        return 2;
    }

    private static float scaleFactor(Screen screen, float scale) {
        float resolutionBoost = 1.0f;
        if (screen.width >= 3840) {
            resolutionBoost = 1.25f;
        } else if (screen.width >= 2560) {
            resolutionBoost = 1.1f;
        }
        return scale * resolutionBoost;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}

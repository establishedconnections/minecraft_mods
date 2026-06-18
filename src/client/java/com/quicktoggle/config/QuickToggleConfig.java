package com.quicktoggle.config;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Root configuration model persisted to {@code config/quicktoggle/config.json}.
 */
public final class QuickToggleConfig {
    @SerializedName("restartBehavior")
    private RestartBehavior restartBehavior = RestartBehavior.ASK;

    @SerializedName("uiScale")
    private UiScale uiScale = UiScale.AUTO;

    @SerializedName("favoritesFirst")
    private boolean favoritesFirst = true;

    @SerializedName("confirmModDisable")
    private boolean confirmModDisable = true;

    @SerializedName("hotkey")
    private String hotkey = "key.keyboard.right.shift";

    @SerializedName("favoriteResourcePacks")
    private Set<String> favoriteResourcePacks = new HashSet<>();

    @SerializedName("favoriteMods")
    private Set<String> favoriteMods = new HashSet<>();

    public RestartBehavior getRestartBehavior() {
        return restartBehavior;
    }

    public void setRestartBehavior(RestartBehavior restartBehavior) {
        this.restartBehavior = restartBehavior != null ? restartBehavior : RestartBehavior.ASK;
    }

    public UiScale getUiScale() {
        return uiScale;
    }

    public void setUiScale(UiScale uiScale) {
        this.uiScale = uiScale != null ? uiScale : UiScale.AUTO;
    }

    public boolean isFavoritesFirst() {
        return favoritesFirst;
    }

    public void setFavoritesFirst(boolean favoritesFirst) {
        this.favoritesFirst = favoritesFirst;
    }

    public boolean isConfirmModDisable() {
        return confirmModDisable;
    }

    public void setConfirmModDisable(boolean confirmModDisable) {
        this.confirmModDisable = confirmModDisable;
    }

    public String getHotkey() {
        return hotkey;
    }

    public void setHotkey(String hotkey) {
        this.hotkey = hotkey != null ? hotkey : "key.keyboard.right.shift";
    }

    public Set<String> getFavoriteResourcePacks() {
        return favoriteResourcePacks;
    }

    public Set<String> getFavoriteMods() {
        return favoriteMods;
    }

    /**
     * How the mod should handle restart prompts after mod toggles.
     */
    public enum RestartBehavior {
        ASK,
        AUTOMATIC,
        MANUAL
    }

    /**
     * UI scale preference for QuickToggle screens.
     */
    public enum UiScale {
        AUTO,
        SMALL,
        NORMAL,
        LARGE;

        /**
         * @return multiplier applied to layout dimensions
         */
        public float multiplier() {
            return switch (this) {
                case AUTO -> 1.0f;
                case SMALL -> 0.85f;
                case NORMAL -> 1.0f;
                case LARGE -> 1.15f;
            };
        }
    }
}

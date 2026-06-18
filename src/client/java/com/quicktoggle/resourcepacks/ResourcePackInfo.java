package com.quicktoggle.resourcepacks;

import net.minecraft.network.chat.Component;

/**
 * Describes a discovered resource pack and its UI state.
 */
public final class ResourcePackInfo implements Comparable<ResourcePackInfo> {
    private final String id;
    private final Component title;
    private final Component description;
    private final boolean enabled;
    private final int sortIndex;
    private final boolean favorite;

    public ResourcePackInfo(
            String id,
            Component title,
            Component description,
            boolean enabled,
            int sortIndex,
            boolean favorite
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.enabled = enabled;
        this.sortIndex = sortIndex;
        this.favorite = favorite;
    }

    public String getId() {
        return id;
    }

    public Component getTitle() {
        return title;
    }

    public Component getDescription() {
        return description;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getSortIndex() {
        return sortIndex;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public ResourcePackInfo withFavorite(boolean favorite) {
        return new ResourcePackInfo(id, title, description, enabled, sortIndex, favorite);
    }

    @Override
    public int compareTo(ResourcePackInfo other) {
        return title.getString().compareToIgnoreCase(other.title.getString());
    }
}

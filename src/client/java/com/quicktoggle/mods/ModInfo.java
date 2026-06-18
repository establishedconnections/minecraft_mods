package com.quicktoggle.mods;

import net.minecraft.network.chat.Component;

import java.nio.file.Path;

/**
 * Describes a discovered Fabric mod jar on disk.
 */
public final class ModInfo implements Comparable<ModInfo> {
    private final String id;
    private final String name;
    private final String version;
    private final String author;
    private final Component description;
    private final boolean enabled;
    private final Path jarPath;
    private final boolean canToggle;
    private final boolean favorite;

    public ModInfo(
            String id,
            String name,
            String version,
            String author,
            Component description,
            boolean enabled,
            Path jarPath,
            boolean canToggle,
            boolean favorite
    ) {
        this.id = id;
        this.name = name;
        this.version = version;
        this.author = author;
        this.description = description;
        this.enabled = enabled;
        this.jarPath = jarPath;
        this.canToggle = canToggle;
        this.favorite = favorite;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getVersion() {
        return version;
    }

    public String getAuthor() {
        return author;
    }

    public Component getDescription() {
        return description;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Path getJarPath() {
        return jarPath;
    }

    public boolean canToggle() {
        return canToggle;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public ModInfo withFavorite(boolean favorite) {
        return new ModInfo(id, name, version, author, description, enabled, jarPath, canToggle, favorite);
    }

    @Override
    public int compareTo(ModInfo other) {
        return name.compareToIgnoreCase(other.name);
    }
}

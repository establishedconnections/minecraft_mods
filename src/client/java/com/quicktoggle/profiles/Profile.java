package com.quicktoggle.profiles;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * Serializable profile containing mod and resource pack selections.
 */
public final class Profile {
    @SerializedName("name")
    private String name;

    @SerializedName("mods")
    private List<String> mods = new ArrayList<>();

    @SerializedName("resourcePacks")
    private List<String> resourcePacks = new ArrayList<>();

    public Profile() {
    }

    public Profile(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getMods() {
        return mods;
    }

    public void setMods(List<String> mods) {
        this.mods = mods != null ? new ArrayList<>(mods) : new ArrayList<>();
    }

    public List<String> getResourcePacks() {
        return resourcePacks;
    }

    public void setResourcePacks(List<String> resourcePacks) {
        this.resourcePacks = resourcePacks != null ? new ArrayList<>(resourcePacks) : new ArrayList<>();
    }

    public Profile copy() {
        Profile copy = new Profile(name);
        copy.setMods(mods);
        copy.setResourcePacks(resourcePacks);
        return copy;
    }
}

package com.quicktoggle.profiles;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.quicktoggle.QuickToggle;
import com.quicktoggle.config.ConfigManager;
import com.quicktoggle.mods.ModInfo;
import com.quicktoggle.mods.ModManager;
import com.quicktoggle.resourcepacks.ResourcePackInfo;
import com.quicktoggle.resourcepacks.ResourcePackManager;
import com.quicktoggle.restart.RestartManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Loads, saves, and applies QuickToggle profiles stored as JSON files.
 */
public final class ProfileManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "QuickToggle-Profile-IO");
        thread.setDaemon(true);
        return thread;
    });

    private static ProfileManager instance;

    private final Path profilesDirectory = ConfigManager.getInstance().getConfigDirectory().resolve("profiles");
    private final List<Profile> profiles = new ArrayList<>();

    private ProfileManager() {
    }

    /**
     * @return shared profile manager
     */
    public static ProfileManager getInstance() {
        if (instance == null) {
            instance = new ProfileManager();
        }
        return instance;
    }

    /**
     * @return directory where profile JSON files are stored
     */
    public Path getProfilesDirectory() {
        return profilesDirectory;
    }

    /**
     * Loads built-in and user profiles from disk.
     */
    public void load() {
        profiles.clear();
        ensureBuiltInProfiles();

        try {
            Files.createDirectories(profilesDirectory);
            try (var stream = Files.list(profilesDirectory)) {
                stream.filter(path -> path.toString().endsWith(".json"))
                        .forEach(this::loadProfileSafe);
            }
        } catch (IOException exception) {
            QuickToggle.LOGGER.error("Failed to load profiles", exception);
        }

        QuickToggle.LOGGER.info("Loaded {} profiles", profiles.size());
    }

    /**
     * @return immutable view of loaded profiles
     */
    public List<Profile> getProfiles() {
        return Collections.unmodifiableList(profiles);
    }

    /**
     * Creates and persists a new profile.
     *
     * @param name profile name
     * @return created profile
     */
    public Profile createProfile(String name) {
        Profile profile = new Profile(name);
        profiles.add(profile);
        saveProfileAsync(profile);
        QuickToggle.LOGGER.info("Created profile {}", name);
        return profile;
    }

    /**
     * Renames a profile.
     *
     * @param profile existing profile
     * @param newName new name
     */
    public void renameProfile(Profile profile, String newName) {
        deleteProfileFile(profile.getName());
        profile.setName(newName);
        saveProfileAsync(profile);
        QuickToggle.LOGGER.info("Renamed profile to {}", newName);
    }

    /**
     * Deletes a profile from memory and disk.
     *
     * @param profile profile to delete
     */
    public void deleteProfile(Profile profile) {
        profiles.remove(profile);
        deleteProfileFile(profile.getName());
        QuickToggle.LOGGER.info("Deleted profile {}", profile.getName());
    }

    /**
     * Duplicates a profile with a new name.
     *
     * @param profile source profile
     * @return duplicated profile
     */
    public Profile duplicateProfile(Profile profile) {
        Profile copy = profile.copy();
        copy.setName(profile.getName() + " Copy");
        profiles.add(copy);
        saveProfileAsync(copy);
        QuickToggle.LOGGER.info("Duplicated profile {} to {}", profile.getName(), copy.getName());
        return copy;
    }

    /**
     * Exports a profile to the given path.
     *
     * @param profile profile to export
     * @param target  destination file
     */
    public CompletableFuture<Void> exportProfile(Profile profile, Path target) {
        return CompletableFuture.runAsync(() -> {
            try (Writer writer = Files.newBufferedWriter(target)) {
                GSON.toJson(profile, writer);
                QuickToggle.LOGGER.info("Exported profile {} to {}", profile.getName(), target);
            } catch (IOException exception) {
                QuickToggle.LOGGER.error("Failed to export profile {}", profile.getName(), exception);
            }
        }, IO_EXECUTOR);
    }

    /**
     * Imports a profile from disk.
     *
     * @param source source json file
     * @return imported profile or null on failure
     */
    public Profile importProfile(Path source) {
        try (Reader reader = Files.newBufferedReader(source)) {
            Profile profile = GSON.fromJson(reader, Profile.class);
            if (profile == null || profile.getName() == null || profile.getName().isBlank()) {
                QuickToggle.LOGGER.warn("Imported profile file {} is invalid", source);
                return null;
            }
            profiles.add(profile);
            saveProfileAsync(profile);
            QuickToggle.LOGGER.info("Imported profile {} from {}", profile.getName(), source);
            return profile;
        } catch (IOException exception) {
            QuickToggle.LOGGER.error("Failed to import profile from {}", source, exception);
            return null;
        }
    }

    /**
     * Applies a profile's mod and resource pack selections.
     *
     * @param profile profile to apply
     */
    public void applyProfile(Profile profile) {
        ResourcePackManager.getInstance().applySelection(new ArrayList<>(profile.getResourcePacks()));

        List<ModInfo> currentMods = ModManager.getInstance().discoverMods("");
        List<String> desiredMods = profile.getMods();

        for (ModInfo mod : currentMods) {
            boolean shouldEnable = desiredMods.contains(mod.getId());
            if (mod.isEnabled() != shouldEnable && mod.canToggle()) {
                if (shouldEnable) {
                    ModManager.getInstance().enableMod(mod);
                } else {
                    ModManager.getInstance().disableMod(mod);
                }
            }
        }

        RestartManager.getInstance().markRestartRequired();
        QuickToggle.LOGGER.info("Applied profile {}", profile.getName());
    }

    /**
     * Captures the current mod and resource pack state into a profile.
     *
     * @param profile target profile
     */
    public void captureCurrentState(Profile profile) {
        profile.setResourcePacks(ResourcePackManager.getInstance().discoverPacks("").stream()
                .filter(ResourcePackInfo -> ResourcePackInfo.isEnabled())
                .map(pack -> pack.getId())
                .collect(Collectors.toList()));

        profile.setMods(ModManager.getInstance().discoverMods("").stream()
                .filter(ModInfo::isEnabled)
                .map(ModInfo::getId)
                .collect(Collectors.toList()));

        saveProfileAsync(profile);
    }

    private void ensureBuiltInProfiles() {
        createBuiltInIfMissing("Vanilla", List.of(), List.of());
        createBuiltInIfMissing("PvP", List.of("sodium", "iris"), List.of());
        createBuiltInIfMissing("Building", List.of("litematica", "malilib"), List.of("faithful"));
        createBuiltInIfMissing("Survival", List.of(), List.of("faithful"));
    }

    private void createBuiltInIfMissing(String name, List<String> mods, List<String> packs) {
        Path file = profilesDirectory.resolve(sanitizeFileName(name) + ".json");
        if (Files.exists(file)) {
            loadProfileSafe(file);
            return;
        }

        Profile profile = new Profile(name);
        profile.setMods(new ArrayList<>(mods));
        profile.setResourcePacks(new ArrayList<>(packs));
        profiles.add(profile);
        saveProfileAsync(profile);
    }

    private void loadProfileSafe(Path file) {
        try (Reader reader = Files.newBufferedReader(file)) {
            Profile profile = GSON.fromJson(reader, Profile.class);
            if (profile != null && profile.getName() != null) {
                profiles.add(profile);
            }
        } catch (Exception exception) {
            QuickToggle.LOGGER.error("Corrupt profile file: {}", file, exception);
        }
    }

    private CompletableFuture<Void> saveProfileAsync(Profile profile) {
        return CompletableFuture.runAsync(() -> saveProfile(profile), IO_EXECUTOR);
    }

    private void saveProfile(Profile profile) {
        try {
            Files.createDirectories(profilesDirectory);
            Path file = profilesDirectory.resolve(sanitizeFileName(profile.getName()) + ".json");
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(profile, writer);
            }
        } catch (IOException exception) {
            QuickToggle.LOGGER.error("Failed to save profile {}", profile.getName(), exception);
        }
    }

    private void deleteProfileFile(String name) {
        try {
            Files.deleteIfExists(profilesDirectory.resolve(sanitizeFileName(name) + ".json"));
        } catch (IOException exception) {
            QuickToggle.LOGGER.error("Failed to delete profile file for {}", name, exception);
        }
    }

    private static String sanitizeFileName(String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9-_]", "_");
    }
}

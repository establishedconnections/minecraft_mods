package com.quicktoggle.mods;

import com.quicktoggle.QuickToggle;
import com.quicktoggle.config.ConfigManager;
import com.quicktoggle.restart.RestartManager;
import com.quicktoggle.util.FileOperations;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.fabricmc.loader.api.metadata.Person;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Manages enabling and disabling Fabric mods by moving jars between folders.
 */
public final class ModManager {
    private static ModManager instance;

    private final Path modsDirectory;
    private final Path disabledDirectory;
    private final DependencyAnalyzer dependencyAnalyzer = new DependencyAnalyzer();

    private ModManager() {
        Path gameDir = FabricLoader.getInstance().getGameDir();
        this.modsDirectory = gameDir.resolve("mods");
        this.disabledDirectory = gameDir.resolve("mods_disabled");
    }

    /**
     * @return shared mod manager instance
     */
    public static ModManager getInstance() {
        if (instance == null) {
            instance = new ModManager();
        }
        return instance;
    }

    /**
     * @return dependency analyzer used for safety checks
     */
    public DependencyAnalyzer getDependencyAnalyzer() {
        return dependencyAnalyzer;
    }

    /**
     * Discovers all mods in {@code mods/} and {@code mods_disabled/}.
     *
     * @param query optional search filter
     * @return sorted mod list
     */
    public List<ModInfo> discoverMods(String query) {
        List<ModInfo> mods = new ArrayList<>();
        Set<String> favorites = ConfigManager.getInstance().getConfig().getFavoriteMods();
        boolean favoritesFirst = ConfigManager.getInstance().getConfig().isFavoritesFirst();

        for (ModContainer container : FabricLoader.getInstance().getAllMods()) {
            ModMetadata metadata = container.getMetadata();
            if ("minecraft".equals(metadata.getId())) {
                continue;
            }

            Path jarPath = container.getOrigin().getPaths().stream().findFirst().orElse(null);

            mods.add(createModInfo(metadata, true, jarPath, favorites));
        }

        try {
            FileOperations.ensureDirectory(disabledDirectory);
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(disabledDirectory, "*.jar")) {
                for (Path jar : stream) {
                    String id = jar.getFileName().toString().replace(".jar", "");
                    if (mods.stream().anyMatch(mod -> mod.getId().equalsIgnoreCase(id))) {
                        continue;
                    }
                    mods.add(new ModInfo(
                            id,
                            jar.getFileName().toString(),
                            "unknown",
                            "unknown",
                            Component.literal("Disabled mod"),
                            false,
                            jar,
                            !dependencyAnalyzer.isProtected(id),
                            favorites.contains(id)
                    ));
                }
            }
        } catch (IOException exception) {
            QuickToggle.LOGGER.error("Failed to scan disabled mods directory", exception);
        }

        String filter = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<ModInfo> filtered = mods.stream()
                .filter(mod -> filter.isEmpty()
                        || mod.getName().toLowerCase(Locale.ROOT).contains(filter)
                        || mod.getId().toLowerCase(Locale.ROOT).contains(filter))
                .sorted(buildComparator(favoritesFirst))
                .collect(Collectors.toList());

        return filtered;
    }

    /**
     * Enables a mod by moving its jar into {@code mods/}.
     *
     * @param mod target mod
     * @return future completing on success
     */
    public CompletableFuture<Boolean> enableMod(ModInfo mod) {
        if (mod.isEnabled()) {
            return CompletableFuture.completedFuture(true);
        }
        Path destination = modsDirectory.resolve(mod.getJarPath().getFileName());
        return moveMod(mod.getJarPath(), destination, true);
    }

    /**
     * Disables a mod by moving its jar into {@code mods_disabled/}.
     *
     * @param mod target mod
     * @return future completing on success
     */
    public CompletableFuture<Boolean> disableMod(ModInfo mod) {
        if (!mod.isEnabled()) {
            return CompletableFuture.completedFuture(true);
        }

        DependencyAnalyzer.DependencyCheckResult check = dependencyAnalyzer.evaluateDisable(mod.getId());
        if (!check.allowed()) {
            QuickToggle.LOGGER.warn("Blocked disable for mod {}: {}", mod.getId(), check.message().getString());
            return CompletableFuture.completedFuture(false);
        }

        Path destination = disabledDirectory.resolve(mod.getJarPath().getFileName());
        return moveMod(mod.getJarPath(), destination, false);
    }

    /**
     * Toggles favorite state for a mod.
     *
     * @param modId mod identifier
     */
    public void toggleFavorite(String modId) {
        ConfigManager.getInstance().update(config -> {
            Set<String> favorites = config.getFavoriteMods();
            if (favorites.contains(modId)) {
                favorites.remove(modId);
            } else {
                favorites.add(modId);
            }
        });
        QuickToggle.LOGGER.info("Toggled favorite for mod {}", modId);
    }

    private CompletableFuture<Boolean> moveMod(Path source, Path destination, boolean enabling) {
        return FileOperations.moveAsync(source, destination)
                .thenRun(() -> {
                    RestartManager.getInstance().markRestartRequired();
                    QuickToggle.LOGGER.info("{} mod via move: {} -> {}", enabling ? "Enabled" : "Disabled", source, destination);
                })
                .handle((ignored, throwable) -> {
                    if (throwable != null) {
                        QuickToggle.LOGGER.error("Failed to move mod jar from {} to {}", source, destination, throwable);
                        return false;
                    }
                    return true;
                });
    }

    private ModInfo createModInfo(ModMetadata metadata, boolean enabled, Path jarPath, Set<String> favorites) {
        String author = metadata.getAuthors().stream()
                .map(Person::getName)
                .collect(Collectors.joining(", "));
        if (author.isBlank()) {
            author = "Unknown";
        }

        Component description = metadata.getDescription() != null
                ? Component.literal(metadata.getDescription())
                : Component.empty();

        boolean canToggle = !dependencyAnalyzer.isProtected(metadata.getId()) && jarPath != null;

        return new ModInfo(
                metadata.getId(),
                metadata.getName(),
                metadata.getVersion().getFriendlyString(),
                author,
                description,
                enabled,
                jarPath,
                canToggle,
                favorites.contains(metadata.getId())
        );
    }

    private Comparator<ModInfo> buildComparator(boolean favoritesFirst) {
        Comparator<ModInfo> comparator = Comparator.comparing(ModInfo::getName, String.CASE_INSENSITIVE_ORDER);
        if (favoritesFirst) {
            comparator = Comparator.comparing(ModInfo::isFavorite).reversed().thenComparing(comparator);
        }
        return comparator;
    }
}

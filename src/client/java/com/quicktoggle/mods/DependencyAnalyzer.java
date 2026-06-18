package com.quicktoggle.mods;

import com.quicktoggle.QuickToggle;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModDependency;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Analyzes Fabric mod metadata to prevent unsafe disable operations.
 */
public final class DependencyAnalyzer {
    private static final Set<String> PROTECTED_MOD_IDS = Set.of(
            QuickToggle.MOD_ID,
            "fabricloader",
            "fabric",
            "fabric-api",
            "java"
    );

    private static final Set<String> PROTECTED_PREFIXES = Set.of(
            "fabric-"
    );

    private final Map<String, Set<String>> dependents = new HashMap<>();

    /**
     * Rebuilds the dependency graph from currently loaded mods.
     */
    public void rebuild() {
        dependents.clear();
        Collection<ModContainer> mods = FabricLoader.getInstance().getAllMods();

        for (ModContainer mod : mods) {
            ModMetadata metadata = mod.getMetadata();
            for (ModDependency dependency : metadata.getDependencies()) {
                if (dependency.getKind() != ModDependency.Kind.DEPENDS) {
                    continue;
                }
                String dependencyId = normalizeModId(dependency.getModId());
                dependents.computeIfAbsent(dependencyId, ignored -> new HashSet<>()).add(metadata.getId());
            }
        }
    }

    /**
     * Evaluates whether a mod can safely be disabled.
     *
     * @param modId target mod identifier
     * @return analysis result with warnings
     */
    public DependencyCheckResult evaluateDisable(String modId) {
        rebuild();

        if (isProtected(modId)) {
            return DependencyCheckResult.blocked(
                    Component.translatable("screen.quicktoggle.mod_protected")
            );
        }

        Set<String> requiringMods = dependents.getOrDefault(normalizeModId(modId), Collections.emptySet());
        if (!requiringMods.isEmpty()) {
            List<String> names = new ArrayList<>(requiringMods);
            Collections.sort(names);
            QuickToggle.LOGGER.warn("Cannot disable {}: required by {}", modId, names);
            return DependencyCheckResult.blocked(
                    Component.translatable("screen.quicktoggle.mod_required")
            );
        }

        List<Component> warnings = new ArrayList<>();
        FabricLoader.getInstance().getModContainer(modId).ifPresent(container -> {
            for (ModDependency dependency : container.getMetadata().getDependencies()) {
                if (dependency.getKind() == ModDependency.Kind.BREAKS) {
                    warnings.add(Component.literal("Breaks: " + dependency.getModId()));
                }
            }
        });

        return DependencyCheckResult.allowed(warnings);
    }

    /**
     * @param modId mod identifier
     * @return true when the mod is protected from toggling
     */
    public boolean isProtected(String modId) {
        String normalized = normalizeModId(modId);
        if (PROTECTED_MOD_IDS.contains(normalized)) {
            return true;
        }
        for (String prefix : PROTECTED_PREFIXES) {
            if (normalized.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static String normalizeModId(String modId) {
        return modId.toLowerCase(Locale.ROOT);
    }

    /**
     * Result of dependency analysis for a disable request.
     */
    public record DependencyCheckResult(boolean allowed, boolean protectedMod, Component message, List<Component> warnings) {
        public static DependencyCheckResult allowed(List<Component> warnings) {
            return new DependencyCheckResult(true, false, Component.empty(), warnings);
        }

        public static DependencyCheckResult blocked(Component message) {
            return new DependencyCheckResult(false, true, message, List.of());
        }
    }
}

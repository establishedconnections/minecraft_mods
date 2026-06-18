package com.quicktoggle.resourcepacks;

import com.quicktoggle.QuickToggle;
import com.quicktoggle.config.ConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Manages resource pack discovery, ordering, and live reload.
 */
public final class ResourcePackManager {
    private static ResourcePackManager instance;

    private ResourcePackManager() {
    }

    /**
     * @return shared resource pack manager
     */
    public static ResourcePackManager getInstance() {
        if (instance == null) {
            instance = new ResourcePackManager();
        }
        return instance;
    }

    /**
     * @param query optional search filter
     * @return discovered resource packs
     */
    public List<ResourcePackInfo> discoverPacks(String query) {
        Minecraft client = Minecraft.getInstance();
        PackRepository repository = client.getResourcePackRepository();
        List<String> selected = new ArrayList<>(repository.getSelectedIds());
        Set<String> favorites = ConfigManager.getInstance().getConfig().getFavoriteResourcePacks();
        boolean favoritesFirst = ConfigManager.getInstance().getConfig().isFavoritesFirst();

        List<ResourcePackInfo> packs = new ArrayList<>();
        int index = 0;
        for (Pack pack : repository.getAvailablePacks()) {
            String id = pack.getId();
            boolean enabled = selected.contains(id);
            int sortIndex = enabled ? selected.indexOf(id) : -1;
            packs.add(new ResourcePackInfo(
                    id,
                    pack.getTitle(),
                    pack.getDescription(),
                    enabled,
                    sortIndex >= 0 ? sortIndex : index,
                    favorites.contains(id)
            ));
            index++;
        }

        String filter = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        Comparator<ResourcePackInfo> comparator = Comparator.comparing(info -> info.getTitle().getString(), String.CASE_INSENSITIVE_ORDER);
        if (favoritesFirst) {
            comparator = Comparator.comparing(ResourcePackInfo::isFavorite).reversed().thenComparing(comparator);
        }

        return packs.stream()
                .filter(pack -> filter.isEmpty()
                        || pack.getTitle().getString().toLowerCase(Locale.ROOT).contains(filter)
                        || pack.getId().toLowerCase(Locale.ROOT).contains(filter))
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    /**
     * Enables a resource pack and reloads resources immediately.
     *
     * @param packId pack identifier
     */
    public void enablePack(String packId) {
        mutateSelection(packId, true);
    }

    /**
     * Disables a resource pack and reloads resources immediately.
     *
     * @param packId pack identifier
     */
    public void disablePack(String packId) {
        mutateSelection(packId, false);
    }

    /**
     * Moves an enabled pack up in load order.
     *
     * @param packId pack identifier
     */
    public void moveUp(String packId) {
        reorder(packId, -1);
    }

    /**
     * Moves an enabled pack down in load order.
     *
     * @param packId pack identifier
     */
    public void moveDown(String packId) {
        reorder(packId, 1);
    }

    /**
     * Toggles favorite state for a resource pack.
     *
     * @param packId pack identifier
     */
    public void toggleFavorite(String packId) {
        ConfigManager.getInstance().update(config -> {
            Set<String> favorites = config.getFavoriteResourcePacks();
            if (favorites.contains(packId)) {
                favorites.remove(packId);
            } else {
                favorites.add(packId);
            }
        });
        QuickToggle.LOGGER.info("Toggled favorite for resource pack {}", packId);
    }

    /**
     * Applies an ordered list of enabled resource pack ids.
     *
     * @param enabledIds enabled pack ids in load order
     */
    public void applySelection(List<String> enabledIds) {
        PackRepository repository = Minecraft.getInstance().getResourcePackRepository();
        List<String> selection = new ArrayList<>(enabledIds);
        repository.setSelected(selection);
        reloadResources();
        QuickToggle.LOGGER.info("Applied resource pack selection: {}", selection);
    }

    private void mutateSelection(String packId, boolean enable) {
        PackRepository repository = Minecraft.getInstance().getResourcePackRepository();
        List<String> selected = new ArrayList<>(repository.getSelectedIds());

        if (enable) {
            if (!selected.contains(packId)) {
                selected.add(packId);
            }
        } else {
            selected.remove(packId);
        }

        repository.setSelected(selected);
        reloadResources();
        QuickToggle.LOGGER.info("{} resource pack {}", enable ? "Enabled" : "Disabled", packId);
    }

    private void reorder(String packId, int direction) {
        PackRepository repository = Minecraft.getInstance().getResourcePackRepository();
        List<String> selected = new ArrayList<>(repository.getSelectedIds());
        int index = selected.indexOf(packId);
        if (index < 0) {
            return;
        }

        int newIndex = index + direction;
        if (newIndex < 0 || newIndex >= selected.size()) {
            return;
        }

        selected.remove(index);
        selected.add(newIndex, packId);
        repository.setSelected(selected);
        reloadResources();
        QuickToggle.LOGGER.info("Reordered resource pack {} to index {}", packId, newIndex);
    }

    private void reloadResources() {
        Minecraft client = Minecraft.getInstance();
        client.reloadResourcePacks();
        QuickToggle.LOGGER.info("Triggered resource reload (equivalent to F3+T)");
    }
}

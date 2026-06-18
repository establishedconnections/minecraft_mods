package com.quicktoggle.gui.tabs;

import com.quicktoggle.config.ConfigManager;
import com.quicktoggle.gui.MainScreen;
import com.quicktoggle.gui.widgets.SearchBoxWidget;
import com.quicktoggle.mods.DependencyAnalyzer;
import com.quicktoggle.mods.ModInfo;
import com.quicktoggle.mods.ModManager;
import com.quicktoggle.util.LayoutHelper;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Fabric mod management tab.
 */
public final class ModsTab extends AbstractTabPanel {
    private SearchBoxWidget searchBox;
    private String query = "";
    private SortOrder sortOrder = SortOrder.NAME;

    public ModsTab(MainScreen screen) {
        super(screen);
    }

    @Override
    public void init() {
        clearWidgets();
        int rowHeight = LayoutHelper.rowHeight(screen, screen.getUiScale());
        int top = contentTop();
        int left = contentLeft();
        int width = contentWidth();

        searchBox = new SearchBoxWidget(screen.getFontRenderer(), left, top, width - 90, rowHeight,
                Component.translatable("screen.quicktoggle.search"));
        searchBox.setResponder(value -> {
            query = value;
            init();
            screen.rebuildTabWidgets();
        });
        widgets.add(searchBox);

        Button sortButton = Button.builder(Component.literal("Sort: " + sortOrder.label), button -> {
            sortOrder = sortOrder.next();
            init();
            screen.rebuildTabWidgets();
        }).bounds(left + width - 85, top, 85, rowHeight).build();
        widgets.add(sortButton);

        List<ModInfo> mods = sortedMods(ModManager.getInstance().discoverMods(query));
        int y = top + rowHeight + LayoutHelper.padding(screen, screen.getUiScale());
        int maxRows = Math.max(1, (contentHeight() - rowHeight - LayoutHelper.padding(screen, screen.getUiScale())) / (rowHeight + 4));
        int shown = Math.min(mods.size(), maxRows);

        for (int index = 0; index < shown; index++) {
            ModInfo mod = mods.get(index);
            int rowY = y + index * (rowHeight + 4);

            Button toggle = Button.builder(
                    mod.isEnabled()
                            ? Component.translatable("screen.quicktoggle.disable")
                            : Component.translatable("screen.quicktoggle.enable"),
                    button -> requestToggle(mod)
            ).bounds(left + width - 110, rowY, 50, rowHeight).build();
            toggle.active = mod.canToggle();

            Button favorite = Button.builder(
                    mod.isFavorite() ? Component.literal("*") : Component.literal("+"),
                    button -> {
                        ModManager.getInstance().toggleFavorite(mod.getId());
                        init();
                        screen.rebuildTabWidgets();
                    }
            ).bounds(left + width - 55, rowY, 50, rowHeight).build();

            widgets.add(toggle);
            widgets.add(favorite);
        }
    }

    @Override
    public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        List<ModInfo> mods = sortedMods(ModManager.getInstance().discoverMods(query));
        int rowHeight = LayoutHelper.rowHeight(screen, screen.getUiScale());
        int y = contentTop() + rowHeight + LayoutHelper.padding(screen, screen.getUiScale());
        int maxRows = Math.max(1, (contentHeight() - rowHeight - LayoutHelper.padding(screen, screen.getUiScale())) / (rowHeight + 4));
        int shown = Math.min(mods.size(), maxRows);

        for (int index = 0; index < shown; index++) {
            ModInfo mod = mods.get(index);
            int rowY = y + index * (rowHeight + 4);
            String status = mod.isEnabled() ? "[ON]" : "[OFF]";
            String line = status + " " + mod.getName() + " v" + mod.getVersion() + " — " + mod.getAuthor();
            graphics.drawString(screen.getFontRenderer(), line, contentLeft() + 4, rowY + 6,
                    mod.isEnabled() ? 0x55FF55 : 0xAAAAAA);
            if (!mod.getDescription().getString().isBlank()) {
                graphics.drawString(screen.getFontRenderer(), mod.getDescription(),
                        contentLeft() + 8, rowY + 16, 0x888888);
            }
        }
    }

    private void requestToggle(ModInfo mod) {
        if (!mod.canToggle()) {
            screen.showWarning(Component.translatable("screen.quicktoggle.mod_protected"));
            return;
        }

        if (mod.isEnabled()) {
            DependencyAnalyzer.DependencyCheckResult check = ModManager.getInstance()
                    .getDependencyAnalyzer()
                    .evaluateDisable(mod.getId());
            if (!check.allowed()) {
                screen.showWarning(check.message());
                return;
            }

            if (ConfigManager.getInstance().getConfig().isConfirmModDisable()) {
                screen.showConfirm(
                        Component.translatable("screen.quicktoggle.confirm_disable", mod.getName()),
                        () -> ModManager.getInstance().disableMod(mod).thenAccept(success -> screen.rebuildTabWidgets())
                );
                return;
            }
            ModManager.getInstance().disableMod(mod).thenAccept(success -> screen.rebuildTabWidgets());
        } else {
            ModManager.getInstance().enableMod(mod).thenAccept(success -> screen.rebuildTabWidgets());
        }
    }

    private List<ModInfo> sortedMods(List<ModInfo> mods) {
        Comparator<ModInfo> comparator = switch (sortOrder) {
            case NAME -> Comparator.comparing(ModInfo::getName, String.CASE_INSENSITIVE_ORDER);
            case VERSION -> Comparator.comparing(ModInfo::getVersion, String.CASE_INSENSITIVE_ORDER);
            case AUTHOR -> Comparator.comparing(ModInfo::getAuthor, String.CASE_INSENSITIVE_ORDER);
            case ENABLED -> Comparator.comparing(ModInfo::isEnabled).reversed();
        };
        return mods.stream().sorted(comparator).toList();
    }

    private enum SortOrder {
        NAME("Name"),
        VERSION("Version"),
        AUTHOR("Author"),
        ENABLED("Enabled");

        private final String label;

        SortOrder(String label) {
            this.label = label;
        }

        SortOrder next() {
            SortOrder[] values = values();
            return values[(ordinal() + 1) % values.length];
        }
    }
}

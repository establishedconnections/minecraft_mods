package com.quicktoggle.gui.tabs;

import com.quicktoggle.gui.MainScreen;
import com.quicktoggle.gui.widgets.SearchBoxWidget;
import com.quicktoggle.resourcepacks.ResourcePackInfo;
import com.quicktoggle.resourcepacks.ResourcePackManager;
import com.quicktoggle.util.LayoutHelper;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Resource pack management tab.
 */
public final class ResourcePacksTab extends AbstractTabPanel {
    private SearchBoxWidget searchBox;
    private String query = "";

    public ResourcePacksTab(MainScreen screen) {
        super(screen);
    }

    @Override
    public void init() {
        clearWidgets();
        int rowHeight = LayoutHelper.rowHeight(screen, screen.getUiScale());
        int top = contentTop();
        int left = contentLeft();
        int width = contentWidth();

        searchBox = new SearchBoxWidget(screen.getFontRenderer(), left, top, width, rowHeight,
                Component.translatable("screen.quicktoggle.search"));
        searchBox.setResponder(value -> {
            query = value;
            init();
            screen.rebuildTabWidgets();
        });
        widgets.add(searchBox);

        List<ResourcePackInfo> packs = ResourcePackManager.getInstance().discoverPacks(query);
        int y = top + rowHeight + LayoutHelper.padding(screen, screen.getUiScale());
        int maxRows = Math.max(1, (contentHeight() - rowHeight - LayoutHelper.padding(screen, screen.getUiScale())) / (rowHeight + 4));
        int shown = Math.min(packs.size(), maxRows);

        for (int index = 0; index < shown; index++) {
            ResourcePackInfo pack = packs.get(index);
            int rowY = y + index * (rowHeight + 4);

            Button enableDisable = Button.builder(
                    pack.isEnabled()
                            ? Component.translatable("screen.quicktoggle.disable")
                            : Component.translatable("screen.quicktoggle.enable"),
                    button -> togglePack(pack)
            ).bounds(left + width - 210, rowY, 50, rowHeight).build();

            Button moveUp = Button.builder(Component.translatable("screen.quicktoggle.move_up"), button -> {
                ResourcePackManager.getInstance().moveUp(pack.getId());
                init();
                screen.rebuildTabWidgets();
            }).bounds(left + width - 155, rowY, 45, rowHeight).build();

            Button moveDown = Button.builder(Component.translatable("screen.quicktoggle.move_down"), button -> {
                ResourcePackManager.getInstance().moveDown(pack.getId());
                init();
                screen.rebuildTabWidgets();
            }).bounds(left + width - 105, rowY, 45, rowHeight).build();

            Button favorite = Button.builder(
                    pack.isFavorite()
                            ? Component.translatable("screen.quicktoggle.unfavorite")
                            : Component.translatable("screen.quicktoggle.favorite"),
                    button -> {
                        ResourcePackManager.getInstance().toggleFavorite(pack.getId());
                        init();
                        screen.rebuildTabWidgets();
                    }
            ).bounds(left + width - 55, rowY, 50, rowHeight).build();

            widgets.add(enableDisable);
            widgets.add(moveUp);
            widgets.add(moveDown);
            widgets.add(favorite);
        }
    }

    @Override
    public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        List<ResourcePackInfo> packs = ResourcePackManager.getInstance().discoverPacks(query);
        int rowHeight = LayoutHelper.rowHeight(screen, screen.getUiScale());
        int y = contentTop() + rowHeight + LayoutHelper.padding(screen, screen.getUiScale());
        int maxRows = Math.max(1, (contentHeight() - rowHeight - LayoutHelper.padding(screen, screen.getUiScale())) / (rowHeight + 4));
        int shown = Math.min(packs.size(), maxRows);

        for (int index = 0; index < shown; index++) {
            ResourcePackInfo pack = packs.get(index);
            int rowY = y + index * (rowHeight + 4);
            String status = pack.isEnabled() ? "[ON]" : "[OFF]";
            graphics.drawString(screen.getFontRenderer(), status + " " + pack.getTitle().getString(),
                    contentLeft() + 4, rowY + 6, pack.isEnabled() ? 0x55FF55 : 0xAAAAAA);
            if (!pack.getDescription().getString().isBlank()) {
                graphics.drawString(screen.getFontRenderer(), pack.getDescription(),
                        contentLeft() + 8, rowY + 16, 0x888888);
            }
        }
    }

    private void togglePack(ResourcePackInfo pack) {
        if (pack.isEnabled()) {
            ResourcePackManager.getInstance().disablePack(pack.getId());
        } else {
            ResourcePackManager.getInstance().enablePack(pack.getId());
        }
        init();
        screen.rebuildTabWidgets();
    }
}

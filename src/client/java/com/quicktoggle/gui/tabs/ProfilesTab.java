package com.quicktoggle.gui.tabs;

import com.quicktoggle.gui.MainScreen;
import com.quicktoggle.profiles.Profile;
import com.quicktoggle.profiles.ProfileManager;
import com.quicktoggle.util.LayoutHelper;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Profile management tab.
 */
public final class ProfilesTab extends AbstractTabPanel {
    public ProfilesTab(MainScreen screen) {
        super(screen);
    }

    @Override
    public void init() {
        clearWidgets();
        int rowHeight = LayoutHelper.rowHeight(screen, screen.getUiScale());
        int top = contentTop();
        int left = contentLeft();
        int width = contentWidth();
        int buttonWidth = (width - LayoutHelper.padding(screen, screen.getUiScale()) * 3) / 4;
        int x = left;
        int y = top;

        widgets.add(actionButton(x, y, buttonWidth, rowHeight, "screen.quicktoggle.create_profile", () -> {
            Profile profile = ProfileManager.getInstance().createProfile("New Profile");
            ProfileManager.getInstance().captureCurrentState(profile);
            refresh();
        }));
        x += buttonWidth + 4;
        widgets.add(actionButton(x, y, buttonWidth, rowHeight, "screen.quicktoggle.duplicate_profile", () -> {
            List<Profile> profiles = ProfileManager.getInstance().getProfiles();
            if (!profiles.isEmpty()) {
                ProfileManager.getInstance().duplicateProfile(profiles.get(0));
                refresh();
            }
        }));
        x += buttonWidth + 4;
        widgets.add(actionButton(x, y, buttonWidth, rowHeight, "screen.quicktoggle.export_profile", () -> {
            List<Profile> profiles = ProfileManager.getInstance().getProfiles();
            if (!profiles.isEmpty()) {
                ProfileManager.getInstance().exportProfile(
                        profiles.get(0),
                        ProfileManager.getInstance().getProfilesDirectory().resolve(profiles.get(0).getName() + "-export.json")
                );
            }
        }));
        x += buttonWidth + 4;
        widgets.add(actionButton(x, y, buttonWidth, rowHeight, "screen.quicktoggle.import_profile", () -> refresh()));

        List<Profile> profiles = ProfileManager.getInstance().getProfiles();
        y += rowHeight + LayoutHelper.padding(screen, screen.getUiScale());
        int maxRows = Math.max(1, (contentHeight() - rowHeight - LayoutHelper.padding(screen, screen.getUiScale())) / (rowHeight + 4));
        int shown = Math.min(profiles.size(), maxRows);

        for (int index = 0; index < shown; index++) {
            Profile profile = profiles.get(index);
            int rowY = y + index * (rowHeight + 4);

            Button apply = Button.builder(Component.translatable("screen.quicktoggle.apply_profile"), button -> {
                ProfileManager.getInstance().applyProfile(profile);
                screen.rebuildTabWidgets();
            }).bounds(left + width - 170, rowY, 50, rowHeight).build();

            Button rename = Button.builder(Component.translatable("screen.quicktoggle.rename_profile"), button -> {
                ProfileManager.getInstance().renameProfile(profile, profile.getName() + "+");
                refresh();
            }).bounds(left + width - 115, rowY, 50, rowHeight).build();

            Button delete = Button.builder(Component.translatable("screen.quicktoggle.delete_profile"), button -> {
                ProfileManager.getInstance().deleteProfile(profile);
                refresh();
            }).bounds(left + width - 60, rowY, 50, rowHeight).build();

            widgets.add(apply);
            widgets.add(rename);
            widgets.add(delete);
        }
    }

    @Override
    public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        List<Profile> profiles = ProfileManager.getInstance().getProfiles();
        int rowHeight = LayoutHelper.rowHeight(screen, screen.getUiScale());
        int y = contentTop() + rowHeight + LayoutHelper.padding(screen, screen.getUiScale()) * 2;
        int maxRows = Math.max(1, (contentHeight() - rowHeight * 2) / (rowHeight + 4));
        int shown = Math.min(profiles.size(), maxRows);

        for (int index = 0; index < shown; index++) {
            Profile profile = profiles.get(index);
            int rowY = y + index * (rowHeight + 4);
            graphics.drawString(screen.getFontRenderer(), profile.getName(), contentLeft() + 4, rowY + 6, 0xFFFFFF);
            graphics.drawString(screen.getFontRenderer(),
                    "Mods: " + profile.getMods().size() + " | Packs: " + profile.getResourcePacks().size(),
                    contentLeft() + 4, rowY + 16, 0x888888);
        }
    }

    private Button actionButton(int x, int y, int width, int height, String key, Runnable action) {
        return Button.builder(Component.translatable(key), button -> action.run())
                .bounds(x, y, width, height)
                .build();
    }

    private void refresh() {
        ProfileManager.getInstance().load();
        init();
        screen.rebuildTabWidgets();
    }
}

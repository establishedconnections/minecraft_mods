package com.quicktoggle.mixin;

import com.quicktoggle.QuickToggleClient;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds the QuickToggle entry button to the pause menu.
 */
@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void quicktoggle$addModsAndPacksButton(CallbackInfo callbackInfo) {
        PauseScreen screen = (PauseScreen) (Object) this;
        int buttonWidth = 204;
        int x = (screen.width - buttonWidth) / 2;
        int y = screen.height / 4 + 144;

        Button button = Button.builder(
                        Component.translatable("screen.quicktoggle.button.mods_and_packs"),
                        btn -> QuickToggleClient.openMainScreen(Minecraft.getInstance()))
                .bounds(x, y, buttonWidth, 20)
                .build();

        Screens.getButtons(screen).add(button);
    }
}

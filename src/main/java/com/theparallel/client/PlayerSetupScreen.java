package com.theparallel.client;

import com.theparallel.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;

/** First-world setup. Uses the Minecraft account name and skin avatar, not real-world ID data. */
public class PlayerSetupScreen extends Screen {
    public PlayerSetupScreen() {
        super(Component.translatable("screen.theparallel.setup.title"));
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    @Override
    protected void init() {
        int panelWidth = Math.min(390, width - 24);
        int left = (width - panelWidth) / 2;
        int center = width / 2;
        int buttonWidth = Math.min(300, panelWidth - 32);
        int buttonX = center - buttonWidth / 2;
        int y = height / 2 + 20;
        addRenderableWidget(Button.builder(Component.translatable("screen.theparallel.setup.biped"), b -> choose("biped"))
                .bounds(buttonX, y, buttonWidth, 22).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.theparallel.setup.quad"), b -> choose("quad"))
                .bounds(buttonX, y + 29, buttonWidth, 22).build());
    }

    private void choose(String style) {
        ModNetwork.sendSetupChoice(style);
        if (minecraft != null) minecraft.setScreen(null);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int panelWidth = Math.min(390, width - 24);
        int left = (width - panelWidth) / 2;
        int top = height / 2 - 112;
        graphics.fill(left, top, left + panelWidth, top + 226, 0xEE10141A);
        graphics.fill(left, top, left + panelWidth, top + 2, 0xFF63A68A);
        graphics.drawCenteredString(font, Component.translatable("screen.theparallel.setup.title"), width / 2, top + 12, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("screen.theparallel.setup.greeting",
                minecraft != null && minecraft.player != null ? minecraft.player.getGameProfile().getName() : "Player"),
                width / 2, top + 34, 0xFFD8E1E2);

        // Show the player's Minecraft skin head as an avatar; no webcam or personal photo is requested.
        if (minecraft != null && minecraft.player != null) {
            ResourceLocation skin = minecraft.player.getSkinTextureLocation();
            graphics.pose().pushPose();
            graphics.pose().translate(width / 2 - 16, top + 53, 0.0F);
            graphics.pose().scale(4.0F, 4.0F, 1.0F);
            graphics.blit(skin, 0, 0, 8, 8, 8, 8, 64, 64);
            graphics.blit(skin, 0, 0, 40, 8, 8, 8, 64, 64);
            graphics.pose().popPose();
        }
        graphics.drawCenteredString(font, Component.translatable("screen.theparallel.setup.prompt"),
                width / 2, top + 100, 0xFFB8C6C9);
        graphics.drawCenteredString(font, Component.translatable("screen.theparallel.setup.note"),
                width / 2, top + 118, 0xFF829196);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}

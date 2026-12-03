package com.theparallel.client;

import com.theparallel.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Non-pausing keyboard capture screen for the four-key quick-time events. */
public class QteScreen extends Screen {
    private final String type;
    private final String sequence;
    private int progress;
    private int ticksLeft;
    private final int totalTicks;

    public QteScreen(String type, String sequence, int durationTicks) {
        super(Component.translatable("screen.theparallel.qte"));
        this.type = type;
        this.sequence = sequence;
        this.totalTicks = Math.max(1, durationTicks);
        this.ticksLeft = durationTicks;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    public void updateState(int progress, int ticksLeft) {
        this.progress = Math.max(0, Math.min(sequence.length(), progress));
        this.ticksLeft = Math.max(0, ticksLeft);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        char key = switch (keyCode) {
            case GLFW.GLFW_KEY_A -> 'A';
            case GLFW.GLFW_KEY_D -> 'D';
            case GLFW.GLFW_KEY_W -> 'W';
            case GLFW.GLFW_KEY_S -> 'S';
            default -> 0;
        };
        if (key != 0) {
            ModNetwork.sendQteInput(key);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) return true;
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int centerX = width / 2;
        int centerY = height / 2;
        int panelWidth = Math.min(360, width - 24);
        int left = centerX - panelWidth / 2;
        int top = centerY - 72;

        graphics.fill(left, top, left + panelWidth, top + 144, 0xE5101014);
        graphics.fill(left, top, left + panelWidth, top + 2, 0xFF9A3434);
        graphics.drawCenteredString(font, titleForType(), centerX, top + 14, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("qte.theparallel.instructions"),
                centerX, top + 36, 0xFFBDBDBD);

        int keyWidth = Math.min(42, (panelWidth - 24) / Math.max(1, sequence.length()));
        int gap = 6;
        int rowWidth = sequence.length() * keyWidth + (sequence.length() - 1) * gap;
        int startX = centerX - rowWidth / 2;
        for (int i = 0; i < sequence.length(); i++) {
            int x = startX + i * (keyWidth + gap);
            int color = i < progress ? 0xFF346B47 : (i == progress ? 0xFF9A3434 : 0xFF38383E);
            graphics.fill(x, top + 60, x + keyWidth, top + 94, color);
            graphics.drawCenteredString(font, String.valueOf(sequence.charAt(i)),
                    x + keyWidth / 2, top + 72, 0xFFFFFFFF);
        }

        int barWidth = panelWidth - 36;
        int barLeft = centerX - barWidth / 2;
        graphics.fill(barLeft, top + 108, barLeft + barWidth, top + 115, 0xFF38383E);
        int remaining = Math.max(0, Math.min(barWidth,
                (int) (barWidth * (ticksLeft / (float) totalTicks))));
        graphics.fill(barLeft, top + 108, barLeft + remaining, top + 115, 0xFFB34C4C);
        graphics.drawCenteredString(font, Component.translatable("qte.theparallel.time", String.format("%.1f", ticksLeft / 20.0F)),
                centerX, top + 122, 0xFFE0E0E0);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private Component titleForType() {
        return switch (type) {
            case "defend" -> Component.translatable("qte.theparallel.defend");
            case "escape" -> Component.translatable("qte.theparallel.escape");
            case "barricade" -> Component.translatable("qte.theparallel.barricade");
            default -> Component.literal("¡Reacciona!");
        };
    }
}

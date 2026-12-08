package com.theparallel.client;

import com.theparallel.config.ParallelConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.TargetDataLine;
import java.util.ArrayList;
import java.util.List;

/**
 * Pop-up where the player picks WHICH microphone the "it can hear you" mechanic should listen to,
 * whether it's on at all, how sensitive it is, and can watch a live level meter to test it.
 * Nothing is recorded or sent anywhere: see MicrophoneNoiseDetector.
 */
public class MicrophoneSetupScreen extends Screen {
    private List<String> devices = List.of();
    private Button enableButton;
    private Button sensitivityButton;
    private int meterTop;
    private int meterLeft;
    private int meterWidth;

    public MicrophoneSetupScreen(boolean firstTime) {
        super(Component.translatable("screen.theparallel.mic.title"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        devices = listInputDevices();
        int panelWidth = Math.min(420, width - 24);
        int buttonWidth = Math.min(340, panelWidth - 32);
        int buttonX = width / 2 - buttonWidth / 2;
        int top = height / 2 - (90 + Math.max(1, devices.size()) * 24) / 2;
        int y = top + 46;

        enableButton = Button.builder(enabledLabel(), b -> toggleEnabled())
                .bounds(buttonX, y, buttonWidth, 20).build();
        addRenderableWidget(enableButton);
        y += 24;

        sensitivityButton = Button.builder(sensitivityLabel(), b -> {})
                .bounds(buttonX, y, buttonWidth, 20).build();
        addRenderableWidget(sensitivityButton);
        addRenderableWidget(Button.builder(Component.literal("-"), b -> adjustSensitivity(-0.02D))
                .bounds(buttonX - 24, y, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> adjustSensitivity(0.02D))
                .bounds(buttonX + buttonWidth + 4, y, 20, 20).build());
        y += 26;

        meterLeft = buttonX;
        meterTop = y;
        meterWidth = buttonWidth;
        y += 16;

        if (devices.isEmpty()) {
            addRenderableWidget(new StringWidget(buttonX, y, buttonWidth, 20,
                    Component.translatable("screen.theparallel.mic.none_found"), font));
            y += 24;
        } else {
            for (String device : devices) {
                addRenderableWidget(Button.builder(deviceLabel(device), b -> selectDevice(device))
                        .bounds(buttonX, y, buttonWidth, 20).build());
                y += 24;
            }
        }

        addRenderableWidget(Button.builder(Component.translatable("screen.theparallel.mic.auto"), b -> selectDevice(""))
                .bounds(buttonX, y, buttonWidth, 20).build());
        y += 26;

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(buttonX, y, buttonWidth, 20).build());

        MicrophoneNoiseDetector.startTest();
    }

    private Component enabledLabel() {
        boolean on = ParallelConfig.CLIENT.microphoneHearing.get();
        return Component.translatable(on ? "screen.theparallel.mic.on" : "screen.theparallel.mic.off");
    }

    private Component sensitivityLabel() {
        double t = ParallelConfig.CLIENT.microphoneThreshold.get();
        return Component.translatable("screen.theparallel.mic.sensitivity", String.format("%.2f", t));
    }

    private Component deviceLabel(String device) {
        boolean selected = device.equals(ParallelConfig.CLIENT.microphoneDevice.get());
        return Component.literal((selected ? "> " : "") + device);
    }

    private void toggleEnabled() {
        boolean now = !ParallelConfig.CLIENT.microphoneHearing.get();
        ParallelConfig.CLIENT.microphoneHearing.set(now);
        ParallelConfig.CLIENT.microphoneHearing.save();
        enableButton.setMessage(enabledLabel());
    }

    private void adjustSensitivity(double delta) {
        double current = ParallelConfig.CLIENT.microphoneThreshold.get();
        double next = Mth.clamp(current + delta, 0.03D, 0.80D);
        ParallelConfig.CLIENT.microphoneThreshold.set(next);
        ParallelConfig.CLIENT.microphoneThreshold.save();
        sensitivityButton.setMessage(sensitivityLabel());
    }

    private void selectDevice(String device) {
        ParallelConfig.CLIENT.microphoneDevice.set(device);
        ParallelConfig.CLIENT.microphoneDevice.save();
        MicrophoneNoiseDetector.stop();
        rebuildWidgets();
        MicrophoneNoiseDetector.startTest();
    }

    private static List<String> listInputDevices() {
        List<String> out = new ArrayList<>();
        AudioFormat format = new AudioFormat(16000.0F, 16, 1, true, false);
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
        try {
            for (Mixer.Info mixerInfo : AudioSystem.getMixerInfo()) {
                try {
                    if (AudioSystem.getMixer(mixerInfo).isLineSupported(info)) {
                        out.add(mixerInfo.getName());
                    }
                } catch (Exception ignored) {
                    // Some mixers throw just from being asked; skip them.
                }
            }
        } catch (Exception ignored) {
            // No audio subsystem available (headless/CI); leave the list empty.
        }
        return out;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int panelWidth = Math.min(420, width - 24);
        int left = (width - panelWidth) / 2;
        int top = height / 2 - (90 + Math.max(1, devices.size()) * 24) / 2;
        int bottom = top + 90 + Math.max(1, devices.size() + 1) * 26 + 24;
        graphics.fill(left, top - 20, left + panelWidth, bottom, 0xEE10141A);
        graphics.fill(left, top - 20, left + panelWidth, top - 18, 0xFF63A68A);
        graphics.drawCenteredString(font, Component.translatable("screen.theparallel.mic.title"), width / 2, top - 8, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("screen.theparallel.mic.hint"), width / 2, top + 14, 0xFFB8C6C9);

        // Live level meter: green up to the current sensitivity threshold, red past it (would trigger a ping).
        float level = Mth.clamp(MicrophoneNoiseDetector.getLastLevel() / 0.6F, 0.0F, 1.0F);
        float thresholdFrac = Mth.clamp((float) (ParallelConfig.CLIENT.microphoneThreshold.get() / 0.6D), 0.0F, 1.0F);
        graphics.fill(meterLeft, meterTop, meterLeft + meterWidth, meterTop + 8, 0xFF202428);
        int filled = (int) (meterWidth * level);
        int color = level >= thresholdFrac ? 0xFFE05050 : 0xFF57C278;
        graphics.fill(meterLeft, meterTop, meterLeft + filled, meterTop + 8, color);
        int markX = meterLeft + (int) (meterWidth * thresholdFrac);
        graphics.fill(markX, meterTop - 2, markX + 1, meterTop + 10, 0xFFFFFFFF);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        MicrophoneNoiseDetector.stopTest();
        if (minecraft != null) minecraft.setScreen(null);
    }
}

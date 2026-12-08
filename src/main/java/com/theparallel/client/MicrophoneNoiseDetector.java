package com.theparallel.client;

import com.theparallel.TheParallel;
import com.theparallel.config.ParallelConfig;
import com.theparallel.network.ModNetwork;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.TargetDataLine;
import java.util.concurrent.atomic.AtomicBoolean;

/** Opt-in local RMS meter. It never stores, encodes, or transmits microphone samples. */
public final class MicrophoneNoiseDetector {
    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);
    private static volatile TargetDataLine line;
    private static volatile boolean unavailable;
    private static long lastPingNanos;
    /** While true, the meter keeps running (and reporting its level) even if hearing is off, for the setup screen's live test. */
    private static volatile boolean testMode;
    /** Latest 0.0-1.0 RMS level, for the setup screen's live meter. Not stored anywhere, just read each frame. */
    private static volatile float lastRms;

    private MicrophoneNoiseDetector() { }

    public static void tick(boolean shouldRun) {
        if (!shouldRun && !testMode) { stop(); return; }
        if (unavailable || RUNNING.get()) return;
        if (!RUNNING.compareAndSet(false, true)) return;
        Thread worker = new Thread(MicrophoneNoiseDetector::captureLoop, "TheParallel-MicrophoneMeter");
        worker.setDaemon(true);
        worker.start();
    }

    /** Starts the meter just to show a live level bar in the setup screen; never sends noise pings. */
    public static void startTest() {
        testMode = true;
        tick(true);
    }

    /** Called when the setup screen closes: stops the forced test unless real hearing is still enabled. */
    public static void stopTest() {
        testMode = false;
        if (!ParallelConfig.CLIENT.microphoneHearing.get()) stop();
    }

    /** Latest microphone level from 0.0 (silence) to roughly 1.0 (very loud), for the setup screen's meter. */
    public static float getLastLevel() {
        return lastRms;
    }

    private static void captureLoop() {
        AudioFormat format = new AudioFormat(16000.0F, 16, 1, true, false);
        try {
            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
            // Use the device the player picked in the microphone setup screen, if any; otherwise
            // automatically find the first compatible input device (USB headset, laptop mic, etc.).
            String wanted = ParallelConfig.CLIENT.microphoneDevice.get();
            TargetDataLine selected = null;
            for (Mixer.Info mixerInfo : AudioSystem.getMixerInfo()) {
                if (!wanted.isEmpty() && !wanted.equals(mixerInfo.getName())) continue;
                Mixer mixer = AudioSystem.getMixer(mixerInfo);
                if (mixer.isLineSupported(info)) {
                    try {
                        selected = (TargetDataLine) mixer.getLine(info);
                        break;
                    } catch (Exception ignored) {
                        // Try the next input device.
                    }
                }
            }
            if (selected == null && wanted.isEmpty() && AudioSystem.isLineSupported(info)) {
                selected = (TargetDataLine) AudioSystem.getLine(info);
            }
            if (selected == null) throw new IllegalStateException("No compatible microphone input device was found.");
            line = selected;
            line.open(format, 4096);
            line.start();
            byte[] buffer = new byte[2048];
            while (RUNNING.get() && (ParallelConfig.CLIENT.microphoneHearing.get() || testMode)) {
                int count = line.read(buffer, 0, buffer.length);
                if (count < 2) continue;
                double sum = 0.0D;
                int samples = count / 2;
                for (int i = 0; i + 1 < count; i += 2) {
                    short sample = (short) ((buffer[i + 1] << 8) | (buffer[i] & 0xff));
                    double normalized = sample / 32768.0D;
                    sum += normalized * normalized;
                }
                double rms = Math.sqrt(sum / Math.max(1, samples));
                lastRms = (float) rms;
                long now = System.nanoTime();
                if (!testMode && rms >= ParallelConfig.CLIENT.microphoneThreshold.get()
                        && now - lastPingNanos > 1_200_000_000L) {
                    lastPingNanos = now;
                    ModNetwork.sendNoisePing();
                }
            }
        } catch (Exception ex) {
            unavailable = true;
            TheParallel.LOGGER.warn("The Parallel microphone meter unavailable; microphone hearing has been disabled.", ex);
        } finally {
            TargetDataLine current = line;
            line = null;
            if (current != null) { try { current.stop(); } catch (Exception ignored) { } try { current.close(); } catch (Exception ignored) { } }
            RUNNING.set(false);
        }
    }

    public static void stop() {
        RUNNING.set(false);
        lastRms = 0.0F;
        // Allow a later retry if the player changes or connects a microphone while in-game.
        unavailable = false;
        TargetDataLine current = line;
        if (current != null) { try { current.stop(); } catch (Exception ignored) { } try { current.close(); } catch (Exception ignored) { } }
    }
}

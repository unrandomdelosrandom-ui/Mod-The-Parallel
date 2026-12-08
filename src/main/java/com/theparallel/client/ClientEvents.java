package com.theparallel.client;

import com.theparallel.TheParallel;
import com.theparallel.config.ParallelConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.ThreadLocalRandom;

@Mod.EventBusSubscriber(modid = TheParallel.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        ClientState.tick();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.isPaused()) { MicrophoneNoiseDetector.tick(false); return; }
        MicrophoneNoiseDetector.tick(ParallelConfig.CLIENT.microphoneHearing.get() && mc.level != null);

        float s = ClientState.sanity;
        if (s < 35.0F) {
            int interval = 24 + (int) s;
            if (mc.player.tickCount % interval == 0) {
                float vol = 0.4F + (35.0F - s) / 35.0F * 0.6F;
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_HEARTBEAT, 0.9F, vol));
            }
        }
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !ParallelConfig.CLIENT.screenShake.get()) return;
        float k = ParallelConfig.CLIENT.shakeIntensity.get().floatValue();
        float t = mc.level.getGameTime() + (float) e.getPartialTick();

        float amp = 0.0F;
        if (ClientState.shake > 0) amp += 2.5F * ClientState.shake / (float) ClientState.shakeMax;
        if (ClientState.sanity < 25.0F) amp += (25.0F - ClientState.sanity) / 25.0F * 0.5F;
        amp *= k;
        if (amp <= 0.0F) return;

        e.setPitch(e.getPitch() + (float) Math.sin(t * 1.9F) * amp);
        e.setYaw(e.getYaw() + (float) Math.sin(t * 2.3F + 1.0F) * amp);
        e.setRoll(e.getRoll() + (float) Math.sin(t * 1.3F + 2.0F) * amp * 0.6F);
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float t = mc.level.getGameTime() + (float) e.getPartialTick();
        double fov = e.getFOV();
        if (ClientState.sanity < 30.0F) {
            fov += Math.sin(t * 0.08F) * (30.0F - ClientState.sanity) / 30.0F * 3.0F;
        }
        if (ClientState.jumpscare > 0) fov -= 12.0D * ClientState.jumpscare / 30.0D;
        e.setFOV(fov);
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor e) {
        float s = ClientState.sanity;
        if (s >= 60.0F) return;
        float f = Mth.lerp(s / 60.0F, 0.35F, 1.0F);
        float red = e.getRed() * f;
        if (s < 15.0F) red = Math.max(red, (15.0F - s) / 15.0F * 0.25F);
        e.setRed(red);
        e.setGreen(e.getGreen() * f);
        e.setBlue(e.getBlue() * f);
    }

    @SubscribeEvent
    public static void onFog(ViewportEvent.RenderFog e) {
        float s = ClientState.sanity;
        if (s >= 50.0F || e.getType() != FogType.NONE || e.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;
        float far = Math.min(e.getFarPlaneDistance(), 24.0F + s * 3.0F);
        e.setFarPlaneDistance(far);
        e.setNearPlaneDistance(far * 0.25F);
        e.setCanceled(true);
    }

    /** HUD overlay: vignette, red tint, glitch bars, jumpscare flash, blackout. */
    public static void renderOverlay(ForgeGui gui, GuiGraphics g, float partialTick, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        float s = ClientState.sanity;
        ThreadLocalRandom r = ThreadLocalRandom.current();

        float danger = Mth.clamp((60.0F - s) / 60.0F, 0.0F, 1.0F);
        if (danger > 0.0F) {
            int a = (int) (danger * 170.0F);
            g.fillGradient(0, 0, w, h / 3, a << 24, 0);
            g.fillGradient(0, h - h / 3, w, h, 0, a << 24);
            int sw = Math.max(1, w / 40);
            for (int i = 0; i < 10; i++) {
                int al = (int) (a * (1.0F - i / 10.0F) * 0.8F);
                g.fill(i * sw, 0, (i + 1) * sw, h, al << 24);
                g.fill(w - (i + 1) * sw, 0, w - i * sw, h, al << 24);
            }
        }
        if (s < 15.0F) {
            int a = (int) (40.0F * (1.0F - s / 15.0F));
            g.fill(0, 0, w, h, (a << 24) | 0x600000);
        }

        boolean flashing = ParallelConfig.CLIENT.flashingEffects.get();
        if (ClientState.glitch > 0) {
            int bars = flashing ? 10 : 3;
            for (int i = 0; i < bars; i++) {
                int y = r.nextInt(h);
                int bh = 2 + r.nextInt(10);
                int col = r.nextBoolean() ? 0x6000FF5A : 0x60FF0040;
                if (!flashing) col = 0x30000000;
                g.fill(0, y, w, Math.min(h, y + bh), col);
            }
        }

        if (ClientState.jumpscare > 0) {
            float p = ClientState.jumpscare / 30.0F;
            if (flashing && ClientState.jumpscare > 24) {
                g.fill(0, 0, w, h, 0xCCFFFFFF);
            } else {
                int a = (int) (p * 200.0F);
                g.fill(0, 0, w, h, (a << 24) | 0x500000);
            }
        }

        if (ClientState.blackout > 0) {
            float p = ClientState.blackout / (float) ClientState.blackoutMax;
            int a = (int) (Mth.clamp(p, 0.0F, 1.0F) * 255.0F);
            g.fill(0, 0, w, h, a << 24);
        }

        if (ParallelConfig.CLIENT.crtEffect.get()) {
            renderCrt(mc, g, w, h, s, r);
        }

        if (ParallelConfig.CLIENT.showSanityHud.get()) {
            g.drawString(mc.font, "Sanity: " + (int) s, 4, 4, 0xFFFFFF);
        }
    }

    /**
     * CRT presentation layer, drawn entirely with GuiGraphics fill/fillGradient (no custom GL
     * state, no shader pass: safe inside a HUD overlay). Unlike a naive "one fill() per scanline
     * / per column" approach, every loop here is capped to a FIXED number of draw calls chosen
     * up front, not one tied to screen width/height - so the cost of this overlay is the same on
     * a 1080p window and on a 4K/ultrawide one, instead of scaling up with the player's monitor.
     * Everything also scales with `crtIntensity` and, optionally, with how low sanity is.
     */
    private static void renderCrt(Minecraft mc, GuiGraphics g, int w, int h, float sanity, ThreadLocalRandom r) {
        float intensity = ParallelConfig.CLIENT.crtIntensity.get().floatValue();
        if (intensity <= 0.0F) return;

        // How much worse the tape looks right now: 0 at full sanity, up to 1 extra at ~0 sanity.
        // Kept separate from `intensity` so a player can want a strong CRT look that is ALSO
        // reactive, or a strong CRT look that stays constant (crtReactsToSanity = false).
        float wear = 0.0F;
        if (ParallelConfig.CLIENT.crtReactsToSanity.get()) {
            wear = Mth.clamp((60.0F - sanity) / 60.0F, 0.0F, 1.0F);
            // Something being right next to you is its own kind of "wear", independent of sanity:
            // a fresh, high-sanity player with a Tormentor on top of them still gets the worse tape.
            wear = Math.max(wear, ClientState.proximity);
        }

        // --- Scanlines: fixed count regardless of resolution -------------------------------
        final int scanlineCount = 120;
        int lineAlpha = (int) (0x16 * intensity) << 24;
        if (lineAlpha != 0) {
            float stepY = h / (float) scanlineCount;
            for (int i = 0; i < scanlineCount; i++) {
                int y = (int) (i * stepY);
                g.fill(0, y, w, Math.min(h, y + 1), lineAlpha);
            }
        }

        // --- Shadow mask: fixed count of faint vertical columns ----------------------------
        final int maskColumns = 160;
        int maskAlpha = (int) (0x08 * intensity) << 24;
        if (maskAlpha != 0) {
            float stepX = w / (float) maskColumns;
            for (int i = 0; i < maskColumns; i += 2) {
                int x = (int) (i * stepX);
                int colW = Math.max(1, (int) stepX);
                g.fill(x, 0, Math.min(w, x + colW), h, maskAlpha);
            }
        }

        // --- Curved-glass illusion: smooth gradients instead of banded solid strips --------
        int edge = Math.max(4, Math.min(w, h) / 24);
        int edgeAlpha = (int) (0x34 * intensity) << 24;
        g.fillGradient(0, 0, edge, h, edgeAlpha, 0);
        g.fillGradient(w - edge, 0, w, h, 0, edgeAlpha);
        int vEdge = Math.max(3, h / 20);
        g.fillGradient(0, 0, w, vEdge, edgeAlpha, 0);
        g.fillGradient(0, h - vEdge, w, h, 0, edgeAlpha);

        // --- Chromatic fringe at the outermost edges, a little worse as sanity drops -------
        int fringeAlpha = (int) (0x16 * intensity * (1.0F + wear * 0.6F)) << 24;
        int fringeW = Math.max(1, w / 240);
        g.fill(0, 0, fringeW, h, fringeAlpha | 0xFF3040);
        g.fill(w - fringeW, 0, w, h, fringeAlpha | 0x3080FF);

        // --- Rolling interference band: one tick-deterministic band, stronger under wear ---
        int rollAlpha = (int) ((0x10 + wear * 0x18) * intensity) << 24;
        int rollY = (int) ((mc.level == null ? 0L : mc.level.getGameTime() * 3L) % Math.max(1, h));
        int rollH = Math.max(2, h / 180);
        g.fill(0, rollY, w, Math.min(h, rollY + rollH), rollAlpha);

        // --- Sparse analog noise streaks: more of them, and more often, as sanity drops ----
        int tickDivisor = wear > 0.5F ? 1 : 3;
        if (mc.level != null && mc.level.getGameTime() % tickDivisor == 0L) {
            int streaks = 3 + Math.round(wear * 6.0F);
            int noiseAlpha = (int) (0x18 * intensity) << 24;
            for (int i = 0; i < streaks; i++) {
                int y = r.nextInt(Math.max(1, h));
                int x = r.nextInt(Math.max(1, w));
                int streakW = Math.max(8, w / (12 + r.nextInt(18)));
                g.fill(x, y, Math.min(w, x + streakW), Math.min(h, y + 1), noiseAlpha);
            }
        }
    }
}

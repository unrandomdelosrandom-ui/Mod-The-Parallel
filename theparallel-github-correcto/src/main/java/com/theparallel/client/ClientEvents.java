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
        if (mc.player == null || mc.isPaused()) return;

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

        if (ParallelConfig.CLIENT.showSanityHud.get()) {
            g.drawString(mc.font, "Sanity: " + (int) s, 4, 4, 0xFFFFFF);
        }
    }
}

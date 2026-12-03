package com.theparallel.client;

import com.theparallel.TheParallel;
import com.theparallel.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheParallel.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {}

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.STALKER.get(), ctx -> new HauntRenderer<>(ctx, "stalker", true));
        e.registerEntityRenderer(ModEntities.TORMENTOR.get(), ctx -> new HauntRenderer<>(ctx, "tormentor", true));
        e.registerEntityRenderer(ModEntities.VIRUS.get(), ctx -> new HauntRenderer<>(ctx, "virus", false));
        e.registerEntityRenderer(ModEntities.QUAD_STALKER.get(), ctx -> new HauntRenderer<>(ctx, "quadrupedal_stalker", true));
        e.registerEntityRenderer(ModEntities.INFLUENCE.get(), ctx -> new HauntRenderer<>(ctx, "entity_of_influence", false));
        e.registerEntityRenderer(ModEntities.CULLER.get(), ctx -> new HauntRenderer<>(ctx, "despair_culler", true));
        e.registerEntityRenderer(ModEntities.ANGUISH.get(), ctx -> new HauntRenderer<>(ctx, "anguish", false));
    }

    @SubscribeEvent
    public static void onOverlays(RegisterGuiOverlaysEvent e) {
        e.registerAboveAll("parallel_fx", ClientEvents::renderOverlay);
    }
}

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
    public static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ParallelModels.STALKER, ParallelModels::stalkerLayer);
        event.registerLayerDefinition(ParallelModels.VIRUS, ParallelModels::virusLayer);
        event.registerLayerDefinition(ParallelModels.TORMENTOR, ParallelModels::tormentorLayer);
        event.registerLayerDefinition(ParallelModels.QUAD_STALKER, ParallelModels::quadrupedLayer);
        event.registerLayerDefinition(ParallelModels.INFLUENCE, ParallelModels::influenceLayer);
        event.registerLayerDefinition(ParallelModels.ANGUISH, ParallelModels::anguishLayer);
        event.registerLayerDefinition(ParallelModels.CULLER, ParallelModels::cullerLayer);
    }

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.STALKER.get(), ctx -> new ParallelEntityRenderer<>(ctx,
                new BipedalHauntModel<>(ctx.bakeLayer(ParallelModels.STALKER), BipedalHauntModel.Style.STALKER),
                "stalker", true, 0.35F));
        event.registerEntityRenderer(ModEntities.TORMENTOR.get(), ctx -> new ParallelEntityRenderer<>(ctx,
                new BipedalHauntModel<>(ctx.bakeLayer(ParallelModels.TORMENTOR), BipedalHauntModel.Style.TORMENTOR),
                "tormentor", true, 0.55F));
        event.registerEntityRenderer(ModEntities.VIRUS.get(), ctx -> new ParallelEntityRenderer<>(ctx,
                new BipedalHauntModel<>(ctx.bakeLayer(ParallelModels.VIRUS), BipedalHauntModel.Style.VIRUS),
                "virus", false, 0.35F));
        event.registerEntityRenderer(ModEntities.QUAD_STALKER.get(), ctx -> new ParallelEntityRenderer<>(ctx,
                new QuadrupedStalkerModel<>(ctx.bakeLayer(ParallelModels.QUAD_STALKER)),
                "quadrupedal_stalker", true, 0.45F));
        event.registerEntityRenderer(ModEntities.INFLUENCE.get(), ctx -> new ParallelEntityRenderer<>(ctx,
                new BipedalHauntModel<>(ctx.bakeLayer(ParallelModels.INFLUENCE), BipedalHauntModel.Style.INFLUENCE),
                "entity_of_influence", false, 0.25F));
        event.registerEntityRenderer(ModEntities.CULLER.get(), ctx -> new ParallelEntityRenderer<>(ctx,
                new QuadrupedStalkerModel<>(ctx.bakeLayer(ParallelModels.CULLER)),
                "despair_culler", true, 0.35F));
        event.registerEntityRenderer(ModEntities.ANGUISH.get(), ctx -> new ParallelEntityRenderer<>(ctx,
                new BipedalHauntModel<>(ctx.bakeLayer(ParallelModels.ANGUISH), BipedalHauntModel.Style.ANGUISH),
                "anguish", false, 0.35F));
    }

    @SubscribeEvent
    public static void onOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("parallel_fx", ClientEvents::renderOverlay);
    }
}

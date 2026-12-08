package com.theparallel.client;

import com.theparallel.TheParallel;
import com.theparallel.entity.HauntEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** Private-to-target renderer used by all custom creature rigs. */
public class ParallelEntityRenderer<T extends HauntEntity, M extends EntityModel<T>> extends MobRenderer<T, M> {
    private final ResourceLocation texture;

    public ParallelEntityRenderer(EntityRendererProvider.Context context, M model, String name,
                                  boolean glowingEyes, float shadowRadius) {
        super(context, model, shadowRadius);
        texture = new ResourceLocation(TheParallel.MODID, "textures/entity/" + name + ".png");
        if (glowingEyes) {
            ResourceLocation eyes = new ResourceLocation(TheParallel.MODID, "textures/entity/" + name + "_eyes.png");
            addLayer(new Eyes<>(this, eyes));
        }
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }

    @Override
    public boolean shouldRender(T entity, Frustum frustum, double x, double y, double z) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && entity.isVisibleTo(mc.player) && super.shouldRender(entity, frustum, x, y, z);
    }

    private static final class Eyes<T extends HauntEntity, M extends EntityModel<T>> extends EyesLayer<T, M> {
        private final RenderType renderType;
        private Eyes(RenderLayerParent<T, M> parent, ResourceLocation texture) {
            super(parent);
            renderType = RenderType.eyes(texture);
        }
        @Override public RenderType renderType() { return renderType; }
    }
}

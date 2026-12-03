package com.theparallel.client;

import com.theparallel.TheParallel;
import com.theparallel.entity.HauntEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders haunt entities with the vanilla player model (64x64 skin layout), so any normal
 * Minecraft skin can be dropped in as textures/entity/<name>.png. Only the target player sees them.
 */
public class HauntRenderer<T extends HauntEntity> extends HumanoidMobRenderer<T, HumanoidModel<T>> {
    private final ResourceLocation texture;

    public HauntRenderer(EntityRendererProvider.Context ctx, String name, boolean glowingEyes) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.0F);
        this.texture = new ResourceLocation(TheParallel.MODID, "textures/entity/" + name + ".png");
        if (glowingEyes) {
            this.addLayer(new GlowLayer<>(this, new ResourceLocation(TheParallel.MODID,
                    "textures/entity/" + name + "_eyes.png")));
        }
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }

    @Override
    public boolean shouldRender(T entity, Frustum frustum, double x, double y, double z) {
        LocalPlayer p = Minecraft.getInstance().player;
        return p != null && entity.isVisibleTo(p) && super.shouldRender(entity, frustum, x, y, z);
    }

    private static class GlowLayer<T extends HauntEntity> extends EyesLayer<T, HumanoidModel<T>> {
        private final RenderType type;

        GlowLayer(RenderLayerParent<T, HumanoidModel<T>> parent, ResourceLocation tex) {
            super(parent);
            this.type = RenderType.eyes(tex);
        }

        @Override
        public RenderType renderType() {
            return type;
        }
    }
}

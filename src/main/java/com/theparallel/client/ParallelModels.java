package com.theparallel.client;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import com.theparallel.TheParallel;

/** Custom silhouettes for the main creatures. The existing 64x64 skins remain the texture atlases. */
public final class ParallelModels {
    public static final ModelLayerLocation STALKER = layer("stalker");
    public static final ModelLayerLocation VIRUS = layer("virus");
    public static final ModelLayerLocation TORMENTOR = layer("tormentor");
    public static final ModelLayerLocation QUAD_STALKER = layer("quadrupedal_stalker");
    public static final ModelLayerLocation INFLUENCE = layer("entity_of_influence");
    public static final ModelLayerLocation ANGUISH = layer("anguish");
    public static final ModelLayerLocation CULLER = layer("despair_culler");

    private ParallelModels() {}

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(new ResourceLocation(TheParallel.MODID, name), "main");
    }

    public static LayerDefinition stalkerLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F), PartPose.offset(0, 0, 0));
        root.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F, new CubeDeformation(0.45F)), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16)
                .addBox(-2.5F, 0.0F, -1.5F, 5.0F, 14.0F, 3.0F), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-1.5F, -2.0F, -1.5F, 3.0F, 15.0F, 3.0F), PartPose.offset(-3.5F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48)
                .addBox(-1.5F, -2.0F, -1.5F, 3.0F, 15.0F, 3.0F), PartPose.offset(3.5F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F), PartPose.offset(-1.6F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48)
                .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F), PartPose.offset(1.6F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition virusLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(0, 32).addBox(-5.0F, -5.0F, -1.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(8, 32).addBox(3.0F, -6.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.35F)), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16)
                .addBox(-3.5F, 0.0F, -2.0F, 7.0F, 12.0F, 4.0F)
                .texOffs(40, 32).addBox(-5.0F, 2.0F, -1.5F, 2.0F, 6.0F, 3.0F)
                .texOffs(48, 32).addBox(3.0F, 5.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-1.5F, -2.0F, -1.5F, 3.0F, 14.0F, 3.0F), PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48)
                .addBox(-1.5F, -2.0F, -1.5F, 3.0F, 13.0F, 3.0F), PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48)
                .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offset(1.9F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition tormentorLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
        // Curved, backswept ram horns (two segments each) like the reference photos.
        root.addOrReplaceChild("horn_right", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-1.0F, -5.0F, -1.0F, 1.5F, 5.0F, 1.5F)
                .texOffs(32, 7).addBox(-1.0F, -8.5F, -2.8F, 1.5F, 4.5F, 1.5F),
                PartPose.offsetAndRotation(-3.2F, -8.0F, 0.0F, -0.55F, 0.0F, 0.18F));
        root.addOrReplaceChild("horn_left", CubeListBuilder.create().texOffs(42, 0)
                .addBox(-0.5F, -5.0F, -1.0F, 1.5F, 5.0F, 1.5F)
                .texOffs(42, 7).addBox(-0.5F, -8.5F, -2.8F, 1.5F, 4.5F, 1.5F),
                PartPose.offsetAndRotation(3.2F, -8.0F, 0.0F, -0.55F, 0.0F, -0.18F));
        root.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16)
                .addBox(-4.5F, 0.0F, -2.5F, 9.0F, 13.0F, 5.0F)
                .texOffs(40, 32).addBox(-6.5F, 0.5F, -2.5F, 2.5F, 5.0F, 5.0F)
                .texOffs(40, 42).addBox(4.0F, 0.5F, -2.5F, 2.5F, 5.0F, 5.0F), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-1.6F, -2.0F, -1.6F, 3.2F, 20.0F, 3.2F), PartPose.offset(-6.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48)
                .addBox(-1.6F, -2.0F, -1.6F, 3.2F, 20.0F, 3.2F), PartPose.offset(6.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-1.6F, 0.0F, -1.6F, 3.2F, 22.0F, 3.2F), PartPose.offset(-2.6F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48)
                .addBox(-1.6F, 0.0F, -1.6F, 3.2F, 22.0F, 3.2F), PartPose.offset(2.6F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** Tall, floating, robed silhouette with long hanging arms and a narrow mask. */
    public static LayerDefinition influenceLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.0F, -8.0F, -3.0F, 6.0F, 7.0F, 6.0F)
                .texOffs(24, 0).addBox(-1.0F, -10.0F, -2.0F, 2.0F, 3.0F, 2.0F), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-3.0F, -8.0F, -3.0F, 6.0F, 7.0F, 6.0F, new CubeDeformation(0.35F)), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16)
                .addBox(-3.0F, 0.0F, -1.5F, 6.0F, 17.0F, 3.0F)
                .texOffs(40, 32).addBox(-5.0F, 4.0F, -1.0F, 2.0F, 12.0F, 2.0F)
                .texOffs(48, 32).addBox(3.0F, 7.0F, -1.0F, 2.0F, 10.0F, 2.0F), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-1.0F, -2.0F, -1.0F, 2.0F, 17.0F, 2.0F), PartPose.offset(-4.0F, 1.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48)
                .addBox(-1.0F, -2.0F, -1.0F, 2.0F, 17.0F, 2.0F), PartPose.offset(4.0F, 1.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-1.25F, 0.0F, -1.25F, 2.5F, 11.0F, 2.5F), PartPose.offset(-1.5F, 14.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48)
                .addBox(-1.25F, 0.0F, -1.25F, 2.5F, 11.0F, 2.5F), PartPose.offset(1.5F, 14.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** Hunched, uneven body with one heavy arm and a crooked head. */
    public static LayerDefinition anguishLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.5F, -7.0F, -3.5F, 7.0F, 8.0F, 7.0F), PartPose.offset(0.0F, 1.0F, 1.0F));
        // Two huge sweeping horns curving up and outward, the creature's most recognizable feature.
        root.addOrReplaceChild("horn_right", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-1.0F, -8.0F, -1.0F, 1.6F, 8.0F, 1.6F)
                .texOffs(32, 9).addBox(-1.0F, -13.0F, -3.5F, 1.6F, 6.0F, 1.6F),
                PartPose.offsetAndRotation(-2.6F, -6.0F, 0.0F, -0.85F, 0.0F, 0.30F));
        root.addOrReplaceChild("horn_left", CubeListBuilder.create().texOffs(42, 0)
                .addBox(-0.6F, -8.0F, -1.0F, 1.6F, 8.0F, 1.6F)
                .texOffs(42, 9).addBox(-0.6F, -13.0F, -3.5F, 1.6F, 6.0F, 1.6F),
                PartPose.offsetAndRotation(2.6F, -6.0F, 0.0F, -0.85F, 0.0F, -0.30F));
        root.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-3.5F, -7.0F, -3.5F, 7.0F, 8.0F, 7.0F, new CubeDeformation(0.3F)), PartPose.offset(0.0F, 1.0F, 1.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16)
                .addBox(-3.5F, -1.0F, -2.0F, 7.0F, 13.0F, 4.0F)
                .texOffs(40, 32).addBox(-5.5F, 2.0F, -1.5F, 2.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 1.0F, 1.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-2.0F, -1.0F, -1.5F, 4.0F, 15.0F, 3.0F), PartPose.offset(-4.5F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48)
                .addBox(-1.5F, -2.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offset(4.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-1.3F, 0.0F, -1.3F, 2.6F, 20.0F, 2.6F), PartPose.offset(-1.8F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48)
                .addBox(-1.3F, 0.0F, -1.3F, 2.6F, 20.0F, 2.6F), PartPose.offset(1.8F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** Larger four-legged culler with a jagged ridge along its back. */
    public static LayerDefinition cullerLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-4.5F, -3.5F, -7.0F, 9.0F, 7.0F, 14.0F)
                .texOffs(0, 38).addBox(-4.0F, -6.0F, -5.0F, 8.0F, 3.0F, 10.0F)
                .texOffs(36, 0).addBox(-1.0F, -8.0F, -3.5F, 2.0F, 3.0F, 2.0F)
                .texOffs(44, 0).addBox(-1.0F, -8.0F, 1.0F, 2.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 14.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.5F, -3.5F, -5.0F, 7.0F, 7.0F, 6.0F)
                .texOffs(28, 0).addBox(-4.0F, -5.5F, -2.5F, 2.0F, 3.0F, 2.0F)
                .texOffs(28, 6).addBox(2.0F, -5.5F, -2.5F, 2.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 10.5F, -8.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(32, 16)
                .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 10.0F), PartPose.offset(0.0F, 13.0F, 6.0F));
        root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-1.3F, 0.0F, -1.3F, 2.6F, 15.0F, 2.6F), PartPose.offset(-4.0F, 15.0F, -5.5F));
        root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-1.3F, 0.0F, -1.3F, 2.6F, 15.0F, 2.6F), PartPose.offset(4.0F, 15.0F, -5.5F));
        root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(40, 32)
                .addBox(-1.3F, 0.0F, -1.3F, 2.6F, 15.0F, 2.6F), PartPose.offset(-4.0F, 15.0F, 5.5F));
        root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(40, 32)
                .addBox(-1.3F, 0.0F, -1.3F, 2.6F, 15.0F, 2.6F), PartPose.offset(4.0F, 15.0F, 5.5F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition quadrupedLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-4.0F, -3.0F, -7.0F, 8.0F, 6.0F, 14.0F)
                .texOffs(0, 38).addBox(-4.5F, -3.5F, -5.0F, 9.0F, 2.0F, 9.0F), PartPose.offset(0.0F, 14.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(28, 0).addBox(-3.5F, -5.0F, -2.5F, 2.0F, 3.0F, 2.0F)
                .texOffs(28, 6).addBox(1.5F, -5.0F, -2.5F, 2.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 11.0F, -8.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(32, 16)
                .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 9.0F), PartPose.offset(0.0F, 13.0F, 6.0F));
        root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-1.1F, 0.0F, -1.1F, 2.2F, 14.0F, 2.2F), PartPose.offset(-4.0F, 16.0F, -5.5F));
        root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-1.1F, 0.0F, -1.1F, 2.2F, 14.0F, 2.2F), PartPose.offset(4.0F, 16.0F, -5.5F));
        root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(40, 32)
                .addBox(-1.1F, 0.0F, -1.1F, 2.2F, 14.0F, 2.2F), PartPose.offset(-4.0F, 16.0F, 5.5F));
        root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(40, 32)
                .addBox(-1.1F, 0.0F, -1.1F, 2.2F, 14.0F, 2.2F), PartPose.offset(4.0F, 16.0F, 5.5F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}

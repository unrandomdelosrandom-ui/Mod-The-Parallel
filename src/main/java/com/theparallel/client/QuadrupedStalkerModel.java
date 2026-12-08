package com.theparallel.client;

import com.theparallel.entity.HauntEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** Low, long-bodied four-legged stalker with a moving jaw, ears and tail. */
public class QuadrupedStalkerModel<T extends HauntEntity> extends EntityModel<T> {
    private final ModelPart root, body, head, tail;
    private final ModelPart rightFrontLeg, leftFrontLeg, rightHindLeg, leftHindLeg;

    public QuadrupedStalkerModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        head = root.getChild("head");
        tail = root.getChild("tail");
        rightFrontLeg = root.getChild("right_front_leg");
        leftFrontLeg = root.getChild("left_front_leg");
        rightHindLeg = root.getChild("right_hind_leg");
        leftHindLeg = root.getChild("left_hind_leg");
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float)Math.PI / 180F);
        head.xRot = headPitch * ((float)Math.PI / 180F) + 0.05F;
        float stride = Mth.cos(limbSwing * 0.75F) * limbSwingAmount * 0.95F;
        float opposite = Mth.cos(limbSwing * 0.75F + (float)Math.PI) * limbSwingAmount * 0.95F;
        rightFrontLeg.xRot = stride;
        leftFrontLeg.xRot = opposite;
        rightHindLeg.xRot = opposite;
        leftHindLeg.xRot = stride;
        rightFrontLeg.zRot = 0.025F + limbSwingAmount * 0.035F;
        leftFrontLeg.zRot = -0.025F - limbSwingAmount * 0.035F;
        rightHindLeg.zRot = -0.02F;
        leftHindLeg.zRot = 0.02F;
        tail.xRot = 0.18F + Mth.sin(ageInTicks * 0.09F) * 0.14F;
        tail.yRot = Mth.sin(ageInTicks * 0.06F) * 0.20F;
        body.xRot = 0.02F + Mth.sin(ageInTicks * 0.12F) * 0.035F + limbSwingAmount * 0.025F;
        body.y = 14.0F + Mth.abs(Mth.sin(limbSwing * 0.75F)) * limbSwingAmount * 0.65F;
        head.zRot = Mth.sin(ageInTicks * 0.045F) * 0.035F;
        head.y += Mth.sin(ageInTicks * 0.08F) * 0.10F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}

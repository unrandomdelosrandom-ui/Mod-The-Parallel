package com.theparallel.client;

import com.theparallel.entity.HauntEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Shared animated biped rig; each creature has its own geometry layer and skin. */
public class BipedalHauntModel<T extends HauntEntity> extends HumanoidModel<T> {
    public enum Style { STALKER, VIRUS, TORMENTOR, INFLUENCE, ANGUISH }
    private final Style style;

    public BipedalHauntModel(ModelPart root, Style style) {
        super(root);
        this.style = style;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        float walk = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
        float counterWalk = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * limbSwingAmount;
        float breath = Mth.sin(ageInTicks * 0.055F);
        switch (style) {
            case STALKER -> {
                body.xRot = 0.12F + breath * 0.045F + walk * 0.035F;
                body.y = 0.0F + Mth.sin(ageInTicks * 0.11F) * 0.12F;
                rightArm.xRot = -0.24F + walk * 0.52F;
                leftArm.xRot = -0.12F + counterWalk * 0.52F;
                rightArm.zRot = -0.13F + Mth.sin(ageInTicks * 0.07F) * 0.025F;
                leftArm.zRot = 0.10F - Mth.sin(ageInTicks * 0.07F) * 0.025F;
                head.zRot = Mth.sin(ageInTicks * 0.035F) * 0.045F;
                head.xRot += Mth.sin(ageInTicks * 0.025F) * 0.025F;
            }
            case VIRUS -> {
                body.xRot = 0.18F + Mth.sin(ageInTicks * 0.12F) * 0.075F;
                body.y = Mth.sin(ageInTicks * 0.18F) * 0.16F;
                rightArm.xRot = -0.52F + walk * 0.32F;
                leftArm.xRot = 0.42F - walk * 0.28F;
                rightArm.zRot = -0.22F + Mth.sin(ageInTicks * 0.16F) * 0.04F;
                leftArm.zRot = 0.27F - Mth.sin(ageInTicks * 0.13F) * 0.04F;
                head.zRot = Mth.sin(ageInTicks * 0.11F) * 0.075F;
                head.xRot += Mth.sin(ageInTicks * 0.09F) * 0.035F;
            }
            case INFLUENCE -> {
                body.xRot = -0.05F + Mth.sin(ageInTicks * 0.06F) * 0.05F;
                body.y = Mth.sin(ageInTicks * 0.07F) * 0.22F;
                rightArm.xRot = -1.12F + walk * 0.16F;
                leftArm.xRot = -1.02F - walk * 0.16F;
                rightArm.zRot = -0.24F + Mth.sin(ageInTicks * 0.08F) * 0.035F;
                leftArm.zRot = 0.24F - Mth.sin(ageInTicks * 0.08F) * 0.035F;
                rightLeg.xRot = walk * 0.15F;
                leftLeg.xRot = -walk * 0.15F;
                head.xRot += Mth.sin(ageInTicks * 0.035F) * 0.025F;
            }
            case ANGUISH -> {
                body.xRot = 0.25F + Mth.sin(ageInTicks * 0.08F) * 0.065F;
                body.zRot = 0.035F + Mth.sin(ageInTicks * 0.045F) * 0.025F;
                head.xRot += 0.10F + Mth.sin(ageInTicks * 0.13F) * 0.09F;
                head.zRot = -0.10F + Mth.sin(ageInTicks * 0.07F) * 0.06F;
                rightArm.xRot = -0.62F + walk * 0.36F;
                leftArm.xRot = -0.16F - walk * 0.26F;
                rightArm.zRot = -0.30F;
                leftArm.zRot = 0.22F;
            }
            case TORMENTOR -> {
                body.xRot = 0.10F + breath * 0.04F + walk * 0.025F;
                body.y = Mth.sin(ageInTicks * 0.065F) * 0.10F;
                rightArm.xRot = -0.32F + walk * 0.42F;
                leftArm.xRot = -0.20F + counterWalk * 0.42F;
                rightArm.zRot = -0.20F + Mth.sin(ageInTicks * 0.09F) * 0.025F;
                leftArm.zRot = 0.18F - Mth.sin(ageInTicks * 0.09F) * 0.025F;
                head.zRot = Mth.sin(ageInTicks * 0.045F) * 0.035F;
            }
        }
    }
}

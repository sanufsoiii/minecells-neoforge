package com.github.mim1q.minecells.client.render.model;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.RunnerEntity;
import com.github.mim1q.minecells.util.animation.AnimationUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

import static net.minecraft.util.Mth.DEG_TO_RAD;

public class RunnerEntityModel extends EntityModel<RunnerEntity> {

  private final ModelPart root;
  private final ModelPart lowerTorso;
  private final ModelPart upperTorso;
  private final ModelPart leftLeg;
  private final ModelPart rightLeg;
  private final ModelPart leftArm;
  private final ModelPart rightArm;
  private final ModelPart neck;
  private final ModelPart head;

  public RunnerEntityModel(ModelPart part) {
    this.root = part.getChild("root");
    this.lowerTorso = this.root.getChild("lower_torso");
    this.upperTorso = this.lowerTorso.getChild("upper_torso");
    this.leftLeg = this.root.getChild("left_leg");
    this.rightLeg = this.root.getChild("right_leg");
    this.leftArm = this.upperTorso.getChild("left_arm");
    this.rightArm = this.upperTorso.getChild("right_arm");
    this.neck = this.upperTorso.getChild("neck");
    this.head = this.neck.getChild("head");
  }

  public static LayerDefinition getTexturedModelData() {
    MeshDefinition modelData = new MeshDefinition();
    PartDefinition modelPartData = modelData.getRoot();

    PartDefinition dRoot = modelPartData.addOrReplaceChild("root",
      CubeListBuilder.create(),
      PartPose.offset(0.0F, 24.0F, 0.0F)
    );

    PartDefinition dLowerTorso = dRoot.addOrReplaceChild("lower_torso",
      CubeListBuilder.create()
        .texOffs(32, 25)
        .addBox(-3.5F, -4.0F, -1.5F, 7, 4, 3),
      PartPose.offset(0.0F, -18.0F, 0.0F)
    );

    dRoot.addOrReplaceChild("left_leg",
      CubeListBuilder.create()
        .texOffs(32, 32)
        .addBox(-1.5F, 8.0F, -1.5F, 3, 10, 3)
        .texOffs(16, 25)
        .addBox(-2.0F, 0.0F, -2.0F, 4, 10, 4),
      PartPose.offset(2.0F, -18.0F, 0.0F)
    );

    dRoot.addOrReplaceChild("right_leg",
      CubeListBuilder.create()
        .texOffs(32, 32).mirror()
        .addBox(-1.5F, 8.0F, -1.5F, 3, 10, 3)
        .texOffs(16, 25).mirror()
        .addBox(-2.0F, 0.0F, -2.0F, 4, 10, 4),
      PartPose.offset(-2.0F, -18.0F, 0.0F)
    );

    PartDefinition dUpperTorso = dLowerTorso.addOrReplaceChild("upper_torso",
      CubeListBuilder.create()
        .texOffs(0, 14)
        .addBox(-4.0F, -5.0F, -2.5F, 8, 5, 5)
        .texOffs(21, 7)
        .addBox(3.0F, -5.0F, -3.5F, 5, 2, 7)
        .texOffs(20, 18)
        .addBox(2.5F, -6.0F, -3.0F, 7, 1, 6)
        .texOffs(21, 7).mirror()
        .addBox(-8.0F, -5.0F, -3.5F, 5, 2, 7)
        .texOffs(20, 18).mirror()
        .addBox(-9.5F, -6.0F, -3.0F, 7, 1, 6),
      PartPose.offset(0.0F, -4.0F, 0.0F)
    );

    dUpperTorso.addOrReplaceChild("left_arm",
      CubeListBuilder.create()
        .texOffs(10, 39)
        .addBox(0.0F, -1.0F, -1.5F, 2, 8, 3)
        .texOffs(22, 0)
        .addBox(-1.5F, 7.0F, -2.5F, 5, 2, 5)
        .texOffs(0, 38)
        .addBox(-1.5F, 9.0F, 0.0F, 5, 12, 0, new CubeDeformation(0.01F)),
      PartPose.offset(4.0F, -3.5F, 0.0F)
    );

    dUpperTorso.addOrReplaceChild("right_arm",
      CubeListBuilder.create()
        .texOffs(10, 39).mirror()
        .addBox(-2.0F, -1.0F, -1.5F, 2, 8, 3)
        .texOffs(22, 0).mirror()
        .addBox(-3.5F, 7.0F, -2.5F, 5, 2, 5)
        .texOffs(0, 38).mirror()
        .addBox(-3.5F, 9.0F, 0.0F, 5, 12, 0, new CubeDeformation(0.01F)),
      PartPose.offset(-4.0F, -3.5F, 0.0F)
    );

    PartDefinition dNeck = dUpperTorso.addOrReplaceChild("neck",
      CubeListBuilder.create(),
      PartPose.offset(0.0F, -5.0F, -0.5F)
    );

    dNeck.addOrReplaceChild("head",
      CubeListBuilder.create()
        .texOffs(0, 0)
        .addBox(-2.5F, -8.0F, -3.0F, 5, 8, 6),
      PartPose.ZERO
    );

    return LayerDefinition.create(modelData, 64, 64);
  }

  @Override
  public void setAngles(RunnerEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {

    // Default / walking pose
    AnimationUtils.rotateHead(headYaw, headPitch, this.head);
    AnimationUtils.bipedWalk(limbAngle, limbDistance, this.root, this.rightLeg, this.leftLeg, this.rightArm, this.leftArm, this.lowerTorso, this.upperTorso);
    this.rightArm.zRot = 35.0F * DEG_TO_RAD;
    this.leftArm.zRot = -35.0F * DEG_TO_RAD;
    this.rightArm.xRot = 0.0F;
    this.leftArm.xRot = 0.0F;
    this.upperTorso.zRot = 0.0F;
    this.upperTorso.yRot = 0.0F;
    this.lowerTorso.yRot = 0.0F;
    this.leftArm.yRot = 0.0F;
    this.rightArm.yRot = 0.0F;

    // Setup transitions of animation properties

    if (entity.isAggressive() && entity.getDeltaMovement().length() > 0.1D) {
      entity.bendAngle.setupTransitionTo(30.0F, 10.0F);
    } else {
      entity.bendAngle.setupTransitionTo(0.0F, 10.0F);
    }

    if (entity.getEntityData().get(RunnerEntity.TIMED_ATTACK_CHARGING)) {
      entity.swingChargeProgress.setupTransitionTo(1.0F, 10.0F);
    } else {
      entity.swingChargeProgress.setupTransitionTo(0.0F, 5.0F);
    }

    if (entity.getEntityData().get(RunnerEntity.TIMED_ATTACK_RELEASING)) {
      entity.swingReleaseProgress.setupTransitionTo(1.0F, 3.0F);
    } else {
      entity.swingReleaseProgress.setupTransitionTo(0.0F, 10.0F);
    }

    entity.bendAngle.update(animationProgress);
    entity.swingChargeProgress.update(animationProgress);
    entity.swingReleaseProgress.update(animationProgress);

    // Running animation
    float angle = entity.bendAngle.getValue() * DEG_TO_RAD;
    this.leftArm.xRot += angle;
    this.rightArm.xRot += angle;
    this.lowerTorso.xRot += angle * 0.5F;
    this.upperTorso.xRot += angle * 0.5F;
    this.neck.xRot = -angle;

    // Melee attack charge animation
    float swingChargeProgress = entity.swingChargeProgress.getValue();
    AnimationUtils.lerpModelPartRotation(this.leftArm, 45.0F, 15.0F, -90.0F, swingChargeProgress);
    AnimationUtils.lerpModelPartRotation(this.rightArm, -45.0F, 35.0F, -45.0F, swingChargeProgress);
    AnimationUtils.lerpModelPartRotation(this.upperTorso, 0.0F, -25.0F, -15.0F, swingChargeProgress);
    AnimationUtils.lerpModelPartRotation(this.head, 10.0F, -15.0F, 0.0F, swingChargeProgress);
    this.lowerTorso.yRot = Mth.lerp(swingChargeProgress, 0.0F, -15.0F * DEG_TO_RAD);

    // Melee attack swing animation
    float swingReleaseProgress = entity.swingReleaseProgress.getValue();
    AnimationUtils.lerpModelPartRotation(this.leftArm, -60.0F, 40.0F, 25.0F, swingReleaseProgress);
    AnimationUtils.lerpModelPartRotation(this.rightArm, 20.0F, 0.0F, 0.0F, swingReleaseProgress);
    AnimationUtils.lerpModelPartRotation(this.upperTorso, 0.0F, 10.0F, -5.0F, swingReleaseProgress);
    AnimationUtils.lerpModelPartRotation(this.lowerTorso, 0.0F, 10.0F, 0.0F, swingReleaseProgress);
    AnimationUtils.lerpModelPartRotation(this.head, 5.0F, -15.0F, 0.0F, swingReleaseProgress);
    this.head.yRot = Mth.lerp(swingChargeProgress, this.head.yRot, -15.0F * DEG_TO_RAD);
  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    this.root.render(matrices, vertices, light, overlay, color);
  }
}

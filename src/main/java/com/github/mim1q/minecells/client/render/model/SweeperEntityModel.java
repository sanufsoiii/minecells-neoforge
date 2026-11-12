package com.github.mim1q.minecells.client.render.model;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.SweeperEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import static com.github.mim1q.minecells.util.MathUtils.lerp;
import static com.github.mim1q.minecells.util.MathUtils.radians;
import static com.github.mim1q.minecells.util.animation.AnimationUtils.wobble;


public class SweeperEntityModel extends EntityModel<SweeperEntity> {
  private final ModelPart root;
  private final ModelPart torsoWrapper;
  private final ModelPart lowerTorso;
  private final ModelPart upperTorso;
  private final ModelPart neck;
  private final ModelPart head;
  private final ModelPart leftArm;
  private final ModelPart rightArm;
  private final ModelPart leftLeg;
  private final ModelPart rightLeg;

  public SweeperEntityModel(ModelPart root) {
    this.root = root;
    this.torsoWrapper = root.getChild("torso_wrapper");
    this.lowerTorso = torsoWrapper.getChild("lower_torso");
    this.upperTorso = lowerTorso.getChild("upper_torso");
    this.neck = upperTorso.getChild("neck");
    this.head = neck.getChild("head");
    this.leftArm = upperTorso.getChild("left_arm");
    this.rightArm = upperTorso.getChild("right_arm");
    this.leftLeg = torsoWrapper.getChild("left_leg");
    this.rightLeg = root.getChild("right_leg");
  }

  @Override
  public void setAngles(SweeperEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
    lowerTorso.xRot = radians(10F) + wobble(animationProgress, 0.1F, 5F);
    upperTorso.xRot = radians(10F) + wobble(animationProgress, 0.1F, 5F, -15F);
    lowerTorso.zRot = radians(-10F + limbDistance * 35F);
    upperTorso.zRot = radians(5F + limbDistance * 25F);

    neck.xRot = radians(headPitch) - upperTorso.xRot - lowerTorso.xRot;
    head.yRot = radians(headYaw);

    leftArm.xRot = (float) Math.sin(limbAngle * 0.5F) * limbDistance - wobble(animationProgress, 0.1F, 15F, -30F) - radians(20F);
    rightArm.xRot = radians(30F) - (lowerTorso.xRot + upperTorso.xRot) * 0.65F;
    rightArm.zRot = radians(15F - limbDistance * 50F);
    rightArm.yRot = -radians(limbDistance * 15F);
    rightLeg.xRot = (float) Math.sin(limbAngle * 0.5) * limbDistance;
    leftArm.zRot = -radians(limbDistance * 45F);
    leftLeg.xRot = -this.rightLeg.xRot;

    // Sweeping charge

    entity.sweepCharge.update(animationProgress);
    var charge = entity.sweepCharge.getValue();
    upperTorso.yRot = radians(30F * charge);
    rightArm.zRot += radians(40F * charge);
    rightArm.yRot += radians(20F * charge);
    torsoWrapper.zRot = -radians(20F * charge);
    leftArm.zRot -= radians(60F * charge);
    leftArm.xRot -= radians(20F * charge);

    entity.sweepRelease.update(animationProgress);
    var release = entity.sweepRelease.getValue();
    upperTorso.yRot = lerp(upperTorso.yRot, radians(-15F), release);
    lowerTorso.yRot = lerp(upperTorso.yRot, radians(-15F), release);
    upperTorso.xRot += radians(10F * release);
    lowerTorso.zRot += radians(10F * release);
    upperTorso.zRot += radians(10F * release);
    rightArm.xRot -= radians(90F * release);
    rightArm.yRot -= radians(30F * release);
    rightArm.zRot += radians(15F * release);

    // Rolling animation

    var rollAnimation = entity.rollCharge.update(animationProgress);

    head.xRot = radians(rollAnimation * 20F);
    upperTorso.xRot += radians(rollAnimation * 20F);
    lowerTorso.xRot += radians(rollAnimation * 45F);
    leftArm.xRot -= radians(rollAnimation * 50F);
    leftArm.zRot += radians(rollAnimation * 15F);
    rightArm.xRot -= radians(rollAnimation * 50F);
    rightArm.zRot -= radians(rollAnimation * 15F);

    var rollPitch = entity.getRollAnimation(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
    torsoWrapper.xRot = -radians(rollPitch);
    rightLeg.xRot += torsoWrapper.xRot;
//    root.pivotY = -rollAnimation * 8F;
  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    this.root.render(matrices, vertices, light, overlay, color);
  }

  public static LayerDefinition getTexturedModelData() {
    MeshDefinition modelData = new MeshDefinition();
    PartDefinition modelPartData = modelData.getRoot();
    PartDefinition torso_wrapper = modelPartData.addOrReplaceChild("torso_wrapper", CubeListBuilder.create(), PartPose.offset(-4.0F, 14.0F, 0.0F));
    PartDefinition lower_torso = torso_wrapper.addOrReplaceChild("lower_torso", CubeListBuilder.create().texOffs(0, 17).addBox(-6.0F, -10.0F, -3.0F, 12.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, 0.0F, 0.0F));
    PartDefinition upper_torso = lower_torso.addOrReplaceChild("upper_torso", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -8.0F, -7.5F, 12.0F, 8.0F, 9.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, -10.0F, 2.5F));
    PartDefinition neck = upper_torso.addOrReplaceChild("neck", CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, -7.5F));
    neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(12, 51).addBox(-3.0F, -4.0F, -6.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
    upper_torso.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 48).addBox(0.0F, -1.5F, -1.5F, 3.0F, 24.0F, 3.0F, new CubeDeformation(0.0F))
      .texOffs(42, 0).addBox(-0.5F, -2.5F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, -4.5F, -2.5F));
    PartDefinition right_arm = upper_torso.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(31, 28).addBox(-5.0F, -2.5F, -2.5F, 5.0F, 24.0F, 5.0F, new CubeDeformation(0.0F))
      .texOffs(0, 33).addBox(-6.9F, -3.5F, -3.5F, 7.0F, 8.0F, 7.0F, new CubeDeformation(0.0F))
      .texOffs(36, 11).addBox(-5.5F, 17.0F, -3.0F, 6.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.0F, -3.5F, -2.5F));
    right_arm.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -4.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, -2.5F, 0.0F, 0.0F, 0.0F, -0.7854F));
    right_arm.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -5.0F, -2.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, -3.5F, -0.5F, 0.3491F, 0.0F, -0.3491F));
    right_arm.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -5.0F, 0.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, -3.5F, 0.5F, -0.3491F, 0.0F, -0.3491F));
    torso_wrapper.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(51, 41).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(7.5F, 0.0F, -0.5F));
    modelPartData.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(51, 28).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.5F, 14.0F, -0.5F));
    return LayerDefinition.create(modelData, 128, 128);
  }
}

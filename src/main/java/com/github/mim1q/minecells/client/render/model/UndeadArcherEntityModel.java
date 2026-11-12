package com.github.mim1q.minecells.client.render.model;

import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.UndeadArcherEntity;
import com.github.mim1q.minecells.util.animation.AnimationUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.HumanoidArm;

import static net.minecraft.util.Mth.DEG_TO_RAD;

public class UndeadArcherEntityModel extends EntityModel<UndeadArcherEntity> implements ArmedModel {

  private final ModelPart root;
  private final ModelPart rightLeg;
  private final ModelPart leftLeg;
  private final ModelPart leftArm;
  private final ModelPart rightArm;
  private final ModelPart head;

  public UndeadArcherEntityModel(ModelPart root) {
    this.root = root.getChild("root");
    ModelPart waist = this.root.getChild("waist");
    this.rightLeg = waist.getChild("right_leg");
    this.leftLeg = waist.getChild("left_leg");
    ModelPart torso = waist.getChild("torso");
    this.leftArm = torso.getChild("left_arm");
    this.rightArm = torso.getChild("right_arm");
    ModelPart neck = torso.getChild("neck");
    this.head = neck.getChild("head");
  }

  public static LayerDefinition getTexturedModelData() {
    MeshDefinition modelData = new MeshDefinition();
    PartDefinition modelPartData = modelData.getRoot();

    PartDefinition dRoot = modelPartData.addOrReplaceChild("root",
      CubeListBuilder.create(),
      PartPose.offset(0.0F, 24.0F, 0.0F));

    PartDefinition dWaist = dRoot.addOrReplaceChild("waist",
      CubeListBuilder.create()
        .texOffs(27, 11)
        .addBox(-4.0F, -2.0F, -2.5F, 8, 2, 5),
      PartPose.offset(0.0F, -13.0F, 0.0F));

    dWaist.addOrReplaceChild("right_leg",
      CubeListBuilder.create()
        .texOffs(0, 46)
        .addBox(-1.0F, -1.0F, -1.0F, 2, 14, 2)
        .texOffs(24, 40)
        .addBox(-1.5F, 0.0F, -2.0F, 3, 9, 4),
      PartPose.offset(-2.0F, 0.0F, 0.0F));

    dWaist.addOrReplaceChild("left_leg",
      CubeListBuilder.create()
        .texOffs(8, 46)
        .addBox(-1.0F, -1.0F, -1.0F, 2, 14, 2)
        .texOffs(50, 29)
        .addBox(-1.5F, 0.0F, -2.0F, 3, 9, 4),
      PartPose.offset(2.0F, 0.0F, 0.0F));

    PartDefinition dTorso = dWaist.addOrReplaceChild("torso",
      CubeListBuilder.create()
        .texOffs(50, 0)
        .addBox(-1.0F, -9.0F, -1.0F, 2, 10, 2)
        .texOffs(23, 29)
        .addBox(-4.0F, -9.0F, -3.5F, 8, 6, 5),
      PartPose.offset(0.0F, -2.0F, 0.5F));

    dTorso.addOrReplaceChild("left_arm",
      CubeListBuilder.create()
        .texOffs(16, 46)
        .addBox(0.25F, -1.0F, -1.0F, 2, 12, 2)
        .texOffs(30, 0)
        .addBox(-0.5F, -2.0F, -1.5F, 3, 5, 3),
      PartPose.offset(4.0F, -8.0F, -1.0F));

    dTorso.addOrReplaceChild("right_arm",
      CubeListBuilder.create()
        .texOffs(45, 18)
        .addBox(-2.0F, -1.0F, -1.0F, 2, 12, 2)
        .texOffs(33, 21)
        .addBox(-2.5F, -2.0F, -1.5F, 3, 5, 3),
      PartPose.offset(-4.0F, -8.0F, -1.0F));

    dTorso.addOrReplaceChild("scarf",
      CubeListBuilder.create()
        .texOffs(0, 11)
        .addBox(-4.5F, -2.0F, -4.5F, 9, 4, 9),
      PartPose.offsetAndRotation(0.0F, -9.0F, -1.0F, 30.0F * DEG_TO_RAD, 0.0F, 0.0F));

    PartDefinition dNeck = dTorso.addOrReplaceChild("neck",
      CubeListBuilder.create(),
      PartPose.offset(0.0F, -9.0F, -2.0F));

    dNeck.addOrReplaceChild("head",
      CubeListBuilder.create()
        .texOffs(0, 34)
        .addBox(-3.0F, -6.0F, -3.0F, 6, 6, 6)
        .texOffs(36, 51)
        .addBox(-3.5F, -6.0F, -3.5F, 7, 6, 7)
        .texOffs(0, 0)
        .addBox(-5.0F, -7.0F, -5.0F, 10, 1, 10)
        .texOffs(0, 24)
        .addBox(-3.0F, -9.0F, -3.0F, 6, 2, 8),
      PartPose.offset(0.0F, 0.0F, 0.0F));

    return LayerDefinition.create(modelData, 64, 64);
  }

  @Override
  public void setupAnim(UndeadArcherEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
    AnimationUtils.rotateHead(headYaw, headPitch, this.head);
    AnimationUtils.bipedWalk(limbAngle, limbDistance, this.root, this.rightLeg, this.leftLeg, this.rightArm, this.leftArm, null, null);
    this.leftArm.zRot = 0.0F;
    this.leftArm.yRot = 0.0F;
    this.rightArm.xRot *= 0.2F;
    this.rightArm.xRot -= 60.0F * DEG_TO_RAD;
    this.rightArm.yRot = 0.0F;
    this.leftArm.z = -1.0F;

    // Shooting animation

    float rightArmPitch = -90.0F * DEG_TO_RAD;
    float rightArmYaw = -15.0F * DEG_TO_RAD;
    float leftArmPitch = -90.0F * DEG_TO_RAD;
    float leftArmYaw = 30.0F * DEG_TO_RAD;

    entity.handsUpProgess.update(animationProgress);
    float delta = entity.handsUpProgess.getValue();
    entity.pullProgress.update(animationProgress);
    float deltaPull = entity.pullProgress.getValue();

    leftArm.z = 2.0F - delta * 4.0F;
    leftArm.x = 4.0F + delta;
    leftArm.yRot = (15.0F * delta + 15.0F * deltaPull) * DEG_TO_RAD;

    this.rightArm.xRot = rightArmPitch * delta;
    this.leftArm.xRot = leftArmPitch * delta;
    this.leftArm.yRot += leftArmYaw * delta;
    this.rightArm.yRot += rightArmYaw * delta;
  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    this.root.render(matrices, vertices, light, overlay, color);
  }

  @Override
  public void translateToHand(HumanoidArm arm, PoseStack matrices) {
    matrices.translate(0.0F, 0.5F, 0.0F);
    if (arm == HumanoidArm.RIGHT) {
      this.rightArm.translateAndRotate(matrices);
    } else {
      this.leftArm.translateAndRotate(matrices);
    }
  }
}

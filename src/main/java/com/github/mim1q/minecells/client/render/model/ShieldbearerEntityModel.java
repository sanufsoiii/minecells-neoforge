package com.github.mim1q.minecells.client.render.model;

import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.ShieldbearerEntity;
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
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Quaternionf;

import static net.minecraft.util.Mth.HALF_PI;
import static net.minecraft.util.Mth.DEG_TO_RAD;

public class ShieldbearerEntityModel extends EntityModel<ShieldbearerEntity> implements ArmedModel {

  private final ModelPart root;
  private final ModelPart leftLeg;
  private final ModelPart rightLeg;
  private final ModelPart lowerTorso;
  private final ModelPart upperTorso;
  private final ModelPart leftArm;
  private final ModelPart rightArm;
  private final ModelPart neck;
  private final ModelPart head;

  public ShieldbearerEntityModel(ModelPart root) {
    this.root = root.getChild("root");
    ModelPart waist = this.root.getChild("waist");
    this.leftLeg = waist.getChild("left_leg");
    this.rightLeg = waist.getChild("right_leg");
    this.lowerTorso = waist.getChild("lower_torso");
    this.upperTorso = this.lowerTorso.getChild("upper_torso");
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
      PartPose.offset(0.0F, 24.0F, 0.0F));

    PartDefinition dWaist = dRoot.addOrReplaceChild("waist",
      CubeListBuilder.create()
        .texOffs(20, 20)
        .addBox(-4.0F, 0.0F, -2.0F, 8, 3, 4),
      PartPose.offset(0.0F, -15.0F, 0.0F));

    dWaist.addOrReplaceChild("left_leg",
      CubeListBuilder.create()
        .texOffs(26, 0)
        .addBox(0.0F, -1.0F, 0.0F, 3, 14, 3),
      PartPose.offset(0.5F, 2.0F, -1.5F));

    dWaist.addOrReplaceChild("right_leg",
      CubeListBuilder.create()
        .texOffs(0, 24)
        .addBox(0.0F, -1.0F, 0.0F, 3, 14, 3),
      PartPose.offset(-3.5F, 2.0F, -1.5F));

    PartDefinition dLowerTorso = dWaist.addOrReplaceChild("lower_torso",
      CubeListBuilder.create()
        .texOffs(32, 27)
        .addBox(-2.0F, -5.0F, -1.0F, 4, 6, 2),
      PartPose.offset(0.0F, 0.0F, 0.5F));

    PartDefinition dUpperTorso = dLowerTorso.addOrReplaceChild("upper_torso",
      CubeListBuilder.create()
        .texOffs(0, 1)
        .addBox(-4.0F, -4.0F, -2.5F, 8.0F, 5.0F, 5.0F),
      PartPose.offset(0.0F, -5.0F, -1.0F));

    dUpperTorso.addOrReplaceChild("wing_1",
      CubeListBuilder.create()
        .texOffs(0, 41)
        .addBox(0.0F, -2.0F, -2.0F, 0, 3, 4, new CubeDeformation(0.01F)),
      PartPose.offsetAndRotation(2.0F, -2.0F, 4.0F, 10.0F * DEG_TO_RAD, 0.0F, 0.0F));

    dUpperTorso.addOrReplaceChild("wing_2",
      CubeListBuilder.create()
        .texOffs(0, 41)
        .addBox(0.0F, -2.0F, -2.0F, 0, 3, 4, new CubeDeformation(0.01F)),
      PartPose.offsetAndRotation(-2.0F, -2.0F, 4.0F, 10.0F * DEG_TO_RAD, 0.0F, 0.0F));

    dUpperTorso.addOrReplaceChild("wing_3",
      CubeListBuilder.create()
        .texOffs(38, 0)
        .addBox(0.0F, 0.0F, 0.0F, 0, 2, 4, new CubeDeformation(0.01F)),
      PartPose.offsetAndRotation(1.5F, -1.0F, 1.0F, -45.0F * DEG_TO_RAD, 0.0F, 0.0F));

    dUpperTorso.addOrReplaceChild("wing_4",
      CubeListBuilder.create()
        .texOffs(38, 0)
        .addBox(0.0F, 0.0F, 0.0F, 0, 2, 4, new CubeDeformation(0.01F)),
      PartPose.offsetAndRotation(-1.5F, -1.0F, 1.0F, -45.0F * DEG_TO_RAD, 0.0F, 0.0F));

    dUpperTorso.addOrReplaceChild("left_arm",
      CubeListBuilder.create()
        .texOffs(22, 27)
        .addBox(0.0F, -1.5F, -1.5F, 2, 12, 3),
      PartPose.offset(4.0F, -2.5F, 0.0F));

    dUpperTorso.addOrReplaceChild("right_arm",
      CubeListBuilder.create()
        .texOffs(12, 24)
        .addBox(-2.0F, -1.5F, -1.5F, 2, 12, 3),
      PartPose.offset(-4.0F, -2.5F, 0.0F));

    PartDefinition dNeck = dUpperTorso.addOrReplaceChild("neck",
      CubeListBuilder.create(),
      PartPose.offset(0.0F, -4.0F, -0.5F));

    dNeck.addOrReplaceChild("head",
      CubeListBuilder.create()
        .texOffs(0, 11)
        .addBox(-3.0F, -7.0F, -3.0F, 6, 7, 6),
      PartPose.ZERO);

    return LayerDefinition.create(modelData, 64, 64);
  }

  @Override
  public void setupAnim(ShieldbearerEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
    AnimationUtils.rotateHead(headYaw, headPitch, this.head);
    AnimationUtils.bipedWalk(limbAngle, limbDistance, this.root, this.rightLeg, this.leftLeg, this.rightArm, this.leftArm, this.lowerTorso, this.upperTorso);

    this.upperTorso.xRot *= 10.0F;
    this.lowerTorso.xRot *= 5.0F;

    this.lowerTorso.xRot += 10.0F * DEG_TO_RAD;
    this.upperTorso.xRot += 10.0F * DEG_TO_RAD;

    this.leftArm.xRot -= 20.0F * DEG_TO_RAD;

    this.neck.xRot = -20.0F * DEG_TO_RAD;

    this.rightArm.xRot = -0.9424779F;
    this.rightArm.yRot = -0.5235988F;
  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    this.root.render(matrices, vertices, light, overlay, color);
  }

  @Override
  public void translateToHand(HumanoidArm arm, PoseStack matrices) {
    matrices.translate(0.3F, 0.6F, -0.3F);
    matrices.mulPose(new Quaternionf().rotationXYZ(HALF_PI, 0, HALF_PI));
  }
}
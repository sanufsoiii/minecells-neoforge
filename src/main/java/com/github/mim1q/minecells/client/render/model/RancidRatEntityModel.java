package com.github.mim1q.minecells.client.render.model;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.RancidRatEntity;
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

public class RancidRatEntityModel extends EntityModel<RancidRatEntity> {

  private final ModelPart root;
  private final ModelPart body;
  private final ModelPart head;
  private final ModelPart leftHindLeg;
  private final ModelPart rightHindLeg;
  private final ModelPart leftFrontLeg;
  private final ModelPart rightFrontLeg;
  private final ModelPart[] tail = new ModelPart[3];

  public RancidRatEntityModel(ModelPart root) {
    this.root = root.getChild("root");
    this.body = this.root.getChild("body");
    this.head = this.body.getChild("head");
    this.leftHindLeg = this.body.getChild("left_hind_leg");
    this.rightHindLeg = this.body.getChild("right_hind_leg");
    this.leftFrontLeg = this.body.getChild("left_front_leg");
    this.rightFrontLeg = this.body.getChild("right_front_leg");
    this.tail[0] = this.body.getChild("tail_0");
    this.tail[1] = this.tail[0].getChild("tail_1");
    this.tail[2] = this.tail[1].getChild("tail_2");
  }

  public static LayerDefinition getTexturedModelData() {
    MeshDefinition modelData = new MeshDefinition();
    PartDefinition modelPartData = modelData.getRoot();

    PartDefinition dRoot = modelPartData.addOrReplaceChild("root",
      CubeListBuilder.create(),
      PartPose.offset(0.0F, 24.0F, 0.0F)
    );

    PartDefinition dBody = dRoot.addOrReplaceChild("body",
      CubeListBuilder.create()
        .texOffs(0, 0)
        .addBox(-3.0F, -5.0F, -5.0F, 6, 5, 10)
        .texOffs(0, 15)
        .addBox(-4.0F, -9.0F, 0.5F, 5, 5, 5)
        .texOffs(28, 15)
        .addBox(1.0F, -6.0F, 1.5F, 3, 3, 3)
        .addBox(-4.5F, -6.0F, -3.0F, 3, 3, 3)
        .texOffs(22, 0)
        .addBox(0.0F, -7.5F, -4.0F, 4, 4, 4),
      PartPose.offset(0.0F, -3.0F, 3.0F)
    );

    dBody.addOrReplaceChild("head",
      CubeListBuilder.create()
        .texOffs(14, 19)
        .addBox(-2.0F, -2.0F, -6.0F, 4, 4, 6)
        .texOffs(14, 29)
        .addBox(-3.5F, -4.0F, -1.0F, 7, 4, 0, new CubeDeformation(0.01F)),
      PartPose.offset(0.0F, -2.0F, -5.0F)
    );

    dBody.addOrReplaceChild("left_hind_leg",
      CubeListBuilder.create()
        .texOffs(0, 0)
        .addBox(-1.0F, 0.0F, -1.0F, 2, 3, 2),
      PartPose.offset(-2.0F, 0.0F, 3.0F)
    );

    dBody.addOrReplaceChild("right_hind_leg",
      CubeListBuilder.create()
        .texOffs(0, 0)
        .mirror()
        .addBox(-1.0F, 0.0F, -1.0F, 2, 3, 2),
      PartPose.offset(2.0F, 0.0F, 3.0F)
    );

    dBody.addOrReplaceChild("left_front_leg",
      CubeListBuilder.create()
        .texOffs(0, 0)
        .addBox(-1.0F, 0.0F, -1.0F, 2, 3, 2),
      PartPose.offset(-2.0F, 0.0F, -4.0F)
    );

    dBody.addOrReplaceChild("right_front_leg",
      CubeListBuilder.create()
        .texOffs(0, 0)
        .mirror()
        .addBox(-1.0F, 0.0F, -1.0F, 2, 3, 2),
      PartPose.offset(2.0F, 0.0F, -4.0F)
    );

    PartDefinition dTail0 = dBody.addOrReplaceChild("tail_0",
      CubeListBuilder.create()
        .texOffs(0, 25)
        .addBox(-0.5F, -0.5F, 0.0F, 1, 1, 6),
      PartPose.offset(0.0F, -3.5F, 5.0F)
    );

    PartDefinition dTail1 = dTail0.addOrReplaceChild("tail_1",
      CubeListBuilder.create()
        .texOffs(0, 25)
        .addBox(-0.5F, -0.5F, 0.0F, 1, 1, 6),
      PartPose.offset(0.0F, 0.0F, 6.0F)
    );

    dTail1.addOrReplaceChild("tail_2",
      CubeListBuilder.create()
        .texOffs(0, 25)
        .addBox(-0.5F, -0.5F, 0.0F, 1, 1, 6),
      PartPose.offset(0.0F, 0.0F, 6.0F)
    );

    return LayerDefinition.create(modelData, 64, 64);
  }

  @Override
  public void setupAnim(RancidRatEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
    AnimationUtils.rotateHead(headYaw, headPitch, this.head);
    ratWalk(limbAngle, limbDistance, this.root, this.body, this.leftHindLeg, this.rightHindLeg, this.leftFrontLeg, this.rightFrontLeg);

    float multiplier = 1.0F - limbDistance;
    for (int i = 0; i < 3; i++) {
      tail[i].xRot = (float) Math.sin(animationProgress * 0.5F - i) * 10.0F * DEG_TO_RAD * limbDistance;
      tail[i].xRot += (float) Math.sin(animationProgress * 0.25F - i) * 5.0F * DEG_TO_RAD * multiplier;
    }
    tail[0].xRot -= 25.0F * DEG_TO_RAD * multiplier;
    tail[1].xRot += 15.0F * DEG_TO_RAD * multiplier;
    tail[2].xRot += 15.0F * DEG_TO_RAD * multiplier;

    float torsoRotation = entity.isLeapCharging() ? -30.0F : 0.0F;
    torsoRotation *= DEG_TO_RAD;
    entity.torsoRotation.setupTransitionTo(torsoRotation, 5.0F);
    entity.torsoRotation.update(animationProgress);

    this.body.xRot += entity.torsoRotation.getValue();
    this.head.xRot -= entity.torsoRotation.getValue();
    this.tail[0].xRot -= entity.torsoRotation.getValue();
  }

  public static void ratWalk(float limbAngle, float limbDistance, ModelPart root, ModelPart body, ModelPart leftHindLeg, ModelPart rightHindLeg, ModelPart leftFrontLeg, ModelPart rightFrontLeg) {
    rightFrontLeg.xRot = Mth.sin(limbAngle) * limbDistance * 45.0F * DEG_TO_RAD;
    leftFrontLeg.xRot = -rightFrontLeg.xRot;
    rightHindLeg.xRot = -rightFrontLeg.xRot;
    leftHindLeg.xRot = rightFrontLeg.xRot;
    body.xRot = Mth.sin(limbAngle) * limbDistance * 10.0F * DEG_TO_RAD;
    root.y = 24.0F - Mth.abs(Mth.sin(limbAngle * 0.5F)) * limbDistance;
  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    this.root.render(matrices, vertices, light, overlay, color);
  }
}

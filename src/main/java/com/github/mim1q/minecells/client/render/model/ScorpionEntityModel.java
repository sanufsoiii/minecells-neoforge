package com.github.mim1q.minecells.client.render.model;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.ScorpionEntity;
import com.github.mim1q.minecells.util.MathUtils;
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

public class ScorpionEntityModel extends EntityModel<ScorpionEntity> {

  private final ModelPart root;
  private final ModelPart[] tail = new ModelPart[5];
  private final ModelPart body;
  private final ModelPart head;
  private final ModelPart rightHindLeg;
  private final ModelPart leftHindLeg;
  private final ModelPart rightFrontLeg;
  private final ModelPart leftFrontLeg;

  private boolean shouldRender = false;

  public ScorpionEntityModel(ModelPart bone) {
    this.root = bone.getChild("root");
    this.body = this.root.getChild("body");
    this.tail[0] = body.getChild("tail_0");
    for (int i = 1; i < tail.length; i++) {
      this.tail[i] = this.tail[i - 1].getChild("tail_" + i);
    }
    this.head = this.body.getChild("head");
    this.leftHindLeg = this.root.getChild("left_hind_leg");
    this.leftFrontLeg = this.root.getChild("left_front_leg");
    this.rightHindLeg = this.root.getChild("right_hind_leg");
    this.rightFrontLeg = this.root.getChild("right_front_leg");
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
        .addBox(-4.0F, -6.0F, -6.0F, 8, 6, 12),
      PartPose.offset(0.0F, -4.0F, 0.0F)
    );

    dBody.addOrReplaceChild("plate_0",
      CubeListBuilder.create()
        .texOffs(28, 0)
        .addBox(-4.0F, 0.0F, 0.0F, 8, 2, 9, new CubeDeformation(0.02F)),
      PartPose.offsetAndRotation(0.0F, -6.0F, -6.0F, MathUtils.radians(40.0F), 0.0F, 0.0F)
    );

    dBody.addOrReplaceChild("plate_1",
      CubeListBuilder.create()
        .texOffs(28, 0)
        .addBox(-4.0F, 0.0F, 0.0F, 8, 2, 9, new CubeDeformation(0.01F)),
      PartPose.offsetAndRotation(0.0F, -6.0F, -3.0F, MathUtils.radians(25.0F), 0.0F, 0.0F)
    );

    dRoot.addOrReplaceChild("left_front_leg",
      CubeListBuilder.create()
        .texOffs(0, 14)
        .addBox(0.0F, 0.0F, -2.0F, 0, 9, 4, new CubeDeformation(0.01F)),
      PartPose.offsetAndRotation(4.5F, -9.0F, -5.5F, 0.0F, MathUtils.radians(25.0F), 0.0F)
    );

    dRoot.addOrReplaceChild("left_hind_leg",
      CubeListBuilder.create()
        .texOffs(0, 14)
        .addBox(0.0F, 0.0F, -2.0F, 0, 9, 4, new CubeDeformation(0.01F)),
      PartPose.offsetAndRotation(4.5F, -9.0F, 5.5F, 0.0F, MathUtils.radians(-25.0F), 0.0F)
    );

    dRoot.addOrReplaceChild("right_front_leg",
      CubeListBuilder.create()
        .texOffs(0, 14)
        .addBox(0.0F, 0.0F, -2.0F, 0, 9, 4, new CubeDeformation(0.01F)),
      PartPose.offsetAndRotation(-4.5F, -9.0F, -5.5F, 0.0F, MathUtils.radians(-25.0F), 0.0F)
    );

    dRoot.addOrReplaceChild("right_hind_leg",
      CubeListBuilder.create()
        .texOffs(0, 14)
        .addBox(0.0F, 0.0F, -2.0F, 0, 9, 4, new CubeDeformation(0.01F)),
      PartPose.offsetAndRotation(-4.5F, -9.0F, 5.5F, 0.0F, MathUtils.radians(25.0F), 0.0F)
    );

    PartDefinition dHead = dBody.addOrReplaceChild("head",
      CubeListBuilder.create()
        .texOffs(26, 37)
        .addBox(-3.5F, -3.5F, -5.0F, 7, 7, 5),
      PartPose.offset(0.0F, -3.0F, -6.0F)
    );

    PartDefinition dUpperRightMandible = dHead.addOrReplaceChild("upper_right_mandible",
      CubeListBuilder.create()
        .texOffs(0, 45)
        .addBox(-1.0F, -2.0F, -1.0F, 2, 3, 1),
      PartPose.offsetAndRotation(-2.5F, -3.0F, -5.0F, MathUtils.radians(45.0F), 0.0F, MathUtils.radians(-30.0F))
    );

    dUpperRightMandible.addOrReplaceChild("upper_right_spike",
      CubeListBuilder.create()
        .texOffs(6, 45)
        .addBox(-0.5F, -2.0F, -1.0F, 1, 2, 1),
      PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, MathUtils.radians(45.0F), 0.0F, 0.0F)
    );

    PartDefinition dUpperLeftMandible = dHead.addOrReplaceChild("upper_left_mandible",
      CubeListBuilder.create()
        .texOffs(0, 45)
        .addBox(-1.0F, -2.0F, -1.0F, 2, 3, 1),
      PartPose.offsetAndRotation(2.5F, -3.0F, -5.0F, MathUtils.radians(45.0F), 0.0F, MathUtils.radians(30.0F))
    );

    dUpperLeftMandible.addOrReplaceChild("upper_left_spike",
      CubeListBuilder.create()
        .texOffs(6, 45)
        .addBox(-0.5F, -2.0F, -1.0F, 1, 2, 1),
      PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, MathUtils.radians(45.0F), 0.0F, 0.0F)
    );

    PartDefinition dLowerLeftMandible = dHead.addOrReplaceChild("lower_left_mandible",
      CubeListBuilder.create()
        .texOffs(0, 45).mirror()
        .addBox(-1.0F, -1.0F, -1.0F, 2, 3, 1),
      PartPose.offsetAndRotation(2.5F, 3.0F, -5.0F, MathUtils.radians(-45.0F), 0.0F, MathUtils.radians(-30.0F))
    );

    dLowerLeftMandible.addOrReplaceChild("lower_left_spike",
      CubeListBuilder.create()
        .texOffs(6, 45)
        .addBox(-0.5F, 0.0F, -1.0F, 1, 2, 1),
      PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, MathUtils.radians(-45.0F), 0.0F, 0.0F)
    );

    PartDefinition dLowerRightMandible = dHead.addOrReplaceChild("lower_right_mandible",
      CubeListBuilder.create()
        .texOffs(0, 45).mirror()
        .addBox(-1.0F, -1.0F, -1.0F, 2, 3, 1),
      PartPose.offsetAndRotation(-2.5F, 3.0F, -5.0F, MathUtils.radians(-45.0F), 0.0F, MathUtils.radians(30.0F))
    );

    dLowerRightMandible.addOrReplaceChild("lower_right_spike",
      CubeListBuilder.create()
        .texOffs(6, 45)
        .addBox(-0.5F, 0.0F, -1.0F, 1, 2, 1),
      PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, MathUtils.radians(-45.0F), 0.0F, 0.0F)
    );

    PartDefinition dTail0 = dBody.addOrReplaceChild("tail_0",
      CubeListBuilder.create()
        .texOffs(0, 18)
        .addBox(-3.0F, -5.0F, 0.0F, 6, 5, 10, new CubeDeformation(0.02F)),
      PartPose.offset(0.0F, -1.0F, 6.0F)
    );

    PartDefinition dTail1 = dTail0.addOrReplaceChild("tail_1",
      CubeListBuilder.create()
        .texOffs(0, 18).mirror()
        .addBox(-3.0F, -5.0F, 0.0F, 6, 5, 10, new CubeDeformation(0.01F)),
      PartPose.offset(0.0F, 0.0F, 10.0F)
    );

    PartDefinition dTail2 = dTail1.addOrReplaceChild("tail_2",
      CubeListBuilder.create()
        .texOffs(22, 23)
        .addBox(-3.0F, -4.0F, 0.0F, 6, 4, 10),
      PartPose.offset(0.0F, 0.0F, 10.0F)
    );

    PartDefinition dTail3 = dTail2.addOrReplaceChild("tail_3",
      CubeListBuilder.create()
        .texOffs(34, 12)
        .addBox(-2.5F, -4.0F, 0.0F, 5, 4, 6),
      PartPose.offset(0.0F, 0.0F, 10.0F)
    );

    dTail3.addOrReplaceChild("tail_4",
      CubeListBuilder.create()
        .texOffs(0, 33)
        .addBox(-3.0F, -5.0F, 0.0F, 6, 6, 6)
        .texOffs(0, 0)
        .addBox(0.0F, -5.0F, 6.0F, 0, 5, 3, new CubeDeformation(0.01F)),
      PartPose.offset(0.0F, 0.0F, 6.0F)
    );

    return LayerDefinition.create(modelData, 64, 64);
  }

  @Override
  public void setAngles(ScorpionEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
    AnimationUtils.rotateHead(headYaw, headPitch, this.head);

    this.shouldRender = !entity.isSleeping();

    entity.buriedProgress.update(animationProgress);
    entity.swingProgress.update(animationProgress);

    this.root.y = 24.0F + entity.buriedProgress.getValue() * 32.0F;

    // Walking animation
    this.tail[0].xRot = MathUtils.radians(55.0F);
    this.tail[1].xRot = MathUtils.radians(30.0F);
    this.tail[2].xRot = MathUtils.radians(30.0F);
    this.tail[3].xRot = MathUtils.radians(45.0F);
    this.tail[4].xRot = MathUtils.radians(35.0F);

    for (int i = 0; i < 5; i++) {
      float deltaPitch = Mth.sin(limbAngle * 0.5F) * limbDistance;
      this.tail[i].xRot += deltaPitch * MathUtils.radians(5.0F);
      float deltaRoll = Mth.sin(limbAngle * 0.25F) * limbDistance;
      this.tail[i].zRot = deltaRoll * MathUtils.radians(5.0F);
      this.tail[i].yRot = deltaRoll * MathUtils.radians(5.0F);
    }

    float deltaPivotY = Mth.sin(limbAngle * 0.5F) * limbDistance * 3.0F;
    float deltaPivotZ = -Mth.cos(limbAngle * 0.5F) * limbDistance * 2.0F;
    this.leftHindLeg.y = -9.0F - Math.max(0.0F, deltaPivotY);
    this.rightHindLeg.y = -9.0F - Math.max(0.0F, -deltaPivotY);
    this.leftFrontLeg.y = this.rightHindLeg.y;
    this.rightFrontLeg.y = this.leftHindLeg.y;
    this.leftHindLeg.z = 5.5F - deltaPivotZ;
    this.rightHindLeg.z = 5.5F + deltaPivotZ;
    this.leftFrontLeg.z = -5.5F + deltaPivotZ;
    this.rightFrontLeg.z = -5.5F - deltaPivotZ;

    float swingProgress = entity.swingProgress.getValue();
    float shake = Mth.sin(animationProgress * 10.0F);

    this.body.xRot = MathUtils.lerp(0.0F, MathUtils.radians(-30.0F), swingProgress);
    this.head.xRot -= MathUtils.lerp(0.0F, MathUtils.radians(-30.0F + shake * 5.0F), swingProgress);

    for (int i = 0; i < 5; i++) {
      ModelPart part = this.tail[i];
      float target = i == 0 ? MathUtils.radians(30.0F) : MathUtils.radians(5.0F);
      part.xRot = MathUtils.lerp(
        part.xRot,
        target,
        swingProgress
      );
    }
  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    if (shouldRender) {
      this.root.render(matrices, vertices, light, overlay, color);
    }
  }
}

package com.github.mim1q.minecells.client.render.model;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.DisgustingWormEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

import static net.minecraft.util.Mth.DEG_TO_RAD;

public class DisgustingWormEntityModel extends EntityModel<DisgustingWormEntity> {

  private final ModelPart head;
  private final ModelPart frontSegment;
  private final ModelPart middleSegment;
  private final ModelPart backSegment;

  float limbAngle = 0.0F;
  float limbDistance = 0.0F;

  public DisgustingWormEntityModel(ModelPart root) {
    root.y = 24.0F;
    this.head = root.getChild("head");
    this.frontSegment = root.getChild("front_segment");
    this.middleSegment = root.getChild("middle_segment");
    this.backSegment = root.getChild("back_segment");
  }

  public static LayerDefinition getTexturedModelData() {
    MeshDefinition modelData = new MeshDefinition();
    PartDefinition modelPartData = modelData.getRoot();

    modelPartData.addOrReplaceChild("head",
      CubeListBuilder.create()
        .texOffs(0, 35)
        .addBox(-5.0F, -3.0F, -4.0F, 10, 3, 4)
        .texOffs(32, 0)
        .addBox(-5.0F, -10.0F, -4.0F, 10, 3, 4)
        .texOffs(43, 31)
        .addBox(-5.0F, -7.0F, -4.0F, 3, 4, 4)
        .texOffs(16, 42)
        .addBox(2.0F, -7.0F, -4.0F, 3, 4, 4)
        .texOffs(45, 50)
        .addBox(-2.0F, -7.0F, -3.0F, 4, 4, 0)
        .texOffs(0, 29)
        .addBox(-2.0F, -7.0F, -1.0F, 4, 4, 1),
      PartPose.offset(0.0F, 0.0F, 0.0F));

    PartDefinition dFrontSegment = modelPartData.addOrReplaceChild("front_segment",
      CubeListBuilder.create()
        .texOffs(0, 0)
        .addBox(-5.0F, -9.0F, 0.0F, 10, 9, 6),
      PartPose.offset(0.0F, 24.0F, 0.0F));

    dFrontSegment.addOrReplaceChild("egg_1",
      CubeListBuilder.create()
        .texOffs(22, 23)
        .addBox(-3.0F, -3.0F, -3.0F, 6, 6, 6),
      PartPose.offsetAndRotation(
        3.0F, -10.0F, 3.0F,
        -5.0F * DEG_TO_RAD, 10.0F * DEG_TO_RAD, 10.0F * DEG_TO_RAD));

    dFrontSegment.addOrReplaceChild("egg_2",
      CubeListBuilder.create()
        .texOffs(28, 35)
        .addBox(-2.5F, -2.5F, -2.5F, 5, 5, 5),
      PartPose.offsetAndRotation(
        -3.5F, -9.0F, 4.5F,
        0.0F, 45.0F * DEG_TO_RAD, 10.0F * DEG_TO_RAD));

    dFrontSegment.addOrReplaceChild("egg_3",
      CubeListBuilder.create()
        .texOffs(44, 7)
        .addBox(-1.5F, -1.5F, -1.5F, 3, 3, 3),
      PartPose.offsetAndRotation(
        4.5F, -2.5F, 5.5F,
        10.0F * DEG_TO_RAD, -10.0F * DEG_TO_RAD, 0.0F));

    PartDefinition dMiddleSegment = modelPartData.addOrReplaceChild("middle_segment",
      CubeListBuilder.create()
        .texOffs(0, 15)
        .addBox(-4.0F, -8.0F, -0.0F, 8, 8, 6),
      PartPose.offset(0.0F, 24.0F, 0.0F));

    dMiddleSegment.addOrReplaceChild("egg_4",
      CubeListBuilder.create()
        .texOffs(28, 35)
        .addBox(-2.5F, -2.5F, -2.75F, 5, 5, 5),
      PartPose.offsetAndRotation(
        2.5F, -8.5F, 3.5F,
        0.0F, -35.0F * DEG_TO_RAD, 0.0F));

    dMiddleSegment.addOrReplaceChild("egg_5",
      CubeListBuilder.create()
        .texOffs(0, 42)
        .addBox(-2.0F, -2.0F, -2.0F, 4, 4, 4),
      PartPose.offsetAndRotation(
        -2.5F, -8.5F, 3.0F,
        -20.0F * DEG_TO_RAD, 0.0F, -15.0F * DEG_TO_RAD));

    dMiddleSegment.addOrReplaceChild("egg_6",
      CubeListBuilder.create()
        .texOffs(44, 7)
        .addBox(-1.5F, -1.5F, -1.5F, 3, 3, 3),
      PartPose.offsetAndRotation(
        -3.5F, -2.5F, 6.0F,
        -10.0F * DEG_TO_RAD, 15.0F * DEG_TO_RAD, 0.0F));

    PartDefinition dBackSegment = modelPartData.addOrReplaceChild("back_segment",
      CubeListBuilder.create()
        .texOffs(26, 9)
        .addBox(-3.0F, -5.0F, 0.0F, 6, 5, 6),
      PartPose.offset(0.0F, 24.0F, 0.0F));

    dBackSegment.addOrReplaceChild("egg_7",
      CubeListBuilder.create()
        .texOffs(30, 45)
        .addBox(-1.5F, -1.5F, -1.5F, 3, 3, 3),
      PartPose.offsetAndRotation(
        2.0F, -5.5F, 1.5F,
        -10.0F * DEG_TO_RAD, -15.0F * DEG_TO_RAD, 10.0F * DEG_TO_RAD));

    dBackSegment.addOrReplaceChild("egg_8",
      CubeListBuilder.create()
        .texOffs(0, 42)
        .addBox(-2.0F, -2.0F, -2.0F, 4, 4, 4),
      PartPose.offsetAndRotation(
        -2.0F, -6.0F, 2.0F,
        -10.0F * DEG_TO_RAD, -20.0F * DEG_TO_RAD, 0.0F));

    dBackSegment.addOrReplaceChild("egg_9",
      CubeListBuilder.create()
        .texOffs(44, 7)
        .addBox(-1.5F, -1.5F, -1.5F, 3, 3, 3),
      PartPose.offsetAndRotation(
        2.5F, -2.5F, 5.5F,
        -20.0F * DEG_TO_RAD, -35.0F * DEG_TO_RAD, 0.0F));

    return LayerDefinition.create(modelData, 64, 64);
  }

  @Override
  public void setAngles(DisgustingWormEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
    this.limbAngle = limbAngle;
    this.limbDistance = limbDistance;
  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    matrices.pushPose();
    float scale1 = Mth.sin(this.limbAngle) * this.limbDistance * 0.5F;
    matrices.translate(0.0F, 0.0F, -0.4F);
    matrices.scale(1.0F, 1.0F, 1.0F + scale1);
    this.frontSegment.render(matrices, vertices, light, overlay, color);
    matrices.popPose();

    matrices.pushPose();
    float scale2 = Mth.sin(this.limbAngle + Mth.PI * 0.33F) * this.limbDistance * 0.5F;
    matrices.translate(0.0F, 0.0F, -0.025F + scale1 * 0.375F);
    matrices.scale(1.0F, 1.0F, 1.0F + scale2);
    this.middleSegment.render(matrices, vertices, light, overlay, color);
    matrices.popPose();

    matrices.pushPose();
    float scale3 = Mth.sin(this.limbAngle + Mth.PI * 0.66F) * this.limbDistance * 0.5F;
    matrices.translate(0.0F, 0.0F, 0.35F + (scale1 + scale2) * 0.375F);
    matrices.scale(1.0F, 1.0F, 1.0F + scale3);
    this.backSegment.render(matrices, vertices, light, overlay, color);
    matrices.popPose();

    matrices.pushPose();
    matrices.translate(0.0F, 1.5F, -0.4F);
    matrices.scale(1.0F, 1.0F + scale2 * 0.25F, 1.0F);
    this.head.render(matrices, vertices, light, overlay, color);
    matrices.popPose();
  }
}

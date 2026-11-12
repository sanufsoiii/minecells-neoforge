package com.github.mim1q.minecells.client.render.model;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.ProtectorEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;

import static net.minecraft.util.Mth.DEG_TO_RAD;

public class ProtectorEntityModel extends EntityModel<ProtectorEntity> {

  private final ModelPart root;

  public ProtectorEntityModel(ModelPart root) {
    super(RenderType::entityCutout);
    this.root = root.getChild("root");
  }

  public static LayerDefinition getTexturedModelData() {
    MeshDefinition modelData = new MeshDefinition();
    PartDefinition modelPartData = modelData.getRoot();

    PartDefinition dRoot = modelPartData.addOrReplaceChild("root",
      CubeListBuilder.create()
        .texOffs(28, 31)
        .addBox(-1.5F, -10.0F, -1.5F, 3, 10, 3),
      PartPose.offset(0.0F, 24.0F, 0.0F));

    PartDefinition dBody = dRoot.addOrReplaceChild("torso",
      CubeListBuilder.create()
        .texOffs(1, 0)
        .addBox(-3.5F, -12.0F, -3.5F, 7, 12, 7)
        .texOffs(28, 55)
        .addBox(-4.0F, -3.0F, -4.0F, 8, 1, 8)
        .texOffs(0, 49)
        .addBox(2.0F, -13.0F, -4.0F, 3, 2, 8)
        .texOffs(0, 39)
        .addBox(-5.0F, -13.0F, -4.0F, 3, 2, 8),
      PartPose.offset(0.0F, -10.0F, 0.0F));

    PartDefinition dHead = dBody.addOrReplaceChild("head",
      CubeListBuilder.create()
        .texOffs(1, 20)
        .addBox(-3.0F, -7.0F, -3.0F, 6, 7, 6)
        .texOffs(38, 27)
        .addBox(-3.0F, -10.0F, -3.0F, 6, 3, 0)
        .addBox(-3.0F, -10.0F, 3.0F, 6, 3, 0)
        .texOffs(-6, 19)
        .addBox(-0.5F, -9.9F, -3.0F, 1, 0, 6),
      PartPose.offset(0.0F, -12.0F, 0.0F));

    dHead.addOrReplaceChild("left_slope",
      CubeListBuilder.create()
        .texOffs(0, 28)
        .addBox(0.0F, -4.0F, -3.0F, 0, 4, 6),
      PartPose.offsetAndRotation(3.0F, -7.0F, 0.0F, 0.0F, 0.0F, -45.0F * DEG_TO_RAD));

    dHead.addOrReplaceChild("right_slope",
      CubeListBuilder.create()
        .texOffs(0, 28)
        .addBox(0.0F, -4.0F, -3.0F, 0, 4, 6),
      PartPose.offsetAndRotation(-3.0F, -7.0F, 0.0F, 0.0F, 0.0F, 45.0F * DEG_TO_RAD));

    PartDefinition dLeftArm = dBody.addOrReplaceChild("left_arm",
      CubeListBuilder.create()
        .texOffs(32, 7)
        .addBox(0.0F, -1.5F, -1.5F, 8, 3, 3),
      PartPose.offset(3.0F, -10.5F, 0.0F));

    dLeftArm.addOrReplaceChild("shield",
      CubeListBuilder.create()
        .texOffs(30, 17)
        .addBox(-4.0F, -4.0F, -2.0F, 8, 8, 2),
      PartPose.offsetAndRotation(6.0F, 0.0F, -1.0F, 0.0F, -25.0F * DEG_TO_RAD, 0.0F));

    dBody.addOrReplaceChild("right_arm",
      CubeListBuilder.create()
        .texOffs(25, 0)
        .addBox(-8.0F, -1.5F, -1.5F, 8, 3, 3),
      PartPose.offset(-3.0F, -10.5F, 0.0F));

    return LayerDefinition.create(modelData, 64, 64);
  }

  @Override
  public void setupAnim(ProtectorEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
    float angle = animationProgress * 10.0F;
    float x = (float) Math.sin(angle * DEG_TO_RAD);
    float y = (float) Math.cos(angle * DEG_TO_RAD);
    this.root.xRot = limbDistance * x * 0.3F;
    this.root.zRot = limbDistance * y * 0.3F;
  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    this.root.render(matrices, vertices, light, overlay, color);
  }


}

package com.github.mim1q.minecells.client.render.model;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.MutatedBatEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

import static net.minecraft.util.Mth.DEG_TO_RAD;

public class MutatedBatEntityModel extends EntityModel<MutatedBatEntity> {

  private final ModelPart root;
  private final ModelPart rightWing;
  private final ModelPart leftWing;
  private final ModelPart tailFront;
  private final ModelPart tailBack;

  public MutatedBatEntityModel(ModelPart root) {
    super(RenderType::entityCutout);
    this.root = root.getChild("root");
    this.rightWing = this.root.getChild("right_wing");
    this.leftWing = this.root.getChild("left_wing");
    this.tailFront = this.root.getChild("tail_front");
    this.tailBack = this.tailFront.getChild("tail_back");
  }

  public static LayerDefinition getTexturedModelData() {
    MeshDefinition modelData = new MeshDefinition();
    PartDefinition modelPartData = modelData.getRoot();

    PartDefinition dRoot = modelPartData.addOrReplaceChild("root",
      CubeListBuilder.create()
        .texOffs(22, 16)
        .addBox(-2.5F, -5.0F, -5.0F, 5, 5, 5),
      PartPose.offset(0.0F, 24.0F, 0.0F)
    );

    dRoot.addOrReplaceChild("head",
      CubeListBuilder.create()
        .texOffs(12, 27)
        .addBox(-1.5F, -1.0F, -2.0F, 3, 4, 2)
        .texOffs(22, 26)
        .addBox(-4.5F, -1.0F, -1.0F, 9, 8, 0),
      PartPose.offset(0.0F, -3.0F, -5.0F)
    );

    dRoot.addOrReplaceChild("left_wing",
      CubeListBuilder.create()
        .texOffs(0, 8)
        .addBox(0.0F, 0.0F, -4.0F, 12, 0, 8),
      PartPose.offset(1.5F, -5.0F, -2.5F)
    );

    dRoot.addOrReplaceChild("right_wing",
      CubeListBuilder.create()
        .texOffs(0, 0)
        .addBox(-12.0F, 0.0F, -4.0F, 12, 0, 8),
      PartPose.offset(-1.5F, -5.0F, -2.5F)
    );

    PartDefinition dTailFront = dRoot.addOrReplaceChild("tail_front",
      CubeListBuilder.create()
        .texOffs(0, 16)
        .addBox(-2.0F, -2.0F, 0.0F, 4, 4, 7),
      PartPose.offset(0.0F, -2.5F, 0.0F)
    );

    dTailFront.addOrReplaceChild("tail_back",
      CubeListBuilder.create()
        .texOffs(0, 27)
        .addBox(-2.0F, -2.0F, 0.0F, 3, 3, 3),
      PartPose.offset(0.0F, 0.5F, 7.0F)
    );

    return LayerDefinition.create(modelData, 64, 64);
  }

  @Override
  public void setupAnim(MutatedBatEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
    this.root.xRot = headPitch * DEG_TO_RAD;
    this.root.yRot = headYaw * DEG_TO_RAD;

    this.root.y = 18.0F;
    this.root.y += Mth.sin(animationProgress * 0.5F - 1.5F) * 2.0F;

    this.leftWing.zRot = -Mth.PI * 0.25F - (float) Math.sin(animationProgress * 0.5F) * 0.5F;
    this.rightWing.zRot = -this.leftWing.zRot;

    this.tailFront.xRot = (-15.0F + (float) Math.sin(animationProgress * 0.5F - 1.0F) * 10.0F) * DEG_TO_RAD;
    this.tailBack.xRot = this.tailFront.xRot;

  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    this.root.render(matrices, vertices, light, overlay, color);
  }
}

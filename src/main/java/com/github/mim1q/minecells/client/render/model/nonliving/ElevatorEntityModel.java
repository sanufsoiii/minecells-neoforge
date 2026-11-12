package com.github.mim1q.minecells.client.render.model.nonliving;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.nonliving.ElevatorEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class ElevatorEntityModel extends EntityModel<ElevatorEntity> {

  private final ModelPart root;

  public ElevatorEntityModel(ModelPart root) {
    this.root = root.getChild("root");
  }

  public static LayerDefinition getTexturedModelData() {
    MeshDefinition modelData = new MeshDefinition();
    PartDefinition modelPartData = modelData.getRoot();

    modelPartData.addOrReplaceChild("root",
      CubeListBuilder.create()
        .texOffs(0, 0)
        .addBox(-16.0F, 0.0F, -16.0F, 32, 3, 32)
        .addBox(-16.0F, 5.0F, -16.0F, 32, 3, 32)
        .addBox(-18.0F, -1.0F, -2.0F, 4, 10, 4)
        .addBox(14.0F, -1.0F, -2.0F, 4, 10, 4)
        .texOffs(0, 5)
        .addBox(-15.0F, 3.0F, -15.0F, 30, 2, 30),
      PartPose.ZERO);

    return LayerDefinition.create(modelData, 128, 64);
  }

  @Override
  public void setAngles(ElevatorEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {

  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    this.root.render(matrices, vertices, light, overlay, color);
  }
}

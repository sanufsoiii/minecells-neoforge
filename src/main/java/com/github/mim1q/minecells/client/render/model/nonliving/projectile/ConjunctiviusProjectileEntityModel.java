package com.github.mim1q.minecells.client.render.model.nonliving.projectile;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.nonliving.projectile.ConjunctiviusProjectileEntity;
import com.github.mim1q.minecells.util.MathUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ConjunctiviusProjectileEntityModel extends EntityModel<ConjunctiviusProjectileEntity> {

  private final ModelPart root;
  private final ModelPart main;

  public ConjunctiviusProjectileEntityModel(ModelPart root) {
    this.root = root;
    this.main = root.getChild("main");
  }

  public static LayerDefinition getTexturedModelData() {
    MeshDefinition modelData = new MeshDefinition();
    PartDefinition modelPartData = modelData.getRoot();

    modelPartData.addOrReplaceChild("main",
      CubeListBuilder.create()
        .texOffs(0, 0)
        .addBox(-2.0F, -2.0F, -2.0F, 4, 4, 12),
      PartPose.ZERO
    );

    return LayerDefinition.create(modelData, 32, 32);
  }

  @Override
  public void setAngles(ConjunctiviusProjectileEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
    this.root.xRot = MathUtils.radians(-180.0F + entity.getXRot());
    this.root.yRot = MathUtils.radians(-entity.getYRot());
    this.main.zRot = ((int)(-entity.tickCount * 0.5F) % 4) * Mth.HALF_PI;
  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    matrices.pushPose();
    matrices.translate(0.0F, 0.25F, 0.0F);
    this.root.render(matrices, vertices, light, overlay, color);
    matrices.popPose();
  }
}

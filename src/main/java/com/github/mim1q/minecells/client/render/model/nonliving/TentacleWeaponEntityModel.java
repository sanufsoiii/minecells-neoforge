package com.github.mim1q.minecells.client.render.model.nonliving;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.nonliving.TentacleWeaponEntity;
import com.github.mim1q.minecells.util.MathUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class TentacleWeaponEntityModel extends EntityModel<TentacleWeaponEntity> {

  private final ModelPart main;

  public TentacleWeaponEntityModel(ModelPart root) {
    this.main = root;
  }

  public static LayerDefinition getTexturedModelData() {
    MeshDefinition modelData = new MeshDefinition();
    PartDefinition modelPartData = modelData.getRoot();

    modelPartData.addOrReplaceChild("main",
      CubeListBuilder.create()
        .texOffs(0, 0)
        .addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 16.0F),
      PartPose.ZERO
    );

    return LayerDefinition.create(modelData, 64, 64);
  }

  @Override
  public void setupAnim(TentacleWeaponEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
    float tickDelta = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    this.main.yRot = MathUtils.radians(entity.getViewYRot(tickDelta));
    this.main.xRot = MathUtils.radians(-entity.getViewXRot(tickDelta));
  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    matrices.pushPose();
    this.main.render(matrices, vertices, light, overlay, color);
    matrices.popPose();
  }
}

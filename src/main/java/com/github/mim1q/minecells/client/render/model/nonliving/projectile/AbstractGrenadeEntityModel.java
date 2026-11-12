package com.github.mim1q.minecells.client.render.model.nonliving.projectile;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.nonliving.projectile.GrenadeEntity;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public abstract class AbstractGrenadeEntityModel<E extends GrenadeEntity> extends EntityModel<E> {

  private final ModelPart body;

  public AbstractGrenadeEntityModel(ModelPart root) {
    this.body = root.getChild("body");
  }

  public static LayerDefinition getTexturedModelData() {
    return getTexturedModelData(8.0F);
  }

  public static LayerDefinition getTexturedModelData(float size) {
    MeshDefinition modelData = new MeshDefinition();
    PartDefinition modelPartData = modelData.getRoot();
    modelPartData.addOrReplaceChild("body",
      CubeListBuilder.create()
        .texOffs(0, 0)
        .addBox(-size / 2.0F, 0.0F, -size / 2.0F,
          size, size, size),
      PartPose.ZERO
    );
    return LayerDefinition.create(modelData, (int) size * 4, (int) size * 2);
  }

  @Override
  public void setAngles(E entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    ImmutableList.of(this.body).forEach((modelRenderer) -> modelRenderer.render(matrices, vertices, light, overlay, color));
  }
}

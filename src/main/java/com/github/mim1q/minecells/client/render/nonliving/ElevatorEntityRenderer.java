package com.github.mim1q.minecells.client.render.nonliving;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.model.nonliving.ElevatorEntityModel;
import com.github.mim1q.minecells.entity.nonliving.ElevatorEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

public class ElevatorEntityRenderer extends EntityRenderer<ElevatorEntity> {

  private static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/elevator.png");
  private static final RenderType LAYER = RenderType.entityCutoutNoCull(TEXTURE);
  private final ElevatorEntityModel model;

  public ElevatorEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx);
    this.model = new ElevatorEntityModel(ElevatorEntityModel.getTexturedModelData().bakeRoot());
  }

  @Override
  public ResourceLocation getTextureLocation(ElevatorEntity entity) {
    return TEXTURE;
  }

  @Override
  public void render(ElevatorEntity entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
    matrices.pushPose();
    if (entity.isRotated()) {
      matrices.mulPose(new Quaternionf().rotationYXZ(Mth.HALF_PI, 0.0F, 0.0F));
    }
    VertexConsumer vertexConsumer = vertexConsumers.getBuffer(LAYER);
    this.model.renderToBuffer(matrices, vertexConsumer, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
    matrices.popPose();
  }
}

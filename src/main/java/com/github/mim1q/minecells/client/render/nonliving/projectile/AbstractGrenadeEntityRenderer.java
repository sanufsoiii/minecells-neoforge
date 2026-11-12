package com.github.mim1q.minecells.client.render.nonliving.projectile;

import com.github.mim1q.minecells.entity.nonliving.projectile.GrenadeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractGrenadeEntityRenderer<E extends GrenadeEntity> extends EntityRenderer<E> {

  private final ResourceLocation texture;
  @Nullable
  private final ResourceLocation glowTexture;
  private final EntityModel<?> model;

  public AbstractGrenadeEntityRenderer(EntityRendererProvider.Context ctx, ResourceLocation textureId, @Nullable ResourceLocation glowTextureId, EntityModel<?> model) {
    super(ctx);
    this.texture = textureId;
    this.glowTexture = glowTextureId;
    this.model = model;
  }

  @Override
  public void render(E entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
    matrices.pushPose();
    int overlay = OverlayTexture.NO_OVERLAY;
    if (entity.getFuse() < 10 && entity.getFuse() / 2 % 2 == 0) {
      overlay = OverlayTexture.pack(OverlayTexture.u(1.0F), 10);
    }
    VertexConsumer vertexConsumer = vertexConsumers.getBuffer(this.model.renderType(this.texture));
    this.model.renderToBuffer(matrices, vertexConsumer, light, overlay, 0xFFFFFFFF);
    if (glowTexture != null) {
      VertexConsumer vertexConsumerGlowing = vertexConsumers.getBuffer(RenderType.eyes(this.glowTexture));
      this.model.renderToBuffer(matrices, vertexConsumerGlowing, light, overlay, 0xFFFFFFFF);
    }
    matrices.popPose();
  }

  @Override
  public ResourceLocation getTextureLocation(GrenadeEntity entity) {
    return this.texture;
  }
}

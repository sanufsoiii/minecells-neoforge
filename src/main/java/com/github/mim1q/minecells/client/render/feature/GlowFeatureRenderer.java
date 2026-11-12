package com.github.mim1q.minecells.client.render.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class GlowFeatureRenderer<E extends Entity, M extends EntityModel<E>> extends RenderLayer<E, M> {

  protected final RenderType glowLayer;

  public GlowFeatureRenderer(RenderLayerParent<E, M> context, ResourceLocation glowTexture) {
    super(context);
    this.glowLayer = RenderType.eyes(glowTexture);
  }

  @Override
  public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, E entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
    VertexConsumer vertexConsumer = vertexConsumers.getBuffer(glowLayer);
    this.getParentModel().renderToBuffer(matrices, vertexConsumer, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
  }
}

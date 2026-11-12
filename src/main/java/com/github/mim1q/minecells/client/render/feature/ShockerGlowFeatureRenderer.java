package com.github.mim1q.minecells.client.render.feature;

import com.github.mim1q.minecells.client.render.model.ShockerEntityModel;
import com.github.mim1q.minecells.entity.ShockerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class ShockerGlowFeatureRenderer extends GlowFeatureRenderer<ShockerEntity, ShockerEntityModel> {
  protected final RenderType glowLayerAngry;

  public ShockerGlowFeatureRenderer(RenderLayerParent<ShockerEntity, ShockerEntityModel> context, ResourceLocation glowTexture, ResourceLocation glowTextureAngry) {
    super(context, glowTexture);
    this.glowLayerAngry = RenderType.eyes(glowTextureAngry);
  }

  @Override
  public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, ShockerEntity entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
    VertexConsumer vertexConsumer = vertexConsumers.getBuffer(entity.isAuraCharging() || entity.isAuraReleasing() ? this.glowLayerAngry : this.glowLayer);
    this.getParentModel().renderToBuffer(matrices, vertexConsumer, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
  }
}

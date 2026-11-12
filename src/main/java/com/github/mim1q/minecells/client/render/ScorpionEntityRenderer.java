package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.MineCellsClient;
import com.github.mim1q.minecells.client.render.feature.GlowFeatureRenderer;
import com.github.mim1q.minecells.client.render.model.ScorpionEntityModel;
import com.github.mim1q.minecells.entity.ScorpionEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class ScorpionEntityRenderer extends MineCellsEntityRenderer<ScorpionEntity, ScorpionEntityModel> {

  public static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/scorpion/scorpion.png");
  public static final ResourceLocation TEXTURE_GLOW = MineCells.createId("textures/entity/scorpion/scorpion_glow.png");

  public ScorpionEntityRenderer(EntityRendererProvider.Context context) {
    super(context, new ScorpionEntityModel(context.bakeLayer(MineCellsRenderers.SCORPION_LAYER)), 0.75F);
    if (MineCellsClient.CLIENT_CONFIG.rendering().scorpionGlow) {
      this.addLayer(new GlowFeatureRenderer<>(this, TEXTURE_GLOW));
    }
  }

  @Override
  public ResourceLocation getTextureLocation(ScorpionEntity entity) {
    return TEXTURE;
  }

  @Override
  public void render(ScorpionEntity mobEntity, float f, float g, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i) {
    this.shadowRadius = mobEntity.isSleeping() ? 0.0F : 0.75F;
    super.render(mobEntity, f, g, matrixStack, vertexConsumerProvider, i);
  }
}

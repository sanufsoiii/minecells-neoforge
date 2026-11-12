package com.github.mim1q.minecells.client.render.model;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.feature.GlowFeatureRenderer;
import com.github.mim1q.minecells.entity.SweeperEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SweeperEntityRenderer extends MobRenderer<SweeperEntity, SweeperEntityModel> {
  private static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/sweeper/sweeper.png");
  private static final ResourceLocation GLOW_TEXTURE = MineCells.createId("textures/entity/sweeper/sweeper_glow.png");

  public SweeperEntityRenderer(EntityRendererProvider.Context context) {
    super(context, new SweeperEntityModel(context.bakeLayer(MineCellsRenderers.SWEEPER_LAYER)), 0.5F);
    addLayer(new GlowFeatureRenderer<>(this, GLOW_TEXTURE));
  }

  @Override
  public ResourceLocation getTextureLocation(SweeperEntity entity) {
    return TEXTURE;
  }
}

package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.MineCellsClient;
import com.github.mim1q.minecells.client.render.feature.GlowFeatureRenderer;
import com.github.mim1q.minecells.client.render.model.GrenadierEntityModel;
import com.github.mim1q.minecells.entity.GrenadierEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class GrenadierEntityRenderer extends MineCellsEntityRenderer<GrenadierEntity, GrenadierEntityModel> {

  private static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/grenadier/grenadier.png");
  private static final ResourceLocation GLOW_TEXTURE = MineCells.createId("textures/entity/grenadier/grenadier_glow.png");

  public GrenadierEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx, new GrenadierEntityModel(ctx.bakeLayer(MineCellsRenderers.GRENADIER_LAYER)), 0.35F);
    if (MineCellsClient.CLIENT_CONFIG.rendering().grenadierGlow) {
      this.addLayer(new GlowFeatureRenderer<>(this, GLOW_TEXTURE));
    }
  }

  @Override
  public ResourceLocation getTextureLocation(GrenadierEntity entity) {
    return TEXTURE;
  }
}

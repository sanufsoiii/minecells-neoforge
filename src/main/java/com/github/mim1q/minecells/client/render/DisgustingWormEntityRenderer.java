package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.MineCellsClient;
import com.github.mim1q.minecells.client.render.feature.GlowFeatureRenderer;
import com.github.mim1q.minecells.client.render.model.DisgustingWormEntityModel;
import com.github.mim1q.minecells.entity.DisgustingWormEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class DisgustingWormEntityRenderer extends MineCellsEntityRenderer<DisgustingWormEntity, DisgustingWormEntityModel> {

  private static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/disgusting_worm/disgusting_worm.png");
  private static final ResourceLocation GLOW_TEXTURE = MineCells.createId("textures/entity/disgusting_worm/disgusting_worm_glow.png");

  public DisgustingWormEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx, new DisgustingWormEntityModel(ctx.bakeLayer(MineCellsRenderers.DISGUSTING_WORM_LAYER)), 0.75F);
    if (MineCellsClient.CLIENT_CONFIG.rendering().disgustingWormGlow) {
      this.addLayer(new GlowFeatureRenderer<>(this, GLOW_TEXTURE));
    }
  }

  @Override
  public ResourceLocation getTextureLocation(DisgustingWormEntity entity) {
    return TEXTURE;
  }
}

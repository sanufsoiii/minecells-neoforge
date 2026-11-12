package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.MineCellsClient;
import com.github.mim1q.minecells.client.render.feature.GlowFeatureRenderer;
import com.github.mim1q.minecells.client.render.model.RancidRatEntityModel;
import com.github.mim1q.minecells.entity.RancidRatEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class RancidRatEntityRenderer extends MineCellsEntityRenderer<RancidRatEntity, RancidRatEntityModel> {

  private static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/rancid_rat/rancid_rat.png");
  private static final ResourceLocation GLOW_TEXTURE = MineCells.createId("textures/entity/rancid_rat/rancid_rat_glow.png");

  public RancidRatEntityRenderer(EntityRendererProvider.Context context) {
    super(context, new RancidRatEntityModel(context.bakeLayer(MineCellsRenderers.RANCID_RAT_LAYER)), 0.35f);
    if (MineCellsClient.CLIENT_CONFIG.rendering().rancidRatGlow) {
      this.addLayer(new GlowFeatureRenderer<>(this, GLOW_TEXTURE));
    }
  }

  @Override
  public ResourceLocation getTextureLocation(RancidRatEntity entity) {
    return TEXTURE;
  }
}

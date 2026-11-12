package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.feature.GlowFeatureRenderer;
import com.github.mim1q.minecells.client.render.model.ConciergeEntityModel;
import com.github.mim1q.minecells.entity.boss.ConciergeEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;

public class ConciergeEntityRenderer extends LivingEntityRenderer<ConciergeEntity, ConciergeEntityModel> {
  public static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/concierge/concierge.png");
  public static final ResourceLocation TEXTURE_GLOW = MineCells.createId("textures/entity/concierge/concierge_glow.png");

  public ConciergeEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx, new ConciergeEntityModel(ctx.bakeLayer(MineCellsRenderers.CONCIERGE_LAYER)), 0.75F);
    this.addLayer(new GlowFeatureRenderer<>(this, TEXTURE_GLOW));
  }

  @Override
  protected float getFlipDegrees(ConciergeEntity entity) {
    return 0F;
  }

  @Override
  public ResourceLocation getTextureLocation(ConciergeEntity entity) {
    return TEXTURE;
  }

  @Override
  protected boolean shouldShowName(ConciergeEntity livingEntity) {
    return false;
  }
}

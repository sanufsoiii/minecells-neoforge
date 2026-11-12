package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.MineCellsClient;
import com.github.mim1q.minecells.client.render.feature.ShockerGlowFeatureRenderer;
import com.github.mim1q.minecells.client.render.model.ShockerEntityModel;
import com.github.mim1q.minecells.entity.ShockerEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class ShockerEntityRenderer extends MineCellsEntityRenderer<ShockerEntity, ShockerEntityModel> {

  private static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/shocker/shocker.png");
  private static final ResourceLocation GLOW_TEXTURE_NORMAL = MineCells.createId("textures/entity/shocker/shocker_glow.png");
  private static final ResourceLocation GLOW_TEXTURE_ANGRY = MineCells.createId("textures/entity/shocker/shocker_glow_angry.png");

  public ShockerEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx, new ShockerEntityModel(ctx.bakeLayer(MineCellsRenderers.SHOCKER_LAYER)), 0.5F);
    if (MineCellsClient.CLIENT_CONFIG.rendering().shockerGlow) {
      this.addLayer(new ShockerGlowFeatureRenderer(this, GLOW_TEXTURE_NORMAL, GLOW_TEXTURE_ANGRY));
    }
  }

  @Override
  public ResourceLocation getTextureLocation(ShockerEntity entity) {
    return TEXTURE;
  }
}

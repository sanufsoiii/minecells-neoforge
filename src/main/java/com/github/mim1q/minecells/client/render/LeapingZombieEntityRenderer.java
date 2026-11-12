package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.MineCellsClient;
import com.github.mim1q.minecells.client.render.feature.GlowFeatureRenderer;
import com.github.mim1q.minecells.client.render.model.LeapingZombieEntityModel;
import com.github.mim1q.minecells.entity.LeapingZombieEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class LeapingZombieEntityRenderer extends MineCellsEntityRenderer<LeapingZombieEntity, LeapingZombieEntityModel> {

  private static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/leaping_zombie/leaping_zombie.png");
  private static final ResourceLocation GLOW_TEXTURE = MineCells.createId("textures/entity/leaping_zombie/leaping_zombie_glow.png");

  public LeapingZombieEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx, new LeapingZombieEntityModel(ctx.bakeLayer(MineCellsRenderers.LEAPING_ZOMBIE_LAYER)), 0.35F);
    if (MineCellsClient.CLIENT_CONFIG.rendering().leapingZombieGlow) {
      this.addLayer(new GlowFeatureRenderer<>(this, GLOW_TEXTURE));
    }
  }

  @Override
  public ResourceLocation getTextureLocation(LeapingZombieEntity entity) {
    return TEXTURE;
  }
}
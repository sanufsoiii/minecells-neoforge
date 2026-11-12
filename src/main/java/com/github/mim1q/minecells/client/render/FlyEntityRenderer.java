package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.feature.GlowFeatureRenderer;
import com.github.mim1q.minecells.client.render.model.FlyEntityModel;
import com.github.mim1q.minecells.entity.FlyEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class FlyEntityRenderer<T extends FlyEntity> extends MineCellsEntityRenderer<T, FlyEntityModel<T>> {
  private final ResourceLocation texture;

  public FlyEntityRenderer(EntityRendererProvider.Context context, String textureName) {
    super(context, new FlyEntityModel<>(context.bakeLayer(MineCellsRenderers.FLY_LAYER)), 0.25F);
    this.texture = MineCells.createId("textures/entity/fly/" + textureName + ".png");
    var glowTexture = MineCells.createId("textures/entity/fly/" + textureName + "_glow.png");
    this.addLayer(new GlowFeatureRenderer<>(this, glowTexture));
  }

  @Override
  public ResourceLocation getTextureLocation(T entity) {
    return texture;
  }
}

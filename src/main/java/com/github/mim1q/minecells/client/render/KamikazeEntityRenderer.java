package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.model.KamikazeEntityModel;
import com.github.mim1q.minecells.entity.KamikazeEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class KamikazeEntityRenderer extends MineCellsEntityRenderer<KamikazeEntity, KamikazeEntityModel> {
  private static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/kamikaze.png");

  public KamikazeEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx, new KamikazeEntityModel(ctx.bakeLayer(MineCellsRenderers.KAMIKAZE_LAYER)), 0.3F);
  }

  @Override
  public ResourceLocation getTextureLocation(KamikazeEntity entity) {
    return TEXTURE;
  }
}

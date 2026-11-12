package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.model.UndeadArcherEntityModel;
import com.github.mim1q.minecells.entity.UndeadArcherEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class UndeadArcherEntityRenderer extends MineCellsEntityRenderer<UndeadArcherEntity, UndeadArcherEntityModel> {

  private static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/undead_archer.png");

  public UndeadArcherEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx, new UndeadArcherEntityModel(ctx.bakeLayer(MineCellsRenderers.UNDEAD_ARCHER_LAYER)), 0.35F);
    this.addLayer(new ItemInHandLayer<>(this, ctx.getItemInHandRenderer()));
  }

  @Override
  public ResourceLocation getTextureLocation(UndeadArcherEntity entity) {
    return TEXTURE;
  }
}

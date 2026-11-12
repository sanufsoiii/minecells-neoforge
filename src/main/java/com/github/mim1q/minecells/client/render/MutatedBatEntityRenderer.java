package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.model.MutatedBatEntityModel;
import com.github.mim1q.minecells.entity.MutatedBatEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class MutatedBatEntityRenderer extends MineCellsEntityRenderer<MutatedBatEntity, MutatedBatEntityModel> {

  public static ResourceLocation TEXTURE = MineCells.createId("textures/entity/mutated_bat.png");

  public MutatedBatEntityRenderer(EntityRendererProvider.Context context) {
    super(context, new MutatedBatEntityModel(context.bakeLayer(MineCellsRenderers.MUTATED_BAT_LAYER)), 0.3F);
  }

  @Override
  public ResourceLocation getTextureLocation(MutatedBatEntity entity) {
    return TEXTURE;
  }
}

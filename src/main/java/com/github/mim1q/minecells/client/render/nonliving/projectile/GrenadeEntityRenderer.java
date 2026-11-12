package com.github.mim1q.minecells.client.render.nonliving.projectile;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.model.nonliving.projectile.GrenadeEntityModel;
import com.github.mim1q.minecells.entity.nonliving.projectile.GrenadeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class GrenadeEntityRenderer extends AbstractGrenadeEntityRenderer<GrenadeEntity> {

  private static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/grenades/grenade.png");
  private static final GrenadeEntityModel MODEL = new GrenadeEntityModel(GrenadeEntityModel.getTexturedModelData().bakeRoot());

  public GrenadeEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx, TEXTURE, TEXTURE, MODEL);
  }
}

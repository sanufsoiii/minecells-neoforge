package com.github.mim1q.minecells.client.render.nonliving.projectile;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.model.nonliving.projectile.BigGrenadeEntityModel;
import com.github.mim1q.minecells.entity.nonliving.projectile.BigGrenadeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class BigGrenadeEntityRenderer extends AbstractGrenadeEntityRenderer<BigGrenadeEntity> {

  private static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/grenades/big_grenade.png");
  private static final BigGrenadeEntityModel MODEL = new BigGrenadeEntityModel(BigGrenadeEntityModel.getTexturedModelData().bakeRoot());

  public BigGrenadeEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx, TEXTURE, TEXTURE, MODEL);
  }
}

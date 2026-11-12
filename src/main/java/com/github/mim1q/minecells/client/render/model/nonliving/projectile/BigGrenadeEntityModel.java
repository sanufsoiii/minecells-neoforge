package com.github.mim1q.minecells.client.render.model.nonliving.projectile;

import com.github.mim1q.minecells.entity.nonliving.projectile.BigGrenadeEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;

public class BigGrenadeEntityModel extends AbstractGrenadeEntityModel<BigGrenadeEntity> {

  public BigGrenadeEntityModel(ModelPart root) {
    super(root);
  }

  public static LayerDefinition getTexturedModelData() {
    return AbstractGrenadeEntityModel.getTexturedModelData(12.0F);
  }
}

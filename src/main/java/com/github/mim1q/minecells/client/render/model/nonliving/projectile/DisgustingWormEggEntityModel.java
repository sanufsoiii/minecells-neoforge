package com.github.mim1q.minecells.client.render.model.nonliving.projectile;

import com.github.mim1q.minecells.entity.nonliving.projectile.DisgustingWormEggEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;

public class DisgustingWormEggEntityModel extends AbstractGrenadeEntityModel<DisgustingWormEggEntity> {

  public DisgustingWormEggEntityModel(ModelPart root) {
    super(root);
  }

  public static LayerDefinition getTexturedModelData() {
    return AbstractGrenadeEntityModel.getTexturedModelData(6.0F);
  }
}


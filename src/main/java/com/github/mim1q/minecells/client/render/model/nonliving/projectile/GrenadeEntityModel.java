package com.github.mim1q.minecells.client.render.model.nonliving.projectile;

import com.github.mim1q.minecells.entity.nonliving.projectile.GrenadeEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;

public class GrenadeEntityModel extends AbstractGrenadeEntityModel<GrenadeEntity> {

  public GrenadeEntityModel(ModelPart root) {
    super(root);
  }

  public static LayerDefinition getTexturedModelData() {
    return AbstractGrenadeEntityModel.getTexturedModelData();
  }
}

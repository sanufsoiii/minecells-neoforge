package com.github.mim1q.minecells.entity.nonliving.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class DisgustingWormEggEntity extends GrenadeEntity {
  public DisgustingWormEggEntity(EntityType<DisgustingWormEggEntity> type, Level world) {
    super(type, world);
    this.damage = 6.0F;
    this.radius = 4.0F;
  }
}

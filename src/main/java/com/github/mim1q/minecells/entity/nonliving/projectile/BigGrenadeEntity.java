package com.github.mim1q.minecells.entity.nonliving.projectile;

import com.github.mim1q.minecells.registry.MineCellsEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class BigGrenadeEntity extends GrenadeEntity {
  public BigGrenadeEntity(EntityType<BigGrenadeEntity> type, Level world) {
    super(type, world);
  }

  @Override
  public int getMaxFuse() {
    return 30;
  }

  @Override
  public void explode() {
    super.explode();
    for (int i = 0; i < 3; i++) {
      Vec3 velocity = new Vec3(this.random.nextDouble() - 0.5D, this.random.nextDouble(), this.random.nextDouble() - 0.5D).scale(0.7D);

      GrenadeEntity grenade = new GrenadeEntity(MineCellsEntities.GRENADE, level());
      grenade.setPos(this.position());
      grenade.shoot(velocity);

      level().addFreshEntity(grenade);
    }
  }
}

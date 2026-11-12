package com.github.mim1q.minecells.entity.nonliving.projectile;

import com.github.mim1q.minecells.entity.boss.ConjunctiviusEntity;
import com.github.mim1q.minecells.registry.MineCellsEntities;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ConjunctiviusProjectileEntity extends MagicOrbEntity {
  private float damage = 8f;

  public ConjunctiviusProjectileEntity(Level world, ConjunctiviusEntity owner) {
    super(MineCellsEntities.CONJUNCTIVIUS_PROJECTILE, world, owner);
  }

  public ConjunctiviusProjectileEntity(EntityType<? extends ConjunctiviusProjectileEntity> entityType, Level world) {
    super(entityType, world);
  }

  @Override
  public void tick() {
    super.tick();
  }

  public static void spawn(Level world, Vec3 pos, Vec3 target, ConjunctiviusEntity owner) {
    var velocity = target.subtract(pos).normalize();
    ConjunctiviusProjectileEntity projectile = new ConjunctiviusProjectileEntity(world, owner);
    projectile.absMoveTo(pos.x, pos.y, pos.z);
    projectile.setDeltaMovement(velocity.scale(1.2D));
    projectile.damage = owner.getDamage(1f);

    world.addFreshEntity(projectile);
  }

  @Override
  public float getDamage() {
    return this.damage;
  }

  @Override
  protected void spawnParticles() {
    var inverseVelocity = getDeltaMovement().scale(-0.4 - random.nextDouble() * 0.2);
    level().addParticle(
      MineCellsParticles.SPECKLE.get(0x00FF40),
      this.xo + (random.nextDouble() - 0.5) * 0.25,
      this.yo + getBbHeight() / 2.0 + (random.nextDouble() - 0.5) * 0.25,
      this.zo + (random.nextDouble() - 0.5) * 0.25,
      inverseVelocity.x,
      inverseVelocity.y,
      inverseVelocity.z
    );

    if (random.nextFloat() < 0.2) {
      level().addParticle(
        MineCellsParticles.ELECTRICITY.get(getLookAngle().scale(-1), 3, 0x00FF40, 0.25f),
        xo,
        yo  + getBbHeight() / 2.0,
        zo,
        getDeltaMovement().x,
        getDeltaMovement().y,
        getDeltaMovement().z
      );
    }
  }

  @Override
  protected void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    if (nbt.contains("damage"))
      this.damage = nbt.getFloat("damage");
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    nbt.putFloat("damage", this.damage);
  }
}

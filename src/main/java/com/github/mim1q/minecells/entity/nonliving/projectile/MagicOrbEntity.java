package com.github.mim1q.minecells.entity.nonliving.projectile;

import com.github.mim1q.minecells.entity.nonliving.SimpleProjectileEntity;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class MagicOrbEntity extends SimpleProjectileEntity {

  public MagicOrbEntity(EntityType<? extends SimpleProjectileEntity> entityType, Level world) {
    super(entityType, world);
  }

  public MagicOrbEntity(EntityType<? extends SimpleProjectileEntity> entityType, Level world, LivingEntity owner) {
    super(entityType, world, owner);
  }

  @Override
  public void tick() {
    super.tick();

    if (level().isClientSide()) {
      this.spawnParticles();
    } else {
      if (this.tickCount > 300 || this.getDeltaMovement().lengthSqr() < 0.01D) {
        this.discard();
      }
    }
  }

  protected void spawnParticles() {
    var particle = MineCellsParticles.SPECKLE.get(0xFFAAFF);
    if (this.tickCount == 1) {
      ParticleUtils.addAura(level(), this.position().add(0.0D, 0.25D, 0.0D), particle, 15, 0.0D, 0.5D);
    }
    ParticleUtils.addAura(level(), this.position().add(0.0D, 0.25D, 0.0D), particle, 3, 0.5D, 0.0D);
    ParticleUtils.addAura(level(), this.position().add(0.0D, 0.25D, 0.0D), particle, 3, 0.0D, 0.0D);
  }

  public float getDamage() {
    return 4.0F;
  }
//
//  @Override public void onSpawnPacket(EntitySpawnS2CPacket packet) {
//    super.onSpawnPacket(packet);
//
//    var vx = packet.getVelocityX();
//    var vy = packet.getVelocityY();
//    var vz = packet.getVelocityZ();
//
//    this.setVelocity(vx, vy, vz);
//  }
}

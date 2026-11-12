package com.github.mim1q.minecells.entity.nonliving.projectile;

import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class ScorpionSpitEntity extends MagicOrbEntity {

  private static final ParticleOptions PARTICLE = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SLIME_BLOCK.defaultBlockState());

  public ScorpionSpitEntity(EntityType<ScorpionSpitEntity> entityType, Level world) {
    super(entityType, world);
    this.noPhysics = false;
  }

  @Override
  public void tick() {
    super.tick();
    if (!level().isClientSide() && this.horizontalCollision || this.verticalCollision) {
      this.kill();
    }
  }

  @Override
  protected void spawnParticles() {
    ParticleUtils.addParticle(level(), PARTICLE, this.position().add(0.0F, 0.25F, 0.0F), Vec3.ZERO);
  }
}

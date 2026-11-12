package com.github.mim1q.minecells.entity.nonliving.obelisk;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.entity.boss.ConjunctiviusEntity;
import com.github.mim1q.minecells.registry.MineCellsItems;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ConjunctiviusObeliskEntity extends BossObeliskEntity {
  private static final ResourceLocation SPAWNER_RUNE = MineCells.createId("boss/conjunctivius");

  public ConjunctiviusObeliskEntity(EntityType<?> type, Level world) {
    super(type, world);
  }

  @Override
  public Item getActivationItem() {
    return MineCellsItems.CONJUNCTIVIUS_RESPAWN_RUNE;
  }

  @Override
  public ResourceLocation getSpawnerRuneDataId() {
    return SPAWNER_RUNE;
  }


  @Override
  public AABB getBox() {
    return new AABB(this.getX() - 13, this.getY() - 1, this.getZ() - 25, this.getX() + 13, this.getY() + 25, this.getZ() + 5);
  }

  @Override
  protected void postProcessEntity(Entity entity) {
    entity.moveTo(this.getX(), this.getY() + 10, this.getZ(), 180F, 0F);
    ((ConjunctiviusEntity) entity).finalizeSpawn((ServerLevelAccessor) this.level(), level().getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.SPAWNER, null);
  }

  @Override
  protected void spawnActivationParticles(int activatedTicks) {
    ParticleOptions particle = MineCellsParticles.SPECKLE.get(0xFF0000);
    for (int i = 0; i < activatedTicks; i++) {
      float yOff = this.random.nextFloat() * 10.0F;
      float xOff = this.random.nextFloat() - 0.5F;
      float zOff = this.random.nextFloat() - 0.5F;
      ParticleUtils.addParticle(level(), particle, this.position().add(xOff, yOff, zOff), new Vec3(0.0D, 0.2D, 0.0D));
    }
    if (activatedTicks >= 38) {
      ParticleUtils.addParticle(level(), ParticleTypes.EXPLOSION_EMITTER, this.position().add(0.0D, 12.5D, 0.0D), Vec3.ZERO);
    }
  }
}

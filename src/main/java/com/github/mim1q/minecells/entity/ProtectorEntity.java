package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.registry.MineCellsStatusEffects;
import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ProtectorEntity extends MineCellsEntity {
  private static final float RANGE = 16.0F;
  private static final float ACTIVE_TIME = 100.0F;
  private static final float INACTIVE_TIME = 60.0F;

  protected int stateTicks = 0;
  public List<Entity> trackedEntities = new ArrayList<>();

  private static final EntityDataAccessor<Boolean> ACTIVE = SynchedEntityData.defineId(ProtectorEntity.class, EntityDataSerializers.BOOLEAN);

  public ProtectorEntity(EntityType<? extends Monster> entityType, Level world) {
    super(entityType, world);
    this.noCulling = true;
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(ACTIVE, false);
  }

  @Override
  protected void registerGoals() {
  }

  @Override
  public void tick() {
    if (this.isActive()) {
      List<Entity> entities = level().getEntities(
        this,
        AABB.ofSize(this.position(), RANGE, RANGE, RANGE),
        entity -> ProtectorEntity.canProtect(entity) && entity.distanceTo(this) < RANGE
      );
      this.trackedEntities = entities;

      if (!level().isClientSide()) {
        if (this.stateTicks == 1 || this.stateTicks % 20 == 0) {
          this.playSound(MineCellsSounds.BUZZ, 0.25F, 1.0F);
        }
        if (this.stateTicks > ACTIVE_TIME) {
          this.setActive(false);
          this.stateTicks = 0;
        }
        for (Entity e : entities) {
          MobEffectInstance effect = new MobEffectInstance(MineCellsStatusEffects.PROTECTED, 5, 0, false, false);
          ((LivingEntity) e).addEffect(effect);
        }
      } else if (!this.trackedEntities.isEmpty()) {
        ParticleUtils.addParticle(level(), MineCellsParticles.PROTECTOR, this.position().add(0.0D, 1.0D, 0.0D), Vec3.ZERO);
      }
    }
    if (!level().isClientSide) {
      if (!this.isActive() && this.stateTicks > INACTIVE_TIME) {
        this.setActive(true);
        this.stateTicks = 0;
      }
      this.stateTicks++;
    }

    super.tick();
    this.setPos(this.xo, this.getY(), this.zo);
  }

  @Nullable
  @Override
  public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData) {
    float rotation = this.random.nextFloat() * 360.0F;
    this.yBodyRot = rotation;
    this.yHeadRot = rotation;
    this.lerpTo(this.getX(), this.getY(), this.getZ(), rotation, 0.0F, 1);
    return super.finalizeSpawn(world, difficulty, spawnReason, entityData);
  }

  protected static boolean canProtect(Entity e) {
    if (e instanceof KamikazeEntity || e instanceof ProtectorEntity || e instanceof MutatedBatEntity) {
      return false;
    }

    return e instanceof Monster;
  }

  @Override
  public boolean isPushable() {
    return false;
  }

  public boolean isActive() {
    return this.entityData.get(ACTIVE);
  }

  public void setActive(boolean active) {
    this.entityData.set(ACTIVE, active);
  }

  @Override
  public void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    nbt.putInt("stateTicks", stateTicks);
    nbt.putBoolean("active", this.isActive());
  }

  @Override
  public void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    this.stateTicks = nbt.getInt("stateTicks");
    this.setActive(nbt.getBoolean("active"));
  }

  public static AttributeSupplier.Builder createProtectorAttributes() {
    return createMonsterAttributes()
      .add(Attributes.MAX_HEALTH, 20.0F)
      .add(Attributes.KNOCKBACK_RESISTANCE, 1.0F)
      .add(Attributes.ARMOR, 8.0F);
  }
}

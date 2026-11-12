package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.entity.ai.goal.AuraGoal;
import com.github.mim1q.minecells.entity.interfaces.IAuraEntity;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ShockerEntity extends MineCellsEntity implements IAuraEntity {

  public static final EntityDataAccessor<Integer> AURA_COOLDOWN = SynchedEntityData.defineId(ShockerEntity.class, EntityDataSerializers.INT);
  public static final EntityDataAccessor<Boolean> AURA_CHARGING = SynchedEntityData.defineId(ShockerEntity.class, EntityDataSerializers.BOOLEAN);
  public static final EntityDataAccessor<Boolean> AURA_RELEASING = SynchedEntityData.defineId(ShockerEntity.class, EntityDataSerializers.BOOLEAN);

  public ShockerEntity(EntityType<? extends Monster> entityType, Level world) {
    super(entityType, world);
    this.noCulling = true;
  }

  @Override
  public void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(AURA_COOLDOWN, 50);
    builder.define(AURA_CHARGING, false);
    builder.define(AURA_RELEASING, false);
  }

  @Override
  public void registerGoals() {
    this.goalSelector.addGoal(0, new AuraGoal<>(this, 6.0d, 15, 60, 1.0F));
  }

  @Override
  public void tick() {
    super.tick();
    this.decrementCooldown(AURA_COOLDOWN);
    this.handleStates();
  }

  private void handleStates() {
    if (level().isClientSide()) {
      Vec3 pos = this.position().add(0.0D, this.getBbHeight() * 0.5D, 0.0D);
      if (this.isAuraCharging()) {
        for (int i = 0; i < 10; i++) {
          ParticleUtils.addParticle(level(), MineCellsParticles.CHARGE, pos, Vec3.ZERO);
        }
      } else if (this.isAuraReleasing()) {
        ParticleUtils.addAura(level(), pos, MineCellsParticles.AURA, 100, 5.5D, 0.01D);
        ParticleUtils.addAura(level(), pos, MineCellsParticles.AURA, 10, 1.0D, 0.3D);

        var direction = Vec3.ZERO.offsetRandom(random, 1.0f);
        level().addParticle(
          MineCellsParticles.ELECTRICITY.get(direction, 4, 0xFFf19f95, 1f),
          pos.x(),
          pos.y(),
          pos.z(),
          0.0D,
          0.0D,
          0.0D
        );
      }
    }
  }

  @Override
  public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData) {
    this.setNoGravity(true);
    this.setPos(this.position().add(0.0d, 1.5d, 0.0d));
    float yaw = this.random.nextFloat() * 360.0F;
    this.setYRot(yaw);
    this.setYHeadRot(yaw);
    this.setYBodyRot(yaw);
    return super.finalizeSpawn(world, difficulty, spawnReason, entityData);
  }

  @Override
  public boolean hurt(DamageSource source, float amount) {
    if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.WITCH_RESISTANT_TO)) {
      return false;
    }
    if (source.is(DamageTypeTags.IS_PROJECTILE)) {
      amount = amount * 0.2F;
    }
    return super.hurt(source, amount);
  }

  @Override
  public boolean isAuraCharging() {
    return this.entityData.get(AURA_CHARGING);
  }

  @Override
  public void setAuraCharging(boolean charging) {
    this.entityData.set(AURA_CHARGING, charging);
  }

  @Override
  public boolean isAuraReleasing() {
    return this.entityData.get(AURA_RELEASING);
  }

  @Override
  public void setAuraReleasing(boolean releasing) {
    this.entityData.set(AURA_RELEASING, releasing);
  }

  @Override
  public int getAuraCooldown() {
    return this.entityData.get(AURA_COOLDOWN);
  }

  @Override
  public void setAuraCooldown(int cooldown) {
    this.entityData.set(AURA_COOLDOWN, cooldown);
  }

  @Override
  public int getAuraMaxCooldown() {
    return 60 + this.random.nextInt(40);
  }

  @Override
  public float getAuraDamage() {
    return 5.0F;
  }

  @Override
  public SoundEvent getAuraChargeSoundEvent() {
    return MineCellsSounds.SHOCKER_CHARGE;
  }

  @Override
  public SoundEvent getAuraReleaseSoundEvent() {
    return MineCellsSounds.SHOCKER_RELEASE;
  }

  @Override
  public SoundEvent getDeathSound() {
    return MineCellsSounds.SHOCKER_DEATH;
  }

  @Override
  public void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    nbt.putInt("auraCooldown", this.getAuraCooldown());
  }

  @Override
  public void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    this.setAuraCooldown(nbt.getInt("auraCooldown"));
  }

  public static AttributeSupplier.Builder createShockerAttributes() {
    return createLivingAttributes()
      .add(Attributes.MAX_HEALTH, 15.0D)
      .add(Attributes.FOLLOW_RANGE, 20.0D)
      .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
      .add(Attributes.ARMOR, 10.0D)
      .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
  }
}

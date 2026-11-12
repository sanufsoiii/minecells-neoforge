package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.entity.ai.goal.TimedActionGoal;
import com.github.mim1q.minecells.entity.ai.goal.TimedDashGoal;
import com.github.mim1q.minecells.entity.ai.goal.WalkTowardsTargetGoal;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ShieldbearerEntity extends MineCellsEntity {

  private int dashCooldown = 100;

  private static final EntityDataAccessor<Boolean> DASH_CHARGING = SynchedEntityData.defineId(ShieldbearerEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> DASH_RELEASING = SynchedEntityData.defineId(ShieldbearerEntity.class, EntityDataSerializers.BOOLEAN);

  public ShieldbearerEntity(EntityType<ShieldbearerEntity> entityType, Level world) {
    super(entityType, world);
  }

  @Override
  protected void registerGoals() {
    final TimedDashGoal<ShieldbearerEntity> dashGoal = new TimedDashGoal<>(this, s -> {
      s.cooldownSetter = (cooldown) -> this.dashCooldown = cooldown;
      s.cooldownGetter = () -> this.dashCooldown;
      s.stateSetter = this::switchDashState;
      s.chargeSound = MineCellsSounds.SHIELDBEARER_CHARGE;
      s.releaseSound = MineCellsSounds.SHIELDBEARER_RELEASE;
      s.speed = 0.65F;
      s.onGround = true;
      s.damage = 6.0F;
      s.defaultCooldown = 120;
      s.actionTick = 20;
      s.alignTick = 12;
      s.chance = 0.25F;
      s.length = 80;
      s.margin = 0.25D;
      s.particle = MineCellsParticles.SPECKLE.get(0xFF0000);
    }, mob -> mob.distanceTo(mob.getTarget()) < 8.0D);
    super.registerGoals();

    this.goalSelector.addGoal(0, dashGoal);
    this.goalSelector.addGoal(1, new WalkTowardsTargetGoal(this, 1.0D, true, 1.0D));
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(DASH_CHARGING, false);
    builder.define(DASH_RELEASING, false);
  }

  @Override
  public void tick() {
    super.tick();
    if (this.entityData.get(DASH_CHARGING) && level().isClientSide()) {
      for (int i = 0; i < 5; i++) {
        ParticleUtils.addParticle( level(), MineCellsParticles.CHARGE, this.position().add(0.0D, this.getBbHeight() * 0.5D, 0.0D), Vec3.ZERO);
      }
    }
    this.dashCooldown = Math.max(0, --this.dashCooldown);
  }

  @Nullable
  @Override
  public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData) {
    SpawnGroupData result = super.finalizeSpawn(world, difficulty, spawnReason, entityData);
    this.setLeftHanded(false);
    this.setItemInHand(InteractionHand.MAIN_HAND, Items.SHIELD.getDefaultInstance());
    return result;
  }

  @Override
  public boolean isInvulnerableTo(DamageSource damageSource) {
    Vec3 pos = damageSource.getSourcePosition();
    if (pos != null) {
      Vec3 diff = pos.subtract(this.position());
      float angle = (float) Mth.atan2(diff.z, diff.x) * Mth.RAD_TO_DEG + 90.0F;
      if (Mth.degreesDifferenceAbs(this.yBodyRot, angle) > 110.0F) {
        this.playSound(SoundEvents.SHIELD_BLOCK, 0.3F, 1.0F);
        return true;
      }
    }
    return super.isInvulnerableTo(damageSource);
  }

  @Override
  public boolean canCollideWith(Entity other) {
    return super.canCollideWith(other) && !this.entityData.get(DASH_RELEASING);
  }

  protected void switchDashState(TimedActionGoal.State state, boolean value) {
    switch (state) {
      case CHARGE -> this.entityData.set(DASH_CHARGING, value);
      case RELEASE -> this.entityData.set(DASH_RELEASING, value);
    }
  }

  public static AttributeSupplier.Builder createShieldbearerAttributes() {
    return createMonsterAttributes()
      .add(Attributes.MAX_HEALTH, 20.0D)
      .add(Attributes.ARMOR, 5.0D)
      .add(Attributes.MOVEMENT_SPEED, 0.23D)
      .add(Attributes.ATTACK_DAMAGE, 5.0D)
      .add(Attributes.FOLLOW_RANGE, 16.0D);
  }

  @Override
  public void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    nbt.putInt("dashCooldown", dashCooldown);
  }

  @Override
  public void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    dashCooldown = nbt.getInt("dashCooldown");
  }
}

package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.entity.ai.goal.LeapGoal;
import com.github.mim1q.minecells.entity.interfaces.ILeapEntity;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.level.Level;

public class RancidRatEntity extends MineCellsEntity implements ILeapEntity {

  public final AnimationProperty torsoRotation = new AnimationProperty(0.0F);

  private static final EntityDataAccessor<Boolean> LEAP_CHARGING = SynchedEntityData.defineId(RancidRatEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> LEAP_RELEASING = SynchedEntityData.defineId(RancidRatEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Integer> LEAP_COOLDOWN = SynchedEntityData.defineId(RancidRatEntity.class, EntityDataSerializers.INT);

  public RancidRatEntity(EntityType<RancidRatEntity> entityType, Level world) {
    super(entityType, world);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(LEAP_CHARGING, false);
    builder.define(LEAP_RELEASING, false);
    builder.define(LEAP_COOLDOWN, this.getLeapMaxCooldown());
  }

  @Override
  protected void registerGoals() {
    super.registerGoals();
    this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2F, false));
    this.goalSelector.addGoal(0, new LeapGoal<>(this, 10, 20, 0.5F));
  }

  @Override
  public void tick() {
    super.tick();
    this.decrementCooldown(LEAP_COOLDOWN);
  }

  public static AttributeSupplier.Builder createRancidRatAttributes() {
    return createMonsterAttributes()
      .add(Attributes.MAX_HEALTH, 10.0D)
      .add(Attributes.MOVEMENT_SPEED, 0.4D)
      .add(Attributes.ATTACK_DAMAGE, 5.0D)
      .add(Attributes.FOLLOW_RANGE, 16.0D);
  }

  @Override
  public boolean isLeapCharging() {
    return this.entityData.get(LEAP_CHARGING);
  }

  @Override
  public void setLeapCharging(boolean charging) {
    this.entityData.set(LEAP_CHARGING, charging);
  }

  @Override
  public boolean isLeapReleasing() {
    return this.entityData.get(LEAP_RELEASING);
  }

  @Override
  public void setLeapReleasing(boolean releasing) {
    this.entityData.set(LEAP_RELEASING, releasing);
  }

  @Override
  public int getLeapCooldown() {
    return this.entityData.get(LEAP_COOLDOWN);
  }

  @Override
  public void setLeapCooldown(int ticks) {
    this.entityData.set(LEAP_COOLDOWN, ticks);
  }

  @Override
  public int getLeapMaxCooldown() {
    return 20 + this.random.nextInt(20);
  }

  @Override
  public float getLeapDamage() {
    return 15.0F;
  }

  @Override
  public double getLeapRange() {
    return 5.0D;
  }

  @Override
  public SoundEvent getLeapChargeSoundEvent() {
    return MineCellsSounds.RANCID_RAT_CHARGE;
  }

  @Override
  public SoundEvent getLeapReleaseSoundEvent() {
    return MineCellsSounds.LEAPING_ZOMBIE_RELEASE;
  }
}

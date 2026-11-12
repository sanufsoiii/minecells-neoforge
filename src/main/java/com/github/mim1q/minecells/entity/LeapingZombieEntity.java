package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.entity.ai.goal.LeapGoal;
import com.github.mim1q.minecells.entity.interfaces.ILeapEntity;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;


public class LeapingZombieEntity extends MineCellsEntity implements ILeapEntity {

  public AnimationProperty additionalRotation = new AnimationProperty(0.0F);

  private static final EntityDataAccessor<Integer> LEAP_COOLDOWN = SynchedEntityData.defineId(LeapingZombieEntity.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Boolean> LEAP_CHARGING = SynchedEntityData.defineId(LeapingZombieEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> LEAP_RELEASING = SynchedEntityData.defineId(LeapingZombieEntity.class, EntityDataSerializers.BOOLEAN);


  public LeapingZombieEntity(EntityType<? extends Monster> type, Level world) {
    super(type, world);
    this.noCulling = true;
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(LEAP_COOLDOWN, 50);
    builder.define(LEAP_CHARGING, false);
    builder.define(LEAP_RELEASING, false);
  }

  @Override
  public void tick() {
    super.tick();
    if (level().isClientSide()) {
      clientTick();
    } else {
      this.decrementCooldown(LEAP_COOLDOWN);
    }
  }

  protected void clientTick() {
    if (this.isLeapCharging()) {
      this.additionalRotation.setupTransitionTo(90.0F, 15);
    } else {
      this.additionalRotation.setupTransitionTo(0.0F, 15);
    }
  }

  @Override
  public void registerGoals() {
    super.registerGoals();

    this.goalSelector.addGoal(0, new LeapGoal<>(this, 15, 20, 0.1F));
    this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.3D, false));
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
    return 20 + this.getRandom().nextInt(60);
  }

  @Override
  public float getLeapDamage() {
    return 6.0F;
  }

  @Override
  public double getLeapRange() {
    return 15.0F;
  }

  @Override
  public SoundEvent getLeapChargeSoundEvent() {
    return MineCellsSounds.LEAPING_ZOMBIE_CHARGE;
  }

  @Override
  public SoundEvent getLeapReleaseSoundEvent() {
    return MineCellsSounds.LEAPING_ZOMBIE_RELEASE;
  }

  @Override
  public void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    nbt.putInt("leapCooldown", this.getLeapCooldown());
  }

  @Override
  public void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    this.setLeapCooldown(nbt.getInt("leapCooldown"));
  }

  public static AttributeSupplier.Builder createLeapingZombieAttributes() {
    return createLivingAttributes()
      .add(Attributes.MOVEMENT_SPEED, 0.2D)
      .add(Attributes.FOLLOW_RANGE, 20.0D)
      .add(Attributes.MAX_HEALTH, 20.0D)
      .add(Attributes.ARMOR, 3.0D)
      .add(Attributes.ATTACK_DAMAGE, 4.0D)
      .add(Attributes.ATTACK_KNOCKBACK, 1.0D);
  }
}

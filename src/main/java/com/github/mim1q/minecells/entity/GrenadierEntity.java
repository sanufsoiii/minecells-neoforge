package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.entity.ai.goal.JumpBackGoal;
import com.github.mim1q.minecells.entity.ai.goal.ShootGoal;
import com.github.mim1q.minecells.entity.ai.goal.WalkTowardsTargetGoal;
import com.github.mim1q.minecells.entity.interfaces.IShootEntity;
import com.github.mim1q.minecells.entity.nonliving.projectile.GrenadeEntity;
import com.github.mim1q.minecells.registry.MineCellsEntities;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class GrenadierEntity extends MineCellsEntity implements IShootEntity {

  public final AnimationProperty additionalRotation = new AnimationProperty(0.0F);

  private static final EntityDataAccessor<Integer> SHOOT_COOLDOWN = SynchedEntityData.defineId(GrenadierEntity.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Boolean> SHOOT_CHARGING = SynchedEntityData.defineId(GrenadierEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> SHOOT_RELEASING = SynchedEntityData.defineId(GrenadierEntity.class, EntityDataSerializers.BOOLEAN);

  private int jumpbackCooldown = 0;

  public GrenadierEntity(EntityType<? extends Monster> entityType, Level world) {
    super(entityType, world);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);

    builder.define(SHOOT_COOLDOWN, 50);
    builder.define(SHOOT_CHARGING, false);
    builder.define(SHOOT_RELEASING, false);
  }

  @Override
  public void registerGoals() {
    this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1.0D));
    this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));

    this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 0, false, false, null));

    this.goalSelector.addGoal(1, new GrenadierShootGoal(this, 10, 20));
    this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
    this.goalSelector.addGoal(2, new WalkTowardsTargetGoal(this, 1.0D, true, 6.0D));

    this.goalSelector.addGoal(1, new JumpBackGoal<>(this, s -> {
      s.minDistance = 5.0;
      s.defaultCooldown = 20;
      s.actionTick = 10;
      s.length = 20;
      s.chance = 0.3F;
      s.cooldownGetter = () -> jumpbackCooldown;
      s.cooldownSetter = ticks -> jumpbackCooldown = ticks;
    }, null));
  }

  @Override
  public void tick() {
    super.tick();
    if (level().isClientSide()) {
      clientTick();
    } else {
      serverTick();
    }
  }

  protected void clientTick() {
    if (isShootCharging()) {
      additionalRotation.setupTransitionTo(240.0F, 15);
    } else if (isShootReleasing()) {
      additionalRotation.setupTransitionTo(-30.0F, 10);
    } else {
      additionalRotation.setupTransitionTo(0.0F, 20);
    }
  }

  protected void serverTick() {
    this.decrementCooldown(SHOOT_COOLDOWN);
    --jumpbackCooldown;
  }

  @Override
  public int getMaxFallDistance() {
    return 3;
  }

  @Override
  public boolean isShootReleasing() {
    return this.entityData.get(SHOOT_RELEASING);
  }

  @Override
  public void setShootReleasing(boolean releasing) {
    this.entityData.set(SHOOT_RELEASING, releasing);
  }

  @Override
  public boolean isShootCharging() {
    return this.entityData.get(SHOOT_CHARGING);
  }

  @Override
  public void setShootCharging(boolean charging) {
    this.entityData.set(SHOOT_CHARGING, charging);
  }

  @Override
  public int getShootCooldown() {
    return this.entityData.get(SHOOT_COOLDOWN);
  }

  @Override
  public void setShootCooldown(int ticks) {
    this.entityData.set(SHOOT_COOLDOWN, ticks);
  }

  @Override
  public int getShootMaxCooldown() {
    return 20 + this.random.nextInt(40);
  }

  @Override
  public SoundEvent getShootChargeSoundEvent() {
    return MineCellsSounds.GRENADIER_CHARGE;
  }

  @Override
  public SoundEvent getShootReleaseSoundEvent() {
    return null;
  }

  @Override
  protected SoundEvent getDeathSound() {
    return MineCellsSounds.LEAPING_ZOMBIE_DEATH;
  }

  @Override
  public void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    nbt.putInt("shootCooldown", this.getShootCooldown());
  }

  @Override
  public void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    this.setShootCooldown(nbt.getInt("shootCooldown"));
  }

  public static AttributeSupplier.Builder createGrenadierAttributes() {
    return createLivingAttributes()
      .add(Attributes.MOVEMENT_SPEED, 0.2D)
      .add(Attributes.FOLLOW_RANGE, 16.0D)
      .add(Attributes.MAX_HEALTH, 20.0D)
      .add(Attributes.ARMOR, 4.0D);
  }

  public static class GrenadierShootGoal extends ShootGoal<GrenadierEntity> {

    public GrenadierShootGoal(GrenadierEntity entity, int actionTick, int lengthTicks) {
      super(entity, actionTick, lengthTicks, 0.3F);
    }

    @Override
    public void shoot(LivingEntity target) {
      super.shoot(target);

      Vec3 targetPos = target.position().add(this.entity.random.nextDouble() * 2.0D - 1.0D, 0.0D, this.entity.random.nextDouble() * 2.0D - 1.0D);
      Vec3 entityPos = this.entity.position();

      Vec3 delta = targetPos.subtract(entityPos).scale(0.035D).add(0.0D, 0.5D, 0.0D);

      GrenadeEntity grenade = new GrenadeEntity(MineCellsEntities.GRENADE, this.entity.level());
      grenade.setPos(entityPos.add(0.0D, 1.5D, 0.0D));
      grenade.setOwner(this.entity);
      grenade.shoot(delta);

      this.entity.level().addFreshEntity(grenade);
    }
  }
}

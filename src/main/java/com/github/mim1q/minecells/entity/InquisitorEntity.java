package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.entity.ai.goal.ShootGoal;
import com.github.mim1q.minecells.entity.interfaces.IShootEntity;
import com.github.mim1q.minecells.entity.nonliving.projectile.MagicOrbEntity;
import com.github.mim1q.minecells.registry.MineCellsEntities;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import java.util.EnumSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class InquisitorEntity extends MineCellsEntity implements IShootEntity {

  // Animation data
  public final AnimationProperty armUpProgress = new AnimationProperty(0.0F);

  private static final EntityDataAccessor<Integer> SHOOT_COOLDOWN = SynchedEntityData.defineId(InquisitorEntity.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Boolean> SHOOT_CHARGING = SynchedEntityData.defineId(InquisitorEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> SHOOT_RELEASING = SynchedEntityData.defineId(InquisitorEntity.class, EntityDataSerializers.BOOLEAN);

  public InquisitorEntity(EntityType<? extends Monster> entityType, Level world) {
    super(entityType, world);
    this.noCulling = true;
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(SHOOT_COOLDOWN, 0);
    builder.define(SHOOT_CHARGING, false);
    builder.define(SHOOT_RELEASING, false);
  }

  @Override
  protected void registerGoals() {
    super.registerGoals();
    this.goalSelector.addGoal(0, new InquisitorShootGoal(this, 10, 20));
  }

  @Override
  public void tick() {
    super.tick();
    if (level().isClientSide()) {
      if (this.isShootCharging() || this.isShootReleasing()) {
        this.armUpProgress.setupTransitionTo(1.0F, 10.0F);
      } else {
        this.armUpProgress.setupTransitionTo(0.0F, 20.0F);
      }
    }
  }

  @Override
  public int getMaxFallDistance() {
    return 3;
  }

  @Override
  protected void decrementCooldowns() {
    this.decrementCooldown(SHOOT_COOLDOWN);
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
    return 40 + this.random.nextInt(40);
  }

  @Override
  public SoundEvent getShootChargeSoundEvent() {
    return MineCellsSounds.INQUISITOR_CHARGE;
  }

  @Override
  public SoundEvent getShootReleaseSoundEvent() {
    return MineCellsSounds.INQUISITOR_RELEASE;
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

  public static AttributeSupplier.Builder createInquisitorAttributes() {
    return createLivingAttributes()
      .add(Attributes.MOVEMENT_SPEED, 0.15D)
      .add(Attributes.FOLLOW_RANGE, 24.0D)
      .add(Attributes.MAX_HEALTH, 25.0D)
      .add(Attributes.ARMOR, 2.0D);
  }

  public static class InquisitorShootGoal extends ShootGoal<InquisitorEntity> {

    public InquisitorShootGoal(InquisitorEntity entity, int actionTick, int lengthTicks) {
      super(entity, actionTick, lengthTicks, 0.3F);
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public void start() {
      super.start();
      if (this.target != null) {
        this.entity.getLookControl().setLookAt(this.target);
      }
    }

    @Override
    public void tick() {
      super.tick();
      this.entity.getMoveControl().setWantedPosition(this.target.getX(), this.target.getY(), this.target.getZ(), 0.0d);
    }

    @Override
    public void shoot(LivingEntity target) {
      Vec3 targetPos = target.position().add(0.0D, 1.3D, 0.0D);
      Vec3 entityPos = this.entity.position().add(0.0D, 2.25D, 0.0D);

      Vec3 vel = targetPos.subtract(entityPos).normalize().scale(1.0D);

      MagicOrbEntity orb = new MagicOrbEntity(MineCellsEntities.MAGIC_ORB, this.entity.level(), this.entity);
      orb.setPos(entityPos);
      orb.setDeltaMovement(vel.x(), vel.y(), vel.z());

      this.entity.level().addFreshEntity(orb);
    }
  }
}

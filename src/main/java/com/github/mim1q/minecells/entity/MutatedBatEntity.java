package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.entity.ai.goal.TimedActionGoal;
import com.github.mim1q.minecells.entity.ai.goal.TimedDashGoal;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class MutatedBatEntity extends MineCellsEntity {

  private static final EntityDataAccessor<Boolean> DASH_CHARGING = SynchedEntityData.defineId(MutatedBatEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> DASH_RELEASING = SynchedEntityData.defineId(MutatedBatEntity.class, EntityDataSerializers.BOOLEAN);

  private int dashCooldown = 80;

  public MutatedBatEntity(EntityType<? extends Monster> entityType, Level world) {
    super(entityType, world);
    this.moveControl = new FlyingMoveControl(this, 0, true);
    this.setNoGravity(true);
  }

  @Nullable
  @Override
  public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData) {
    this.setPos(this.position().add(0.0D, 3.0D, 0.0D));
    return super.finalizeSpawn(world, difficulty, spawnReason, entityData);
  }

  @Override
  public void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(DASH_CHARGING, false);
    builder.define(DASH_RELEASING, false);
  }

  @Override
  protected void registerGoals() {
    var dashGoal = new TimedDashGoal<>(this, (s) -> {
      s.cooldownSetter = (cooldown) -> this.dashCooldown = cooldown;
      s.cooldownGetter = () -> this.dashCooldown;
      s.stateSetter = this::switchDashState;
      s.chargeSound = MineCellsSounds.MUTATED_BAT_CHARGE;
      s.releaseSound = MineCellsSounds.MUTATED_BAT_RELEASE;
      s.speed = 0.8F;
      s.damage = 6.0F;
      s.defaultCooldown = 80;
      s.actionTick = 20;
      s.alignTick = 19;
      s.chance = 0.075F;
      s.length = 60;
      s.margin = 0.25D;
      s.particle = MineCellsParticles.SPECKLE.get(0xFF0000);
    }, mob -> mob.distanceTo(mob.getTarget()) < 8.0D);

    this.goalSelector.addGoal(4, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
    this.goalSelector.addGoal(0, dashGoal);
    this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 3.0D, false));

    this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 0, false, false, null));
    this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
  }

  @Override
  public void tick() {
    super.tick();
    if (this.entityData.get(DASH_CHARGING) && level().isClientSide()) {
      for (int i = 0; i < 5; i++) {
        ParticleUtils.addParticle(level(), MineCellsParticles.CHARGE, this.position().add(0.0D, 0.2D, 0.0D), Vec3.ZERO);
      }
    }
    this.dashCooldown = Math.max(0, --this.dashCooldown);
  }

  @Override
  protected PathNavigation createNavigation(Level world) {
    return new MutatedBatNavigation(this, world);
  }

  @Override
  public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
    return false;
  }

  protected void switchDashState(TimedActionGoal.State state, boolean value) {
    switch (state) {
      case CHARGE -> this.entityData.set(DASH_CHARGING, value);
      case RELEASE -> this.entityData.set(DASH_RELEASING, value);
    }
  }

  public static AttributeSupplier.Builder createMutatedBatAttributes() {
    return createMonsterAttributes()
      .add(Attributes.MAX_HEALTH, 4.0D)
      .add(Attributes.MOVEMENT_SPEED, 0.0D)
      .add(Attributes.FLYING_SPEED, 0.3D)
      .add(Attributes.ATTACK_DAMAGE, 2.0D)
      .add(Attributes.FOLLOW_RANGE, 18.0D);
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

  public static class MutatedBatNavigation extends FlyingPathNavigation {
    public MutatedBatNavigation(Monster host, Level world) {
      super(host, world);
    }

    @Override
    public Path createPath(Entity entity, int distance) {
      return this.createPath(entity.blockPosition().offset(0, 2, 0), distance);
    }
  }
}

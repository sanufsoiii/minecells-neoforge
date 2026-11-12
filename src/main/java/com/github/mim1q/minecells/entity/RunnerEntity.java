package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.entity.ai.goal.TimedActionGoal;
import com.github.mim1q.minecells.entity.ai.goal.TimedTeleportGoal;
import com.github.mim1q.minecells.entity.ai.goal.WalkTowardsTargetGoal;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.ParticleUtils;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import static com.github.mim1q.minecells.entity.ai.goal.TimedActionGoal.State.CHARGE;

public class RunnerEntity extends MineCellsEntity {

  public static final EntityDataAccessor<Boolean> TIMED_ATTACK_CHARGING = SynchedEntityData.defineId(RunnerEntity.class, EntityDataSerializers.BOOLEAN);
  public static final EntityDataAccessor<Boolean> TIMED_ATTACK_RELEASING = SynchedEntityData.defineId(RunnerEntity.class, EntityDataSerializers.BOOLEAN);
  public static final EntityDataAccessor<Boolean> TELEPORT_CHARGING = SynchedEntityData.defineId(RunnerEntity.class, EntityDataSerializers.BOOLEAN);

  public AnimationProperty bendAngle = new AnimationProperty(0.0F);
  public AnimationProperty swingChargeProgress = new AnimationProperty(0.0F);
  public AnimationProperty swingReleaseProgress = new AnimationProperty(0.0F);
  private int attackCooldown = 0;
  private int teleportCooldown = 0;

  public RunnerEntity(EntityType<RunnerEntity> type, Level world) {
    super(type, world);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(TIMED_ATTACK_CHARGING, false);
    builder.define(TIMED_ATTACK_RELEASING, false);
    builder.define(TELEPORT_CHARGING, false);
  }

  @Override
  protected void registerGoals() {
    super.registerGoals();

    this.goalSelector.addGoal(1, new WalkTowardsTargetGoal(this, 1.2F, false));
    this.goalSelector.addGoal(0, new RunnerTimedAttackGoal(this, s -> {
      s.cooldownSetter = (cooldown) -> this.attackCooldown = cooldown;
      s.cooldownGetter = () -> this.attackCooldown;
      s.stateSetter = this::switchAttackState;
      s.chargeSound = MineCellsSounds.GRENADIER_CHARGE;
      s.releaseSound = MineCellsSounds.SWIPE;
      s.defaultCooldown = 35;
      s.actionTick = 12;
      s.length = 20;
    }));
    this.goalSelector.addGoal(2, new TimedTeleportGoal<>(this, s -> {
      s.cooldownSetter = (cooldown) -> {
        this.teleportCooldown = cooldown;
        this.attackCooldown = 40;
      };
      s.cooldownGetter = () -> this.teleportCooldown;
      s.stateSetter = this::switchTeleportState;
      s.defaultCooldown = 100;
      s.actionTick = 20;
      s.length = 40;
    }, null));
  }

  @Override
  public void tick() {
    super.tick();
    if (this.entityData.get(TELEPORT_CHARGING) && level().isClientSide()) {
      for (int i = 0; i < 5; i++) {
        ParticleUtils.addParticle(
          level(),
          MineCellsParticles.CHARGE,
          this.position().add(0.0D, this.getBbHeight() * 0.5F, 0.0D),
          Vec3.ZERO
        );
      }
    }
  }

  @Override
  protected void decrementCooldowns() {
    this.attackCooldown = Math.max(0, this.attackCooldown - 1);
    this.teleportCooldown = Math.max(0, this.teleportCooldown - 1);
  }

  public static AttributeSupplier.Builder createRunnerAttributes() {
    return createMonsterAttributes()
      .add(Attributes.MAX_HEALTH, 25.0D)
      .add(Attributes.MOVEMENT_SPEED, 0.3D)
      .add(Attributes.ATTACK_DAMAGE, 8.0D)
      .add(Attributes.FOLLOW_RANGE, 14.0D);
  }

  public void switchAttackState(TimedActionGoal.State state, boolean value) {
    switch (state) {
      case CHARGE -> this.entityData.set(TIMED_ATTACK_CHARGING, value);
      case RELEASE -> this.entityData.set(TIMED_ATTACK_RELEASING, value);
    }
  }

  public void switchTeleportState(TimedActionGoal.State state, boolean value) {
    if (state == CHARGE) {
      this.entityData.set(TELEPORT_CHARGING, value);
    }
  }

  @Override
  public void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    nbt.putInt("attackCooldown", this.attackCooldown);
    nbt.putInt("teleportCooldown", this.teleportCooldown);
  }

  @Override
  public void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    this.attackCooldown = nbt.getInt("attackCooldown");
    this.teleportCooldown = nbt.getInt("teleportCooldown");
  }

  public static class RunnerTimedAttackGoal extends TimedActionGoal<RunnerEntity> {
    protected Entity target;

    public RunnerTimedAttackGoal(RunnerEntity entity, Consumer<TimedActionSettings> settingsConsumer) {
      super(entity, settingsConsumer, (runner) -> runner.teleportCooldown < 80);
    }

    @Override
    public boolean canUse() {
      this.target = this.entity.getTarget();

      return this.target != null && this.target.isAlive() && this.target.isAttackable()
        && this.entity.distanceTo(this.target) < 1.5D
        && super.canUse();
    }

    @Override
    public void tick() {
      this.entity.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 0.001D);
      this.entity.getLookControl().setLookAt(target);
      super.tick();
    }

    @Override
    protected void runAction() {
      if (this.target.isAlive() && this.entity.distanceTo(this.target) < 2.5D) {
        this.entity.doHurtTarget(this.target);
      }
    }
  }
}

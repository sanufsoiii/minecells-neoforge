package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.entity.ai.goal.TimedActionGoal;
import com.github.mim1q.minecells.entity.ai.goal.TimedDashGoal;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.ParticleUtils;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import com.google.common.collect.HashMultimap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class SewersTentacleEntity extends MineCellsEntity {
  public final AnimationProperty belowGround = new AnimationProperty(-2.0F, MathUtils::easeInOutQuad);
  public final AnimationProperty wobble = new AnimationProperty(0.0F, MathUtils::easeInOutQuad);
  public final AnimationProperty wobbleOffset = new AnimationProperty(0.0F, MathUtils::easeInOutQuad);

  private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(SewersTentacleEntity.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Boolean> BURIED = SynchedEntityData.defineId(SewersTentacleEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> SPAWNED_BY_BOSS = SynchedEntityData.defineId(SewersTentacleEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> DASH_CHARGING = SynchedEntityData.defineId(SewersTentacleEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> DASH_RELEASING = SynchedEntityData.defineId(SewersTentacleEntity.class, EntityDataSerializers.BOOLEAN);

  private static final HashMultimap<Holder<Attribute>, AttributeModifier> bossModifiers = HashMultimap.create();

  static {
    bossModifiers.put(Attributes.ARMOR, new AttributeModifier(MineCells.createId("boss_armor"), 5.0D, AttributeModifier.Operation.ADD_VALUE));
    bossModifiers.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(MineCells.createId("boss_damage"), 4.0D, AttributeModifier.Operation.ADD_VALUE));
    bossModifiers.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(MineCells.createId("boss_speed"), 0.05D, AttributeModifier.Operation.ADD_VALUE));
  }

  private int buriedTicks = 0;
  private int dashCooldown = 100;
  private float stepHeight = 0.5F;

  public SewersTentacleEntity(EntityType<SewersTentacleEntity> entityType, Level world) {
    super(entityType, world);
    stepHeight = (0.5F);
    this.updateAttributeModifiers();
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(VARIANT, 0);
    builder.define(BURIED, true);
    builder.define(SPAWNED_BY_BOSS, false);
    builder.define(DASH_CHARGING, false);
    builder.define(DASH_RELEASING, false);
  }

  @Override
  protected void registerGoals() {
    this.goalSelector.addGoal(1, new TentacleAttackGoal(this, 1.2D));
    this.goalSelector.addGoal(0, new TentacleSweepGoal(this, s -> {
      s.cooldownSetter = (cooldown) -> this.dashCooldown = cooldown;
      s.cooldownGetter = () -> this.dashCooldown;
      s.stateSetter = this::switchDashState;
      s.speed = 0.4F;
      s.onGround = true;
      s.damage = 6.0F;
      s.defaultCooldown = 100;
      s.actionTick = 5;
      s.alignTick = 4;
      s.chance = 0.075F;
      s.length = 80;
      s.margin = 0.25D;
    }));

    this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 0, false, false, null));
    this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
  }

  private void switchDashState(TimedActionGoal.State state, boolean value) {
    if (state == TimedActionGoal.State.CHARGE && value) {
      setBuried(false);
      stepHeight = (0.0F);
    }
    if (state == TimedActionGoal.State.RELEASE && !value) {
      setBuried(true);
      stepHeight = (1.0F);
    }
    switch (state) {
      case CHARGE -> this.entityData.set(DASH_CHARGING, value);
      case RELEASE -> this.entityData.set(DASH_RELEASING, value);
    }
  }

  @Nullable
  @Override
  public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData) {
    this.updateAttributeModifiers();
    float chance = this.random.nextFloat();
    int variant = 0;
    if (chance > 0.5F) {
      if (chance > 0.83F) {
        variant = 2;
      } else {
        variant = 1;
      }
    }
    this.setVariant(variant);
    return super.finalizeSpawn(world, difficulty, spawnReason, entityData);
  }

  @Override
  public float maxUpStep() {
    return stepHeight;
  }

  @Override
  public void tick() {
    super.tick();
    if (level().isClientSide()) {
      this.spawnMovingParticles();
      if (this.isAlive()) {
        if (this.isBuried()) {
          this.belowGround.setupTransitionTo(-2.5F, 20.0F);
          this.wobble.setupTransitionTo(0.0F, 15.0F);
        } else {
          this.belowGround.setupTransitionTo(0.0F, 10.0F);
          this.wobble.setupTransitionTo(1.0F, 20.0F);
        }
        if (this.getStateFromTrackedData(DASH_CHARGING, DASH_RELEASING) == TimedActionGoal.State.IDLE) {
          this.wobbleOffset.setupTransitionTo(0.0F, 20.0F);
        } else {
          this.wobbleOffset.setupTransitionTo(1.0F, 10.0F);
        }
      }
    } else if (isSpawnedByBoss() && tickCount > 20 * 3 * 60 && tickCount % 20 == 0) {
      hurt(level().damageSources().dryOut(), 5.0F);
    }
    this.dashCooldown--;
    this.buriedTicks = this.isBuried() ? this.buriedTicks + 1 : 0;
  }

  @Override
  protected void tickDeath() {
    this.belowGround.setupTransitionTo(-2.5F, 10.0F);
    super.tickDeath();
  }

  private void updateAttributeModifiers() {
    this.getAttributes().removeAttributeModifiers(bossModifiers);
    if (this.isSpawnedByBoss()) {
      this.getAttributes().addTransientAttributeModifiers(bossModifiers);
    }
  }

  protected void spawnMovingParticles() {
    BlockState blockState = level().getBlockState(BlockPos.containing(this.position().subtract(0.0F, 0.01F, 0.0F)));
    if (blockState != null && blockState.canOcclude()) {
      ParticleOptions particle = new BlockParticleOption(ParticleTypes.BLOCK, blockState);
      ParticleUtils.addInBox(
        level(),
        particle,
        AABB.ofSize(this.position().add(0.0D, 0.125D, 0.0D), 1.0D, 0.25D, 1.0D),
        this.isBuried() ? 10 : 5,
        new Vec3(-0.01D, -0.01D, -0.01D)
      );
    }
  }

  @Override
  public boolean isInvulnerableTo(DamageSource damageSource) {
    if (
      damageSource.is(DamageTypeTags.IS_EXPLOSION)
      || damageSource.is(DamageTypes.FELL_OUT_OF_WORLD)
      || damageSource.is(DamageTypes.GENERIC_KILL)
      || damageSource.isCreativePlayer()
      || damageSource.is(DamageTypes.DRY_OUT)
    ) {
      return false;
    }
    if ((this.isBuried() && this.buriedTicks > 20) || damageSource.is(DamageTypes.IN_WALL)) {
      return true;
    }
    return super.isInvulnerableTo(damageSource);
  }

  @Override
  public boolean isPushable() {
    return false;
  }

  @Override
  public boolean canCollideWith(Entity other) {
    if (other instanceof SewersTentacleEntity) {
      return true;
    }
    if (this.isBuried()) {
      return false;
    }
    return super.canCollideWith(other);
  }

  @Override
  public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
    return false;
  }

  public boolean isInvisible() {
    return this.isBuried() && (this.buriedTicks > 20 || this.tickCount <= 20);
  }

  public static AttributeSupplier.Builder createSewersTentacleAttributes() {
    return createMonsterAttributes()
      .add(Attributes.MAX_HEALTH, 30.0D)
      .add(Attributes.ARMOR, 2.5D)
      .add(Attributes.MOVEMENT_SPEED, 0.22D)
      .add(Attributes.ATTACK_DAMAGE, 6.0D)
      .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
      .add(Attributes.FOLLOW_RANGE, 32.0D)
      .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
  }

  public int getVariant() {
    return this.entityData.get(VARIANT);
  }

  public void setVariant(int variant) {
    this.entityData.set(VARIANT, variant);
  }

  public boolean isBuried() {
    return this.entityData.get(BURIED);
  }

  public void setBuried(boolean buried) {
    this.entityData.set(BURIED, buried);
  }

  public boolean isSpawnedByBoss() {
    return this.entityData.get(SPAWNED_BY_BOSS);
  }

  public void setSpawnedByBoss(boolean spawned) {
    this.entityData.set(SPAWNED_BY_BOSS, spawned);
    this.updateAttributeModifiers();
  }

  @Override
  protected SoundEvent getDeathSound() {
    return MineCellsSounds.SEWERS_TENTACLE_DEATH;
  }

  @Override
  public void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    nbt.putInt("variant", this.getVariant());
    nbt.putBoolean("buried", this.isBuried());
    nbt.putBoolean("spawnedByBoss", this.isSpawnedByBoss());
  }

  @Override
  public void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    this.setVariant(nbt.getInt("variant"));
    this.setBuried(nbt.getBoolean("buried"));
    this.setSpawnedByBoss(nbt.getBoolean("spawnedByBoss"));
  }

  public static class TentacleAttackGoal extends MeleeAttackGoal {
    private int ticks = 0;
    private boolean attacking = false;

    public TentacleAttackGoal(SewersTentacleEntity mob, double speed) {
      super(mob, speed, true);
    }

    @Override
    public void tick() {
      if (attacking) {
        if (ticks > 15) {
          ((SewersTentacleEntity) this.mob).setBuried(false);
          for (Player player : this.mob.level().getNearbyPlayers(TargetingConditions.DEFAULT, this.mob, this.mob.getBoundingBox().inflate(0.75D, 0.0D, 0.75D))) {
            this.checkAndPerformAttack(player);
          }
          if (ticks > 80) {
            this.attacking = false;
          }
        }
        ticks++;
      } else {
        ((SewersTentacleEntity) this.mob).setBuried(true);
        int maxBuriedTicks = ((SewersTentacleEntity) this.mob).isSpawnedByBoss() ? 40 : 20;
        if (((SewersTentacleEntity) this.mob).buriedTicks > maxBuriedTicks) {
          if (this.mob.getTarget() != null) {
            double x = this.mob.getTarget().getX() + (this.mob.getRandom().nextDouble() - 0.5D) * 3.0D;
            double z = this.mob.getTarget().getZ() + (this.mob.getRandom().nextDouble() - 0.5D) * 3.0D;
            this.mob.getMoveControl().setWantedPosition(x, this.mob.getTarget().getY(), z, 1.0D);
            if (this.mob.getTarget().distanceTo(this.mob) <= 1.0D) {
              this.mob.playSound(MineCellsSounds.CHARGE, 1.0F, 1.0F);
              this.attacking = true;
              this.ticks = 0;
            }
          }
        }
      }
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {
      if (this.attacking) {
        float damage = (float) this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
        target.hurt(target.damageSources().mobAttack(this.mob), damage);
        Vec3 diffNorm = this.mob.position().subtract(target.position()).normalize();
        target.knockback(1.0D, diffNorm.x, diffNorm.z);
      }
    }

    @Override
    public void stop() {
      super.stop();
      this.ticks = 0;
      this.attacking = false;
      ((SewersTentacleEntity)this.mob).setBuried(true);
    }
  }

  public static class TentacleSweepGoal extends TimedDashGoal<SewersTentacleEntity> {
    public TentacleSweepGoal(SewersTentacleEntity entity, Consumer<TimedDashSettings> settingsConsumer) {
      super(entity, settingsConsumer, e ->
        e.getTarget() != null
        && Math.abs(e.getTarget().getY() - e.getY()) < 0.1F
        && e.buriedTicks > 60
        && (e.distanceToSqr(e.getTarget()) > 16.0F || e.isSpawnedByBoss())
      );
    }

    @Override
    protected boolean shouldSlowDown() {
      return distanceTravelled > 1.25D * targetDistance;
    }

    @Override
    public boolean canContinueToUse() {
      return super.canContinueToUse() && !shouldSlowDown() && entity.fallDistance == 0 && !entity.horizontalCollision;
    }
  }
}

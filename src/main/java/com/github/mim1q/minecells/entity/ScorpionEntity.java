package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.entity.ai.goal.TimedActionGoal;
import com.github.mim1q.minecells.entity.ai.goal.TimedShootGoal;
import com.github.mim1q.minecells.entity.nonliving.projectile.ScorpionSpitEntity;
import com.github.mim1q.minecells.registry.MineCellsEntities;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.ParticleUtils;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ScorpionEntity extends MineCellsEntity {

  public AnimationProperty buriedProgress = new AnimationProperty(1.0F, MathUtils::lerp);
  public AnimationProperty swingProgress = new AnimationProperty(0.0F, MathUtils::easeInOutQuad);
  protected int shootCooldown = 0;

  public static final EntityDataAccessor<Boolean> SLEEPING = SynchedEntityData.defineId(ScorpionEntity.class, EntityDataSerializers.BOOLEAN);
  public static final EntityDataAccessor<Boolean> SHOOT_CHARGING = SynchedEntityData.defineId(ScorpionEntity.class, EntityDataSerializers.BOOLEAN);

  public ScorpionEntity(EntityType<ScorpionEntity> entityType, Level world) {
    super(entityType, world);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(SLEEPING, true);
    builder.define(SHOOT_CHARGING, false);
  }

  @Override
  protected void registerGoals() {
    this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 0, false, false, null));
  }

  protected void initGoalsLate() {
    this.goalSelector.removeAllGoals(x -> true);
    super.registerGoals();

    this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));
    this.goalSelector.addGoal(0, new TimedShootGoal<>(this, s -> {
      s.cooldownSetter = (cooldown) -> this.shootCooldown = cooldown;
      s.cooldownGetter = () -> this.shootCooldown;
      s.stateSetter = this::handleShootState;
      s.projectileCreator = (pos, targetPos) -> {
        ScorpionSpitEntity entity = new ScorpionSpitEntity(MineCellsEntities.SCORPION_SPIT, level());
        pos = pos.add(0.0D, 0.25D, 0.0D);
        entity.setPos(pos);
        entity.setDeltaMovement(targetPos.subtract(pos).normalize().scale(0.8D));
        return entity;
      };
      s.chargeSound = MineCellsSounds.SCORPION_CHARGE;
      s.actionTick = 20;
      s.length = 20;
      s.defaultCooldown = 40;
      s.chance = 0.1F;
    }, null));
  }

  @Override
  public void tick() {
    super.tick();
    if (this.isSleeping() && this.getTarget() != null) {
      this.entityData.set(SLEEPING, false);
      this.playSound(MineCellsSounds.RISE, 1.0F, 1.0F);
      this.initGoalsLate();
    }
    if (level().isClientSide()) {
      if (!this.isSleeping()) {
        this.buriedProgress.setupTransitionTo(0.0F, 20);
      }

      if (this.getEntityData().get(ScorpionEntity.SHOOT_CHARGING)) {
        this.swingProgress.setupTransitionTo(1.0F, 15);
      } else {
        this.swingProgress.setupTransitionTo(0.0F, 10);
      }
      if (this.isSleeping() || this.buriedProgress.getProgress() > 0.0F && this.buriedProgress.getProgress() < 1.0F) {
        this.spawnUnburyingParticles();
      }
    }

    this.shootCooldown = Math.max(0, --this.shootCooldown);
  }

  public void spawnUnburyingParticles() {
    BlockState blockState = level().getBlockState(BlockPos.containing(this.position().subtract(0.0F, 0.01F, 0.0F)));
    if (blockState != null && blockState.canOcclude()) {
      ParticleOptions particle = new BlockParticleOption(ParticleTypes.BLOCK, blockState);
      ParticleUtils.addInBox(
        level(),
        particle,
        AABB.ofSize(this.position().add(0.0D, 0.125D, 0.0D), 1.0D, 0.25D, 1.0D),
        5,
        new Vec3(-0.01D, -0.01D, -0.01D)
      );
    }
  }

  public void handleShootState(TimedActionGoal.State state, boolean value) {
    if (state == TimedActionGoal.State.CHARGE) {
      this.entityData.set(SHOOT_CHARGING, value);
    }
  }

  public boolean isSleeping() {
    return this.entityData.get(SLEEPING);
  }

  public static AttributeSupplier.Builder createScorpionAttributes() {
    return createMonsterAttributes()
      .add(Attributes.MAX_HEALTH, 25.0D)
      .add(Attributes.ARMOR, 5.0D)
      .add(Attributes.MOVEMENT_SPEED, 0.3D)
      .add(Attributes.FOLLOW_RANGE, 16.0D)
      .add(Attributes.ATTACK_DAMAGE, 8.0D);
  }

  @Override
  public void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    nbt.putInt("shootCooldown", this.shootCooldown);
  }

  @Override
  public void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    this.shootCooldown = nbt.getInt("shootCooldown");
  }
}

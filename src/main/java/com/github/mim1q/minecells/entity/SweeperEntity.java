package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.entity.ai.goal.JumpBackGoal;
import com.github.mim1q.minecells.entity.ai.goal.ShockwaveGoal;
import com.github.mim1q.minecells.entity.ai.goal.TimedActionGoal;
import com.github.mim1q.minecells.entity.ai.goal.WalkTowardsTargetGoal;
import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import static com.github.mim1q.minecells.util.MathUtils.radians;
import static java.lang.Math.abs;


public class SweeperEntity extends MineCellsEntity {
  private int sweepCooldown = 0;
  private int jumpbackCooldown = 0;
  private Vec3 gauntletPosition = this.position();
  private static final Vec3 GAUNTLET_OFFSET = new Vec3(-0.75D, 0.2D, -0.9D);

  public final AnimationProperty sweepCharge = new AnimationProperty(0F);
  public final AnimationProperty sweepRelease = new AnimationProperty(0F, MathUtils::easeOutBack);
  public final AnimationProperty rollCharge = new AnimationProperty(0F);

  public float rollAnimation = 0F;
  public float lastRollAnimation = 0F;

  private static final EntityDataAccessor<Boolean> SWEEP_CHARGING = SynchedEntityData.defineId(SweeperEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> SWEEP_RELEASING = SynchedEntityData.defineId(SweeperEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> JUMPBACK_RELEASING = SynchedEntityData.defineId(SweeperEntity.class, EntityDataSerializers.BOOLEAN);

  public SweeperEntity(EntityType<? extends Monster> entityType, Level world) {
    super(entityType, world);
    this.moveControl = new SweeperMoveControl(this);
  }

  @Override
  protected void registerGoals() {
    super.registerGoals();
    goalSelector.addGoal(2, new WalkTowardsTargetGoal(this, 1.0, false, 5.0));
    goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16));
    goalSelector.addGoal(0, new ShockwaveGoal<>(
      this,
      settings -> {
        settings.cooldownGetter = () -> sweepCooldown;
        settings.cooldownSetter = (cooldown) -> sweepCooldown = cooldown;
        settings.defaultCooldown = 40;
        settings.chance = 0.1F;
        settings.stateSetter = (state, value) -> this.handleStateChange(state, value, SWEEP_CHARGING, SWEEP_RELEASING);
        settings.actionTick = 20;
        settings.length = 40;
        settings.chargeSound = MineCellsSounds.SWEEPER_CHARGE;
        settings.releaseSound = MineCellsSounds.SWEEPER_RELEASE;
        settings.shockwaveBlock = MineCellsBlocks.SHOCKWAVE_FLAME;
        settings.shockwaveDamage = 6.0F;
        settings.shockwaveInterval = 1F;
      },
      e -> e.getTarget() != null
        && abs(e.getTarget().getY() - e.getY()) < 2.0
        && ((e.navigation.getPath() != null && e.navigation.getPath().canReach()) || e.distanceToSqr(e.getTarget()) < 5.0 * 5.0)
    ));
    this.goalSelector.addGoal(1, new JumpBackGoal<>(this, s -> {
      s.backStrength = 1.25;
      s.minDistance = 4.0;
      s.upStrength = 0.1;
      s.defaultCooldown = 40;
      s.actionTick = 10;
      s.length = 20;
      s.chance = 0.3F;
      s.cooldownGetter = () -> jumpbackCooldown;
      s.cooldownSetter = ticks -> jumpbackCooldown = ticks;
      s.stateSetter = (state, value) -> {
        if (state == TimedActionGoal.State.RELEASE) {
          entityData.set(JUMPBACK_RELEASING, value);
        }
      };
    }, null));
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(SWEEP_CHARGING, false);
    builder.define(SWEEP_RELEASING, false);
    builder.define(JUMPBACK_RELEASING, false);
  }

  @Override
  public void tick() {
    super.tick();

    this.sweepCooldown--;
    this.jumpbackCooldown--;

    if (level().isClientSide) {
      var lastGauntletPosition = gauntletPosition;
      gauntletPosition = position().add(MathUtils.vectorRotateY(GAUNTLET_OFFSET, radians(this.getVisualRotationYInDegrees())));
      spawnGauntletParticles(lastGauntletPosition.distanceToSqr(gauntletPosition) > 0.0001D);

      if (entityData.get(SWEEP_CHARGING)) {
        sweepCharge.setupTransitionTo(1F, 10F);
      } else {
        sweepCharge.setupTransitionTo(0F, 8F);
      }
      if (entityData.get(SWEEP_RELEASING)) {
        sweepRelease.setupTransitionTo(1F, 15F, MathUtils::easeOutBack);
      } else {
        sweepRelease.setupTransitionTo(0F, 20F, MathUtils::easeInOutQuad);
      }

      lastRollAnimation = rollAnimation;
      if (entityData.get(JUMPBACK_RELEASING)) {
        rollCharge.setupTransitionTo(1F, 2F);
        rollAnimation += 30;
      } else {
        rollCharge.setupTransitionTo(0F, 10F);
        var nearest360 = MathUtils.getClosestMultiple((int) rollAnimation, 360);
        rollAnimation = MathUtils.lerp(rollAnimation, nearest360, 0.1F);
      }
    }
  }

  public float getRollAnimation(float tickDelta) {
    return MathUtils.lerp(lastRollAnimation, rollAnimation, tickDelta);
  }

  private void spawnGauntletParticles(boolean moving) {
    var chance = moving ? 1F : 0.1F;
    if (random.nextFloat() < chance) {
      var randomOffset = new Vec3(random.nextDouble() - 0.5, random.nextDouble() - 0.5, random.nextDouble() - 0.5).scale(0.5);
      var pos = gauntletPosition.add(randomOffset);
      level().addParticle(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 0, 0.01, 0);
    }
    if (moving) {
      var randomOffset = new Vec3(random.nextDouble() - 0.5, 0.0, random.nextDouble() - 0.5).scale(0.5);
      var pos = gauntletPosition.add(randomOffset);
      level().addParticle(ParticleTypes.SMOKE, pos.x, pos.y, pos.z, 0, 0.01, 0);
    }
  }

  public static AttributeSupplier.Builder createSweeperAttributes() {
    return createMonsterAttributes()
      .add(Attributes.MAX_HEALTH, 24.0D)
      .add(Attributes.MOVEMENT_SPEED, 0.19D)
      .add(Attributes.ATTACK_DAMAGE, 6.0D)
      .add(Attributes.FOLLOW_RANGE, 18.0D)
      .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D);
  }

  private static class SweeperMoveControl extends MoveControl {
    public SweeperMoveControl(Mob entity) {
      super(entity);
    }

    @Override
    public void tick() {
      if (this.mob.tickCount % 30 == 0 && this.operation == Operation.MOVE_TO) {
        this.mob.playSound(SoundEvents.GRINDSTONE_USE, 1.0F, 1.0F);
      }
      if (this.mob.tickCount % 30 <= 15) {
        super.tick();
      } else {
        this.mob.setSpeed(0F);
      }
    }
  }
}

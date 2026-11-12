package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.entity.ai.goal.TimedActionGoal;
import com.github.mim1q.minecells.entity.ai.goal.WalkTowardsTargetGoal;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;

public class FlyEntity extends MineCellsEntity {
  private int biteCooldown = 0;
  public static final EntityDataAccessor<Boolean> BITE_CHARGING = SynchedEntityData.defineId(FlyEntity.class, EntityDataSerializers.BOOLEAN);
  public static final EntityDataAccessor<Boolean> BITE_RELEASING = SynchedEntityData.defineId(FlyEntity.class, EntityDataSerializers.BOOLEAN);

  public final AnimationProperty bite = new AnimationProperty(0.0F, MathUtils::easeInOutQuad);

  public FlyEntity(EntityType<? extends FlyEntity> entityType, Level world) {
    super(entityType, world);

    this.setNoGravity(true);
    this.moveControl = new FlyingMoveControl(this, 20, true);
  }

  @Override
  protected void registerGoals() {
    super.registerGoals();

    this.goalSelector.addGoal(0, new BiteAttack(
      this,
      settings -> {
        settings.cooldownGetter = () -> this.biteCooldown;
        settings.cooldownSetter = (cooldown) -> this.biteCooldown = cooldown * (int)(1F + this.random.nextFloat() * 0.25F);
        settings.stateSetter = (state, value) -> this.handleStateChange(state, value, BITE_CHARGING, BITE_RELEASING);
        settings.actionTick = 15;
        settings.length = 25;
        settings.defaultCooldown = 50;
        settings.chance = 0.2F;
        settings.chargeSound = MineCellsSounds.FLY_CHARGE;
        settings.releaseSound = MineCellsSounds.FLY_RELEASE;
      },
      null
    ));

    this.goalSelector.addGoal(4, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
    this.goalSelector.addGoal(1, new WalkTowardsTargetGoal(this, 3.0D, false));

    this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 0, false, false, null));
    this.targetSelector.addGoal(0, new HurtByTargetGoal(this));  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(BITE_CHARGING, false);
    builder.define(BITE_RELEASING, false);
  }

  @Override
  public void tick() {
    super.tick();
    if (this.level().isClientSide) {
      if (this.entityData.get(BITE_CHARGING)) {
        bite.setupTransitionTo(1.0F, 8.0F, MathUtils::easeOutBack);
      } else if (this.entityData.get(BITE_RELEASING)) {
        bite.setupTransitionTo(0.0F, 4.0F, MathUtils::easeInOutQuad);
      }
    } else {
      this.biteCooldown = Math.max(0, this.biteCooldown - 1);
    }
  }

  @Override
  public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
    return false;
  }

  @Override
  public boolean isPushable() {
    return !this.entityData.get(BITE_CHARGING);
  }

  @Nullable
  @Override
  protected SoundEvent getAmbientSound() {
    return MineCellsSounds.FLY_FLY;
  }

  @Override
  public void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    nbt.putInt("biteCooldown", this.biteCooldown);
  }

  @Override
  public void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    this.biteCooldown = nbt.getInt("biteCooldown");
  }

  @Override
  protected PathNavigation createNavigation(Level world) {
    FlyingPathNavigation birdNavigation = new FlyingPathNavigation(this, world) {
      @Override
      public boolean isStableDestination(BlockPos pos) {
        return !this.level.getBlockState(pos.below()).isAir();
      }

      @Override
      public Path createPath(Entity entity, int distance) {
        return this.createPath(entity.getX(), entity.getY() + 1.5, entity.getZ(), distance);
      }
    };
    birdNavigation.setCanOpenDoors(false);
    birdNavigation.setCanFloat(false);
    birdNavigation.setCanPassDoors(true);
    return birdNavigation;
  }

  public static AttributeSupplier.Builder createFlyAttributes() {
    return createMonsterAttributes()
      .add(Attributes.MAX_HEALTH, 10.0D)
      .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
      .add(Attributes.MOVEMENT_SPEED, 0.0D)
      .add(Attributes.FLYING_SPEED, 0.33D)
      .add(Attributes.ATTACK_DAMAGE, 6.0D)
      .add(Attributes.FOLLOW_RANGE, 18.0D);
  }

  private static class BiteAttack extends TimedActionGoal<FlyEntity> {
    protected BiteAttack(FlyEntity entity, Consumer<TimedActionSettings> settingsConsumer, Predicate<FlyEntity> predicate) {
      super(entity, settingsConsumer, predicate);
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
      var target = entity.getTarget();
      return super.canUse() && target != null && target.distanceToSqr(entity) < 4.0D;
    }

    @Override
    public void start() {
      super.start();
      this.entity.lookAt(this.entity.getTarget(), 180.0F, 180.0F);
      this.entity.getNavigation().stop();
    }

    @Override
    protected void runAction() {
      var target = entity.getTarget();
      if (target != null && target.distanceToSqr(entity) < 6.0D) {
        target.hurt(target.level().damageSources().mobAttack(entity), (float) entity.getAttributeValue(Attributes.ATTACK_DAMAGE));
      }
    }
  }
}

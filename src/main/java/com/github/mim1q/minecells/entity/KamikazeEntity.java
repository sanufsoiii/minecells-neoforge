package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.world.MineCellsExplosion;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

public class KamikazeEntity extends MineCellsEntity {

  public AnimationProperty rotation = new AnimationProperty(180.0F);

  private static final EntityDataAccessor<Integer> FUSE = SynchedEntityData.defineId(KamikazeEntity.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Boolean> SLEEPING = SynchedEntityData.defineId(KamikazeEntity.class, EntityDataSerializers.BOOLEAN);

  public KamikazeEntity(EntityType<? extends Monster> entityType, Level world) {
    super(entityType, world);
    this.moveControl = new FlyingMoveControl(this, 0, true);
    this.setNoGravity(true);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(FUSE, -1);
    builder.define(SLEEPING, true);
  }

  @Override
  protected void registerGoals() {
    this.goalSelector.addGoal(3, new KamikazeFlyGoal(this, 1.0D));
    this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
    this.goalSelector.addGoal(0, new KamikazeAttackGoal(this, 1.0D, 3.0D));

    this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 0, true, true, null));
  }

  @Nullable
  @Override
  public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData) {
    this.setPosRaw(this.getX(), this.getY() + 0.25D, this.getZ());
    return super.finalizeSpawn(world, difficulty, spawnReason, entityData);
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
    if (this.isSleeping()) {
      this.rotation.setupTransitionTo(180.0F, 0.1F);
    } else {
      this.rotation.setupTransitionTo(0.0F, 20.0F);
    }
  }

  protected void serverTick() {
    int fuse = this.getFuse();
    if (fuse == 0 && this.isAlive()) {
      this.explode();
      level().playSound(null, this.getX(), this.getY(), this.getZ(), MineCellsSounds.KAMIKAZE_DEATH, SoundSource.HOSTILE, 1.0F, 1.0F);
      this.discard();
    }
    this.setFuse(fuse - 1);
  }

  public void explode() {
    if (!level().isClientSide()) {
      MineCellsExplosion.explode((ServerLevel) level(), this, this, this.position(), 20.0F, 6.0F);
    }
  }

  @Override
  public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
    return false;
  }

  @Override
  protected PathNavigation createNavigation(Level world) {
    FlyingPathNavigation navigation = new FlyingPathNavigation(this, world);
    navigation.setCanOpenDoors(false);
    navigation.setCanFloat(false);
    navigation.setCanPassDoors(true);
    return navigation;
  }

  public int getFuse() {
    return this.entityData.get(FUSE);
  }

  public void setFuse(int fuse) {
    this.entityData.set(FUSE, fuse);
  }

  public boolean isSleeping() {
    return this.entityData.get(SLEEPING);
  }

  public void setSleeping(boolean sleeping) {
    this.entityData.set(SLEEPING, sleeping);
  }

  @Override
  protected SoundEvent getDeathSound() {
    return MineCellsSounds.KAMIKAZE_DEATH;
  }

  @Override
  public void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    nbt.putBoolean("sleeping", this.isSleeping());
  }

  @Override
  public void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    this.setSleeping(nbt.getBoolean("sleeping"));
  }

  public static AttributeSupplier.Builder createKamikazeAttributes() {
    return createLivingAttributes()
      .add(Attributes.MOVEMENT_SPEED, 0.2D)
      .add(Attributes.FLYING_SPEED, 3.0D)
      .add(Attributes.ATTACK_DAMAGE, 1.0D)
      .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
      .add(Attributes.FOLLOW_RANGE, 16.0D)
      .add(Attributes.MAX_HEALTH, 2.0D);
  }

  public static class KamikazeFlyGoal extends WaterAvoidingRandomFlyingGoal {

    protected final KamikazeEntity entity;

    public KamikazeFlyGoal(KamikazeEntity entity, double d) {
      super(entity, d);
      this.entity = entity;
    }

    @Override
    public boolean canUse() {
      return super.canUse() && !this.entity.isSleeping();
    }
  }

  public static class KamikazeAttackGoal extends Goal {

    protected final KamikazeEntity entity;
    protected final double speed;
    protected final double distance;

    public KamikazeAttackGoal(KamikazeEntity entity, double speed, double distance) {
      this.entity = entity;
      this.speed = speed;
      this.distance = distance;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
      return this.entity.getTarget() != null;
    }

    @Override
    public boolean canContinueToUse() {
      return this.entity.getTarget() != null && this.entity.getTarget().isAlive();
    }

    @Override
    public void start() {
      this.entity.setSleeping(false);
      this.entity.level().playSound(null, this.entity.getX(), this.entity.getY(), this.entity.getZ(), MineCellsSounds.KAMIKAZE_WAKE, SoundSource.HOSTILE, 1.0F, 1.0F);
    }

    @Override
    public void stop() {
    }

    @Override
    public void tick() {
      Entity target = this.entity.getTarget();
      if (target != null) {
        Vec3 pos = target.position();
        this.entity.getMoveControl().setWantedPosition(pos.x, pos.y + 1.5D, pos.z, this.speed);
        this.entity.getLookControl().setLookAt(target);
        if (this.entity.distanceTo(target) <= this.distance && this.entity.getFuse() < 0) {
          this.entity.setFuse(30);
          this.entity.level().playSound(null, this.entity.getX(), this.entity.getY(), this.entity.getZ(), MineCellsSounds.KAMIKAZE_CHARGE, SoundSource.HOSTILE, 1.0F, 1.0F);
        }
      }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
      return true;
    }
  }
}

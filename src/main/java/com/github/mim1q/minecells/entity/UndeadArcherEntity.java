package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.entity.ai.goal.JumpBackGoal;
import com.github.mim1q.minecells.entity.ai.goal.ShootGoal;
import com.github.mim1q.minecells.entity.ai.goal.WalkTowardsTargetGoal;
import com.github.mim1q.minecells.entity.interfaces.IShootEntity;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class UndeadArcherEntity extends MineCellsEntity implements IShootEntity {

  public final AnimationProperty handsUpProgess = new AnimationProperty(0.0F);
  public final AnimationProperty pullProgress = new AnimationProperty(0.0F);
  private int jumpbackCooldown = 0;
  private static final EntityDataAccessor<Boolean> SHOOT_CHARGING = SynchedEntityData.defineId(UndeadArcherEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> SHOOT_RELEASING = SynchedEntityData.defineId(UndeadArcherEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Integer> SHOOT_COOLDOWN = SynchedEntityData.defineId(UndeadArcherEntity.class, EntityDataSerializers.INT);

  public UndeadArcherEntity(EntityType<UndeadArcherEntity> type, Level world) {
    super(type, world);
  }

  @Override
  protected void registerGoals() {
    super.registerGoals();
    this.goalSelector.addGoal(1, new JumpBackGoal<>(this, s -> {
      s.minDistance = 8.0;
      s.sideStrength = 0.66;
      s.defaultCooldown = 10;
      s.actionTick = 5;
      s.length = 10;
      s.chance = 0.3F;
      s.cooldownGetter = () -> jumpbackCooldown;
      s.cooldownSetter = ticks -> jumpbackCooldown = ticks;
    }, it -> !it.isShootCharging() && !it.isShootReleasing()));
    this.goalSelector.addGoal(1, new UndeadArcherShootGoal(this, 15, 25, 0.5F));
    this.goalSelector.addGoal(2, new WalkTowardsTargetGoal(this, 1.0D, false, 8.5F));
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(SHOOT_CHARGING, false);
    builder.define(SHOOT_RELEASING, false);
    builder.define(SHOOT_COOLDOWN, 0);
  }

  @Nullable
  @Override
  public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData) {
    SpawnGroupData result = super.finalizeSpawn(world, difficulty, spawnReason, entityData);
    this.setItemInHand(this.getUsedItemHand(), Items.BOW.getDefaultInstance());
    this.setLeftHanded(false);
    return result;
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

  private void clientTick() {
    if (isShootCharging()) {
      handsUpProgess.setupTransitionTo(1.0F, 10);
      pullProgress.setupTransitionTo(1.0F, 20);
    } else {
      handsUpProgess.setupTransitionTo(0.0F, 5);
      pullProgress.setupTransitionTo(0.0F, 5);
    }
  }

  private void serverTick() {
    --jumpbackCooldown;
  }

  @Override
  protected void decrementCooldowns() {
    this.decrementCooldown(SHOOT_COOLDOWN);
  }

  @Override
  public int getMaxFallDistance() {
    return 3;
  }

  public static AttributeSupplier.Builder createUndeadArcherAttributes() {
    return createMonsterAttributes()
      .add(Attributes.MAX_HEALTH, 20.0D)
      .add(Attributes.ARMOR, 3.0D)
      .add(Attributes.MOVEMENT_SPEED, 0.23D)
      .add(Attributes.ATTACK_DAMAGE, 4.0D)
      .add(Attributes.FOLLOW_RANGE, 24.0D);
  }

  @Override
  public boolean isShootCharging() {
    return this.entityData.get(SHOOT_CHARGING);
  }

  @Override
  public void setShootCharging(boolean charging) {
    this.setAggressive(charging);
    this.entityData.set(SHOOT_CHARGING, charging);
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
  public int getShootCooldown() {
    return this.entityData.get(SHOOT_COOLDOWN);
  }

  @Override
  public void setShootCooldown(int ticks) {
    this.entityData.set(SHOOT_COOLDOWN, ticks);
  }

  @Override
  public int getShootMaxCooldown() {
    return 20;
  }

  @Override
  public SoundEvent getShootChargeSoundEvent() {
    return MineCellsSounds.BOW_CHARGE;
  }

  @Override
  public SoundEvent getShootReleaseSoundEvent() {
    return MineCellsSounds.BOW_RELEASE;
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

  public static class UndeadArcherShootGoal extends ShootGoal<UndeadArcherEntity> {
    public UndeadArcherShootGoal(UndeadArcherEntity entity, int actionTick, int lengthTicks, float chance) {
      super(entity, actionTick, lengthTicks, chance);
    }

    @Override
    public boolean canUse() {
      return this.entity.getMainHandItem().getItem() == Items.BOW && super.canUse();
    }

    @Override
    public void shoot(LivingEntity target) {
      super.shoot(target);
      var arrow = EntityType.ARROW.create(target.level());
      if (arrow == null) return;
      arrow.setPosRaw(this.entity.getX(), this.entity.getEyeY(), this.entity.getZ());
      double d = target.getX() - this.entity.getX();
      double e = target.getY(0.33D) - arrow.getY();
      double f = target.getZ() - this.entity.getZ();
      double g = Math.sqrt(d * d + f * f);
      arrow.shoot(d, e + g * 0.2D, f, 1.6F, 1.0F);
      this.entity.level().addFreshEntity(arrow);
    }

    @Override
    public void tick() {
      super.tick();
      this.entity.startUsingItem(ProjectileUtil.getWeaponHoldingHand(this.entity, Items.BOW));
      if (this.entity.isShootReleasing()) {
        this.entity.stopUsingItem();
      }
    }
  }
}

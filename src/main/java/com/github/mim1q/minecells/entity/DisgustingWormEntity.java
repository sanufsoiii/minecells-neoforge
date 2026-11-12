package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.entity.nonliving.projectile.DisgustingWormEggEntity;
import com.github.mim1q.minecells.registry.MineCellsEntities;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class DisgustingWormEntity extends MineCellsEntity {

  private int soundCountdown = 0;

  public DisgustingWormEntity(EntityType<DisgustingWormEntity> entityType, Level world) {
    super(entityType, world);
  }

  @Override
  protected void registerGoals() {
    super.registerGoals();
    this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    this.goalSelector.addGoal(2, new RandomStrollGoal(this, 1.0D));
    this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0D));

    this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 0, false, false, null));

    this.goalSelector.addGoal(0, new MeleeAttackGoal(this, 1.75D, false));
  }

  @Override
  public void tick() {
    super.tick();
    if (!level().isClientSide() && this.isAggressive()) {
      if (this.soundCountdown > 0) {
        this.soundCountdown--;
      } else {
        level().playSound(null, getX(), getY(), getZ(), MineCellsSounds.DISGUSTING_WORM_ATTACK, SoundSource.HOSTILE, 1.0F, 1.0F);
        this.soundCountdown = 60 + this.random.nextInt(100);
      }
    }
  }

  @Override
  public void die(DamageSource source) {
    for (int i = 0; i < 6; i++) {
      Vec3 velocity = new Vec3(this.random.nextDouble() - 0.5D, 0.7D + this.random.nextDouble() * 0.5D, this.random.nextDouble() - 0.5D).scale(0.3D);

      DisgustingWormEggEntity grenade = new DisgustingWormEggEntity(MineCellsEntities.DISGUSTING_WORM_EGG, level());
      grenade.setPos(this.position());
      grenade.shoot(velocity);
      grenade.setFuse(15 + i * 5 + this.random.nextInt(5));

      level().addFreshEntity(grenade);
    }
  }

  @Override
  protected SoundEvent getDeathSound() {
    return MineCellsSounds.DISGUSTING_WORM_DEATH;
  }

  public static AttributeSupplier.Builder createDisgustingWormAttributes() {
    return createLivingAttributes()
      .add(Attributes.MOVEMENT_SPEED, 0.2D)
      .add(Attributes.FOLLOW_RANGE, 16.0D)
      .add(Attributes.MAX_HEALTH, 15.0D)
      .add(Attributes.ATTACK_DAMAGE, 12.0D)
      .add(Attributes.ATTACK_KNOCKBACK, 0.5D);
  }
}

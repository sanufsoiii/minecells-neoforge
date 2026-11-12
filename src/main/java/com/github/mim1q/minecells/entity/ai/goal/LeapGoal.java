package com.github.mim1q.minecells.entity.ai.goal;

import com.github.mim1q.minecells.entity.MineCellsEntity;
import com.github.mim1q.minecells.entity.interfaces.ILeapEntity;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class LeapGoal<E extends MineCellsEntity & ILeapEntity> extends Goal {

  protected E entity;
  protected LivingEntity target;
  protected int ticks = 0;
  protected final int actionTick;
  protected final int lengthTicks;
  protected final float chance;
  List<UUID> alreadyAttacked;

  public LeapGoal(E entity, int actionTick, int lengthTicks, float chance) {
    this.actionTick = actionTick;
    this.lengthTicks = lengthTicks;
    this.chance = chance;
    this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    this.entity = entity;
    this.alreadyAttacked = new ArrayList<>();
  }

  @Override
  public boolean canUse() {
    LivingEntity target = this.entity.getTarget();
    if (target == null)
      return false;

    return this.entity.getLeapCooldown() == 0
      && this.entity.hasLineOfSight(target)
      && this.entity.getY() >= this.entity.getTarget().getY()
      && this.entity.getRandom().nextFloat() < this.chance
      && this.entity.distanceTo(target) <= this.entity.getLeapRange();
  }

  @Override
  public void start() {
    this.target = this.entity.getTarget();
    this.entity.setLeapCharging(true);
    this.ticks = 0;
    this.alreadyAttacked.clear();

    if (!this.entity.level().isClientSide() && this.entity.getLeapChargeSoundEvent() != null) {
      this.entity.playSound(this.entity.getLeapChargeSoundEvent(), 1.0F, 1.0F);
    }
  }

  @Override
  public boolean canContinueToUse() {
    return (this.target != null && this.ticks < this.lengthTicks || !this.entity.onGround()) && this.target.isAlive();
  }

  @Override
  public void stop() {
    this.entity.setLeapCharging(false);
    this.entity.setLeapReleasing(false);
    this.entity.setLeapCooldown(this.entity.getLeapMaxCooldown());
  }

  @Override
  public void tick() {
    if (this.target != null) {

      if (this.ticks < this.actionTick) {
        this.entity.getMoveControl().setWantedPosition(this.target.getX(), this.target.getY(), this.target.getZ(), 0.01D);
        this.entity.getLookControl().setLookAt(this.target);
      } else if (this.ticks == this.actionTick) {
        this.leap();
      } else if (!this.entity.onGround()) {
        this.attack();
      }

      this.ticks++;
    }
  }

  public void leap() {
    this.entity.setLeapCharging(false);
    this.entity.setLeapReleasing(true);

    Vec3 diff = this.target.position().add(this.entity.position().scale(-1.0D));
    Vec3 vel = diff.multiply(0.3D, 0.05D, 0.3D).add(0.0D, 0.3D, 0.0D);
    if (vel.length() > 3.0D) {
      vel = vel.normalize().scale(3.0D);
    }
    this.entity.setDeltaMovement(vel);
    if (!this.entity.level().isClientSide() && this.entity.getLeapReleaseSoundEvent() != null) {
      this.entity.playSound(this.entity.getLeapReleaseSoundEvent(), 1.0F, 1.0F);
    }
  }

  public void attack() {
    List<Player> players = this.entity.level().getEntitiesOfClass(Player.class, this.entity.getBoundingBox().inflate(0.33D), e -> !this.alreadyAttacked.contains(e.getUUID()));
    for (Player player : players) {
      player.hurt(entity.damageSources().mobAttack(this.entity), this.entity.getLeapDamage());
      this.alreadyAttacked.add(player.getUUID());
    }
  }
}

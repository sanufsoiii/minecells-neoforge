package com.github.mim1q.minecells.entity.ai.goal;

import com.github.mim1q.minecells.entity.MineCellsEntity;
import com.github.mim1q.minecells.entity.interfaces.IShootEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

public class ShootGoal<E extends MineCellsEntity & IShootEntity> extends Goal {

  protected E entity;
  protected LivingEntity target;
  protected int ticks = 0;
  protected final int actionTick;
  protected final int lengthTicks;
  protected final float chance;

  public ShootGoal(E entity, int actionTick, int lengthTicks, float chance) {
    this.actionTick = actionTick;
    this.lengthTicks = lengthTicks;
    this.chance = chance;
    this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    this.entity = entity;
  }

  @Override
  public boolean canUse() {
    LivingEntity target = this.entity.getTarget();
    if (target == null)
      return false;

    return this.entity.getShootCooldown() == 0
      && this.entity.hasLineOfSight(target)
      && this.entity.getRandom().nextFloat() < this.chance;
  }

  @Override
  public void start() {
    this.target = this.entity.getTarget();
    this.entity.setShootCharging(true);
    this.ticks = 0;

    if (!this.entity.level().isClientSide() && this.entity.getShootChargeSoundEvent() != null) {
      this.entity.playSound(this.entity.getShootChargeSoundEvent(), 1.0F, 1.0f);
    }
  }

  @Override
  public boolean canContinueToUse() {
    return (this.ticks < this.lengthTicks && this.target != null && this.target.isAlive());
  }

  @Override
  public void stop() {
    this.entity.setShootCharging(false);
    this.entity.setShootReleasing(false);
    this.entity.setShootCooldown(this.entity.getShootMaxCooldown());
  }

  @Override
  public void tick() {
    if (this.target != null) {
      this.entity.getLookControl().setLookAt(target);
      var targetPos = target.position();
      this.entity.getMoveControl().setWantedPosition(targetPos.x(), targetPos.y(), targetPos.z(), 0.01D);
      if (this.ticks == this.actionTick && !this.entity.level().isClientSide()) {
        if (this.entity.getShootReleaseSoundEvent() != null) {
          this.entity.playSound(this.entity.getShootReleaseSoundEvent(), 1.0F, 1.0f);
        }
        this.shoot(this.target);
      }
    }
    this.ticks++;
  }

  public void shoot(LivingEntity target) {
    this.entity.setShootCharging(false);
    this.entity.setShootReleasing(true);
  }
}

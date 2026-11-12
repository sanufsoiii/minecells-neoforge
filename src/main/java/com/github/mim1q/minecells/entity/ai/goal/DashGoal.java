package com.github.mim1q.minecells.entity.ai.goal;

import com.github.mim1q.minecells.entity.MineCellsEntity;
import com.github.mim1q.minecells.entity.interfaces.IDashEntity;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class DashGoal<E extends MineCellsEntity & IDashEntity> extends Goal {

  protected final E entity;
  protected LivingEntity target;
  protected Vec3 velocity;
  protected double distance;
  protected double distanceTravelled;
  protected int ticks = 0;
  protected final int releaseTick;
  protected final int restTick;
  protected final int lengthTicks;
  protected final float chance;
  protected final float speed;
  protected List<Entity> alreadyAttacked;

  public DashGoal(E entity, int releaseTick, int restTick, int lengthTicks, float chance, float speed) {
    this.entity = entity;
    this.releaseTick = releaseTick;
    this.restTick = restTick;
    this.lengthTicks = lengthTicks;
    this.chance = chance;
    this.speed = speed;
    this.alreadyAttacked = new ArrayList<>();

    this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
  }

  @Override
  public boolean canUse() {
    this.target = this.entity.getTarget();

    return this.target != null
      && this.entity.getDashCooldown() == 0
      && this.entity.hasLineOfSight(this.target)
      && this.entity.position().distanceTo(this.target.position()) < 10.0F
      && this.entity.getRandom().nextFloat() < this.chance;
  }

  @Override
  public void start() {
    this.entity.setDashCharging(true);
    this.ticks = 0;
    this.distanceTravelled = 0;
    this.alreadyAttacked.clear();

    if (!this.entity.level().isClientSide() && this.entity.getDashChargeSoundEvent() != null) {
      this.entity.playSound(this.entity.getDashChargeSoundEvent(), 1.0F, 1.0F);
    }
  }

  @Override
  public void stop() {
    this.entity.setDashCharging(false);
    this.entity.setDashReleasing(false);
    this.entity.setDashCooldown(this.entity.getDashMaxCooldown());
  }

  @Override
  public boolean canContinueToUse() {
    return this.target != null && this.target.isAlive() && this.ticks < this.lengthTicks;
  }

  @Override
  public void tick() {
    if (this.ticks == this.restTick || this.distanceTravelled > this.distance + 2.0D) {
      this.entity.setDashReleasing(false);
    } else if (this.ticks == this.releaseTick) {
      this.velocity = this.getVelocity();
      this.distance = this.target.position().distanceTo(this.entity.position());
      this.entity.setDashCharging(false);
      this.entity.setDashReleasing(true);
      if (this.entity.getDashReleaseSoundEvent() != null) {
        this.entity.playSound(this.entity.getDashReleaseSoundEvent(), 1.0F, 1.0F);
      }
    }
    if (this.entity.isDashReleasing()) {
      this.moveToTarget();
      this.attack();
    } else if (this.entity.isDashCharging()) {
      this.entity.getMoveControl().setWantedPosition(this.target.getX(), this.target.getY(), this.target.getZ(), 0.01F);
      this.entity.move(MoverType.SELF, this.getVelocity().scale(0.01F));
      this.entity.getLookControl().setLookAt(this.target, 360.0F, 360.0F);
      this.entity.getNavigation().stop();
    }

    this.ticks++;
  }

  protected Vec3 getVelocity() {
    return this.target.position()
      .add(0.0D, this.target.getEyeHeight(), 0.0D)
      .subtract(this.entity.position())
      .normalize()
      .scale(this.speed);
  }

  protected void moveToTarget() {
    this.entity.move(MoverType.SELF, this.velocity);
    this.distanceTravelled += this.speed;
  }

  public void attack() {
    List<Player> players = this.entity.level().getEntitiesOfClass(Player.class, this.entity.getBoundingBox().inflate(0.33D), e -> !this.alreadyAttacked.contains(e));
    for (Player player : players) {
      player.hurt(entity.damageSources().mobAttack(this.entity), this.entity.getDashDamage());
      this.alreadyAttacked.add(player);
    }
  }

  @Override
  public boolean requiresUpdateEveryTick() {
    return true;
  }
}

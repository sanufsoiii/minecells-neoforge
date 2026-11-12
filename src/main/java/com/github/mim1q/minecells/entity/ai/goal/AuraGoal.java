package com.github.mim1q.minecells.entity.ai.goal;

import com.github.mim1q.minecells.entity.MineCellsEntity;
import com.github.mim1q.minecells.entity.damage.MineCellsDamageSource;
import com.github.mim1q.minecells.entity.interfaces.IAuraEntity;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

public class AuraGoal<E extends MineCellsEntity & IAuraEntity> extends Goal {

  protected E entity;
  protected int ticks = 0;
  protected final double radius;
  protected final int actionTick;
  protected final int lengthTicks;
  protected final float chance;

  public AuraGoal(E entity, double radius, int actionTick, int lengthTicks, float chance) {
    this.entity = entity;
    this.radius = radius;
    this.actionTick = actionTick;
    this.lengthTicks = lengthTicks;
    this.chance = chance;
  }

  @Override
  public boolean canUse() {
    Player closestPlayer = this.entity.level().getNearestPlayer(this.entity, this.radius - 1.0D);
    return this.entity.getAuraCooldown() == 0
      && closestPlayer != null
      && this.entity.hasLineOfSight(closestPlayer)
      && !(closestPlayer.isCreative() || closestPlayer.isSpectator())
      && this.entity.getRandom().nextFloat() < this.chance;
  }

  @Override
  public void start() {
    this.ticks = 0;
    this.entity.setAuraCharging(true);
    this.entity.playSound(this.entity.getAuraChargeSoundEvent(), 1.0F, 1.0f);
  }

  @Override
  public boolean canContinueToUse() {
    return this.ticks < this.lengthTicks;
  }

  @Override
  public void stop() {
    this.entity.setAuraCharging(false);
    this.entity.setAuraReleasing(false);
    this.entity.setAuraCooldown(this.entity.getAuraMaxCooldown());
  }

  @Override
  public void tick() {
    if (this.ticks == this.actionTick) {
      this.entity.setAuraCharging(false);
      this.entity.setAuraReleasing(true);
      this.entity.playSound(this.entity.getAuraReleaseSoundEvent(), 1.0F, 1.0f);
    } else if (this.ticks >= this.actionTick && this.ticks % 2 == 0) {
      this.damage();
    }
    this.ticks++;
  }

  protected void damage() {
    List<Entity> playersInRange = this.entity.level().getEntities(
      this.entity,
      this.entity.getBoundingBox().inflate(this.radius),
      (e) -> e instanceof Player && this.entity.distanceTo(e) <= this.radius
    );
    for (Entity player : playersInRange) {
      player.hurt(MineCellsDamageSource.AURA.get(this.entity.level(), this.entity), this.entity.getAuraDamage());
    }
  }
}

package com.github.mim1q.minecells.effect;

import com.github.mim1q.minecells.entity.damage.MineCellsDamageSource;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.registry.MineCellsStatusEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class BleedingStatusEffect extends MineCellsStatusEffect {

  public BleedingStatusEffect() {
    super(MobEffectCategory.HARMFUL, 0xFF0000, true, MineCellsEffectFlags.BLEEDING, false);
  }

  @Override
  public boolean applyEffectTick(LivingEntity entity, int amplifier) {
    entity.hurt(MineCellsDamageSource.BLEEDING.get(entity.level(), null), 0.5F);
    if (entity.level() instanceof ServerLevel serverWorld) {
      serverWorld.sendParticles(
        MineCellsParticles.DROP.get(0xFF0000),
        entity.getX(),
        entity.getY() + entity.getBbHeight() / 2f,
        entity.getZ(),
        2,
        entity.getBbWidth() / 4f,
        entity.getBbHeight() / 4f,
        entity.getBbWidth() / 4f,
        0.1D
      );
    }
    return true;
  }

  @Override
  public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
    int interval = getInterval(amplifier);
    return duration % interval == 0;
  }

  private int getInterval(int amplifier) {
    return Math.max(5, 20 - amplifier * 4);
  }

  public static void apply(LivingEntity entity, int duration) {
    var effect = entity.getEffect(MineCellsStatusEffects.BLEEDING);
    int newLevel = 0;
    if (effect != null) {
      newLevel = effect.getAmplifier() + 1;
    }
    if (newLevel >= 6) {
      entity.hurt(MineCellsDamageSource.BLEEDING.get(entity.level(), null), 12.0F);
      entity.removeEffect(MineCellsStatusEffects.BLEEDING);
      return;
    }

    entity.addEffect(new MobEffectInstance(MineCellsStatusEffects.BLEEDING, duration, newLevel, false, false, true));
  }
}

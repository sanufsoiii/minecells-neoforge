package com.github.mim1q.minecells.effect;

import com.github.mim1q.minecells.mixin.entity.MobEntityAccessor;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class FrozenStatusEffect extends MineCellsStatusEffect {
  private final boolean slow;

  public FrozenStatusEffect(MineCellsEffectFlags flag, int color, boolean slow) {
    super(MobEffectCategory.HARMFUL, color, false, flag, false);
    this.slow = slow;
  }

  @Override
  public void onEffectStarted(LivingEntity entity, int amplifier) {
    super.onEffectStarted(entity, amplifier);
    if (entity instanceof Mob mob) {
      mob.getNavigation().stop();
      mob.setSpeed(0.0F);
    }
  }

  @Override
  public void onRemoved(LivingEntity entity, AttributeMap attributes, int amplifier) {
    super.onRemoved(entity, attributes, amplifier);
    if (slow) {
      entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100 * (amplifier + 1), amplifier, false, false, true));
    }
    if (entity instanceof Mob mob) {
      ((MobEntityAccessor) mob).getGoalSelector().getAvailableGoals().forEach(it -> {
        if (it.isRunning()) it.stop();
      });
    }
  }
}

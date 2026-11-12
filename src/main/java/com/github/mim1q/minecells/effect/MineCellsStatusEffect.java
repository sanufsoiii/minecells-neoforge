package com.github.mim1q.minecells.effect;

import com.github.mim1q.minecells.accessor.LivingEntityAccessor;
import com.github.mim1q.minecells.mixin.entity.LivingEntityMixin;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class MineCellsStatusEffect extends MobEffect {

  private final boolean shouldApplyUpdateEffect;
  private final MineCellsEffectFlags flag;
  private final boolean curable;

  public MineCellsStatusEffect(MobEffectCategory statusEffectCategory, int color, boolean applyUpdateEffect, MineCellsEffectFlags flag, boolean curable) {
    super(statusEffectCategory, color);
    this.shouldApplyUpdateEffect = applyUpdateEffect;
    this.flag = flag;
    this.curable = curable;
  }

  @Override
  public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
    return this.shouldApplyUpdateEffect;
  }

  public void onRemoved(LivingEntity entity, AttributeMap attributes, int amplifier) {
    if (flag != null) {
      ((LivingEntityAccessor) entity).setMineCellsFlag(flag, false);
    }
  }

  @Override
  public void onEffectStarted(LivingEntity entity, int amplifier) {
    if (flag != null) {
      ((LivingEntityAccessor) entity).setMineCellsFlag(flag, true);
    }
    super.onEffectStarted(entity, amplifier);
  }

  public boolean isIncurable() {
    return !curable;
  }
}

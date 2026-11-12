package com.github.mim1q.minecells.effect;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class ProtectedStatusEffect extends MineCellsStatusEffect {
  public ProtectedStatusEffect() {
    super(MobEffectCategory.BENEFICIAL, 0x99BBFF, false, MineCellsEffectFlags.PROTECTED, false);
  }

  @Override
  public void onEffectStarted(LivingEntity entity, int amplifier) {
    entity.setInvulnerable(true);
    super.onEffectStarted(entity, amplifier);
  }

  @Override
  public void onRemoved(LivingEntity entity, AttributeMap attributes, int amplifier) {
    entity.setInvulnerable(false);
      super.onRemoved(entity, attributes, amplifier);
  }
}

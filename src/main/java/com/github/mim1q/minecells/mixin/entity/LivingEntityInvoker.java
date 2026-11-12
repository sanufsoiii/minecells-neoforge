package com.github.mim1q.minecells.mixin.entity;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityInvoker {
  @Invoker("onEffectRemoved")
  void invokeOnStatusEffectRemoved(MobEffectInstance effect);
}

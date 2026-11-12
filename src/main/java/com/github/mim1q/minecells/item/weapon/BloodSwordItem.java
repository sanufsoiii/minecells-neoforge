package com.github.mim1q.minecells.item.weapon;

import com.github.mim1q.minecells.effect.BleedingStatusEffect;
import com.github.mim1q.minecells.item.weapon.melee.CustomMeleeWeapon;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class BloodSwordItem extends CustomMeleeWeapon {
  public BloodSwordItem(Properties settings) {
    super("blood_sword", settings);
  }

  @Override
  public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
    BleedingStatusEffect.apply(target, 20 * 5);
    return super.hurtEnemy(stack, target, attacker);
  }
}

package com.github.mim1q.minecells.item.weapon;

import com.github.mim1q.minecells.accessor.LivingEntityAccessor;
import com.github.mim1q.minecells.item.weapon.melee.CustomMeleeWeapon;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class SpiteSwordItem extends CustomMeleeWeapon {
  public SpiteSwordItem(Properties settings) {
    super("spite_sword", settings);
  }

  @Override
  public boolean canCrit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
    var lastAttacked = ((LivingEntityAccessor) attacker).getLastDamageTime();
    return attacker.level().getGameTime() - lastAttacked <= 80;
  }
}

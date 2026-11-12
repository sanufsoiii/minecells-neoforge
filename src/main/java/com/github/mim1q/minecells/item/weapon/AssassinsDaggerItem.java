package com.github.mim1q.minecells.item.weapon;

import com.github.mim1q.minecells.item.weapon.melee.CustomMeleeWeapon;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class AssassinsDaggerItem extends CustomMeleeWeapon {
  public AssassinsDaggerItem(Properties settings) {
    super("assassins_dagger", settings);
  }

  @Override
  public boolean canCrit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
    if (target == null) return false;

    float difference = Mth.degreesDifferenceAbs(target.yBodyRot, attacker.getYHeadRot());
    return difference < 60.0F;
  }
}

package com.github.mim1q.minecells.item.weapon;

import com.github.mim1q.minecells.accessor.PlayerEntityAccessor;
import com.github.mim1q.minecells.item.weapon.melee.CustomMeleeWeapon;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class BalancedBladeItem extends CustomMeleeWeapon {
  public BalancedBladeItem(Properties settings) {
    super("balanced_blade", settings);
  }

  @Override
  public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
    stack.setEntityRepresentation(attacker);
    if (attacker instanceof PlayerEntityAccessor player) {
      player.addBalancedBladeStack();
    }
    return super.hurtEnemy(stack, target, attacker);
  }

  @Override
  public boolean canCrit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
    return true;
  }

  @Override
  public float getAdditionalCritDamage(ItemStack stack, @Nullable LivingEntity target, @Nullable LivingEntity attacker) {
    if (attacker instanceof PlayerEntityAccessor player) {
      return player.getBalancedBladeStacks() * super.getAdditionalCritDamage(stack, target, attacker);
    }
    return 9 * super.getAdditionalCritDamage(stack, target, attacker);
  }

  @Override
  public boolean shouldPlayCritSound(ItemStack stack, @Nullable LivingEntity target, @Nullable LivingEntity attacker) {
    if (attacker instanceof PlayerEntityAccessor player) {
      return player.getBalancedBladeStacks() >= 9;
    }
    return false;
  }
}

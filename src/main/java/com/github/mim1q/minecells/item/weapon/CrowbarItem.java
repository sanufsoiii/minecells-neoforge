package com.github.mim1q.minecells.item.weapon;

import com.github.mim1q.minecells.item.weapon.melee.CustomMeleeWeapon;
import com.github.mim1q.minecells.util.LegacyUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class CrowbarItem extends CustomMeleeWeapon {
  public CrowbarItem(Properties settings) {
    super("crowbar", settings);
  }

  @Override
  public boolean canCrit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
    long lastDoorBreakTime = LegacyUtil.getOrCreateNbt(stack).getLong("lastDoorBreakTime");
    return attacker.level().getGameTime() - lastDoorBreakTime < 20 * 5;
  }
}

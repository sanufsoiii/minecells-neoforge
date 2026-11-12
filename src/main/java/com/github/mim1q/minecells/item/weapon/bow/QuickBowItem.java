package com.github.mim1q.minecells.item.weapon.bow;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class QuickBowItem extends CustomBowItem {
  public QuickBowItem(Properties settings) {
    super(settings, CustomArrowType.QUICK);
  }

  @Override
  public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
    super.onUseTick(world, user, stack, remainingUseTicks);
    if (world.isClientSide) return;

    if (remainingUseTicks == 1) {
      shoot(world, user, stack);
      var arrow = user.getProjectile(stack);
      loadMaxProjectiles(world, (Player) user, stack, arrow, this.maxProjectileCount);
    }
  }

  @Override
  public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) { }

  @Override
  public int getUseDuration(ItemStack stack, LivingEntity user) {
    return this.getDrawTime(user, stack) + 2;
  }

  @Override
  public float getFovMultiplier(Player player, ItemStack stack) {
    if (player.isUsingItem()) {
      return 0.9f;
    }
    return 1.0f;
  }
}

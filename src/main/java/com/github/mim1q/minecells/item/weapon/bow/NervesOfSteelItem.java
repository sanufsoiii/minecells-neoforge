package com.github.mim1q.minecells.item.weapon.bow;

import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.LegacyUtil;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class NervesOfSteelItem extends CustomBowItem {
  public NervesOfSteelItem(Properties settings) {
    super(settings, CustomArrowType.NERVES_OF_STEEL);
  }

  @Override public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
    if (world.isClientSide) return;

    var ticks = stack.getUseDuration(user) - remainingUseTicks;
    if (ticks >= 30 && ticks <= 40) {
      LegacyUtil.getOrCreateNbt(stack).putBoolean("crit", true);
    }

    super.releaseUsing(stack, world, user, remainingUseTicks);

    LegacyUtil.getOrCreateNbt(stack).remove("crit");
  }

  @Override
  public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
    super.onUseTick(world, user, stack, remainingUseTicks);

    if (world.isClientSide) return;
    var ticks = stack.getUseDuration(user) - remainingUseTicks;

    if (ticks == 29) {
      world.playSound(null, user.blockPosition(), MineCellsSounds.CRIT, SoundSource.PLAYERS, 0.5f, 1.2f);
    }
  }
}

package com.github.mim1q.minecells.item.weapon.bow;

import com.github.mim1q.minecells.entity.nonliving.projectile.CustomArrowEntity;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import static net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;


public class HeavyCrossbowItem extends CustomCrossbowItem {
  public HeavyCrossbowItem(Properties settings) {
    super(settings, CustomArrowType.HEAVY_BOLT, 3);
  }

  @Override
  protected void shoot(Level world, LivingEntity user, ItemStack stack) {
    world.playSound(null, user.blockPosition(), MineCellsSounds.BOW_RELEASE, SoundSource.PLAYERS, 0.7f, 0.9f);
    var velocity = user.getViewVector(1f);

    var loaded = getLoadedProjectiles(stack);
    for (int y = 0; y < loaded * 3; y++) {
      spawnArrow(world, (Player) user, stack, velocity);
    }

    setLoadedProjectiles(stack, 0);
  }

  @Override
  protected CustomArrowEntity spawnArrow(Level world, Player user, ItemStack stack, Vec3 velocity) {
    var arrow = super.spawnArrow(world, user, stack, velocity);
    arrow.pickup = DISALLOWED;
    return arrow;
  }
}

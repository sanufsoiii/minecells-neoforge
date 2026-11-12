package com.github.mim1q.minecells.item.weapon.bow;

import com.github.mim1q.minecells.registry.MineCellsSounds;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.level.Level;

public class CustomCrossbowItem extends CustomBowItem {
  public CustomCrossbowItem(Properties settings, CustomArrowType arrowType) {
    super(settings, arrowType);
  }

  protected CustomCrossbowItem(Properties settings, CustomArrowType arrowType, int maxProjectileCount) {
    super(settings, arrowType, maxProjectileCount);
  }

  @Override
  public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
    if (world.isClientSide) return;

    var ticks = getUseDuration(stack, user) - remainingUseTicks;
    if (!CrossbowItem.isCharged(stack) && ticks > getDrawTime(user, stack) && user.isAlwaysTicking()) {
      this.arrowType.getAmmoItem().ifPresent(it ->
        stack.set(
          DataComponents.CHARGED_PROJECTILES,
          ChargedProjectiles.of(getDefaultInstance().copyWithCount(maxProjectileCount))
        )
      );
      var loaded = loadMaxProjectiles(world, (Player) user, stack, user.getProjectile(stack), maxProjectileCount);
      CustomBowItem.setLoadedProjectiles(stack, loaded);
    }
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
    var stack = user.getItemInHand(hand);

    if (CrossbowItem.isCharged(stack)) {
      shoot(world, user, stack);
      this.arrowType.getAmmoItem().ifPresent(it ->
        stack.set(
          DataComponents.CHARGED_PROJECTILES,
          ChargedProjectiles.of(List.of())
        )
      );

      stack.hurtAndBreak(1, user, user.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
      return InteractionResultHolder.consume(stack);
    }

    var hasAmmo = !user.getProjectile(stack).isEmpty() || user.isCreative();
    if (!hasAmmo) {
      return InteractionResultHolder.fail(stack);
    }

    world.playSound(null, user.blockPosition(), MineCellsSounds.BOW_CHARGE, SoundSource.PLAYERS, 1f, 0.8f);
    return ItemUtils.startUsingInstantly(world, user, hand);
  }

  @Override
  public UseAnim getUseAnimation(ItemStack stack) {
    return UseAnim.CROSSBOW;
  }

  @Override
  public float getFovMultiplier(Player player, ItemStack stack) {
    return 1.0f;
  }
}

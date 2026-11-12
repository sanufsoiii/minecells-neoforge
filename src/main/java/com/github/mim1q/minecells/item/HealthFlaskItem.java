package com.github.mim1q.minecells.item;

import com.github.mim1q.minecells.registry.MineCellsStatusEffects;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class HealthFlaskItem extends Item {
  private static final String TOOLTIP_KEY = "item.minecells.health_flask.tooltip";

  public HealthFlaskItem(Properties settings) {
    super(settings);
  }

  @Override
  public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
    user.heal(4.0F);
    user.removeEffect(MineCellsStatusEffects.BLEEDING);
    user.removeEffect(MobEffects.POISON);
    stack.setCount(stack.getCount() - 1);
    return stack;
  }

  @Override
  public int getUseDuration(ItemStack stack, LivingEntity user) {
    return 40;
  }

  @Override
  public UseAnim getUseAnimation(ItemStack stack) {
    return UseAnim.DRINK;
  }

  @Override
  public SoundEvent getEatingSound() {
    return SoundEvents.GENERIC_DRINK;
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
    return ItemUtils.startUsingInstantly(world, user, hand);
  }

  @Override
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
    tooltip.add(Component.translatable(TOOLTIP_KEY, 2).withStyle(net.minecraft.ChatFormatting.GRAY));
  }
}

package com.github.mim1q.minecells.item;

import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.ParticleUtils;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class ResetRuneItem extends Item {
  private static final ParticleOptions PARTICLE = MineCellsParticles.SPECKLE.get(0x97FFA7);

  public ResetRuneItem(Properties settings) {
    super(settings);
  }

  @Override
  public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
    if (user instanceof ServerPlayer player && world instanceof ServerLevel serverWorld) {
      // todo
      player.getCooldowns().addCooldown(this, 20 * 120);
      world.playSound(null, user.getX(), user.getY(), user.getZ(), MineCellsSounds.TELEPORT_RELEASE, SoundSource.PLAYERS, 1.0F, 1.0F);
      stack.setCount(stack.getCount() - 1);
    }
    return stack;
  }

  @Override
  public int getUseDuration(ItemStack stack, LivingEntity user) {
    return 40;
  }

  @Override
  public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
    super.releaseUsing(stack, world, user, remainingUseTicks);
    if (user instanceof ServerPlayer player) {
      player.getCooldowns().addCooldown(this, 40);
    }
  }

  @Override
  public UseAnim getUseAnimation(ItemStack stack) {
    return UseAnim.BOW;
  }

  @Override
  public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
    if (world.isClientSide) {
      ParticleUtils.addAura(
        world,
        user.position().add(0.0, 1.25, 0.0),
        PARTICLE,
        Mth.clamp(20 - remainingUseTicks, 5, 20),
        1.25F,
        -0.05
      );
    }
    super.onUseTick(world, user, stack, remainingUseTicks);
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
    if (user.getCooldowns().isOnCooldown(this) || !MineCellsDimension.isMineCellsDimension(world)) {
      return InteractionResultHolder.fail(user.getItemInHand(hand));
    }
    world.playLocalSound(user.getX(), user.getY(), user.getZ(), MineCellsSounds.TELEPORT_CHARGE, SoundSource.PLAYERS, 1.0F, 1.0F, true);
    return ItemUtils.startUsingInstantly(world, user, hand);
  }

  @Override
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
    tooltip.add(Component.translatable("item.minecells.reset_rune.tooltip").withStyle(ChatFormatting.GRAY));
  }
}

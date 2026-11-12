package com.github.mim1q.minecells.item.weapon.bow;

import com.github.mim1q.minecells.entity.nonliving.projectile.CustomArrowEntity;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorContext;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorParameter;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SingleUseProjectileItem extends Item implements CustomArrowShooter {
  private final CustomArrowType arrowType;

  public SingleUseProjectileItem(Properties settings, CustomArrowType arrowType) {
    super(settings);
    this.arrowType = arrowType;
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
    var stack = user.getItemInHand(hand);
    if (!world.isClientSide) {
      shoot(world, user, stack);
      var context = ValueCalculatorContext.create()
        .with(ValueCalculatorParameter.HOLDER, user)
        .with(ValueCalculatorParameter.HOLDER_STACK, stack);
      user.getCooldowns().addCooldown(this, arrowType.getCooldown(context));
    }
    stack.shrink(1);
    return InteractionResultHolder.consume(stack);
  }

  protected void shoot(Level world, LivingEntity user, ItemStack stack) {
    world.playSound(null, user.blockPosition(), MineCellsSounds.LEAPING_ZOMBIE_RELEASE, SoundSource.PLAYERS, 0.5f, 1.3f);

    var velocity = user.getViewVector(1f);
    spawnArrow(world, (Player) user, stack, velocity);
  }

  protected void spawnArrow(Level world, Player user, ItemStack stack, Vec3 velocity) {
    var arrow = new CustomArrowEntity(world, user, arrowType, user.getEyePosition(), stack);
    var context = ValueCalculatorContext.create()
      .with(ValueCalculatorParameter.HOLDER, user)
      .with(ValueCalculatorParameter.HOLDER_STACK, stack);
    arrow.shoot(velocity.x(), velocity.y(), velocity.z(), arrowType.getSpeed(context), arrowType.getSpread(context));
    world.addFreshEntity(arrow);
  }

  @Override
  public CustomArrowType getArrowType() {
    return arrowType;
  }
}

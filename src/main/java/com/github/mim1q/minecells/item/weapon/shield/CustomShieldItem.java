package com.github.mim1q.minecells.item.weapon.shield;

import com.github.mim1q.minecells.util.LegacyUtil;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorContext;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorParameter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import static com.github.mim1q.minecells.registry.MineCellsItems.CELL_INFUSED_STEEL;
import static com.github.mim1q.minecells.registry.MineCellsItems.CELL_INFUSED_STEEL_MATERIAL;
import static java.lang.Math.acos;
import static java.lang.Math.toDegrees;


public class CustomShieldItem extends TieredItem {
  private static final int MAX_USE_DURATION = 60 * 60 * 20;
  public final CustomShieldType shieldType;

  public CustomShieldItem(Properties settings, CustomShieldType type) {
    super(CELL_INFUSED_STEEL_MATERIAL, settings);
    this.shieldType = type;
  }

  @Override
  public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
    super.onUseTick(world, user, stack, remainingUseTicks);
    shieldType.onHold(new CustomShieldType.ShieldHoldContext((Player) user, MAX_USE_DURATION - remainingUseTicks));
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
    shieldType.onUse(new CustomShieldType.ShieldUseContext(user));
    return ItemUtils.startUsingInstantly(world, user, hand);
  }

  @Override
  public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
    var parried = hasParried(stack);
    var ctx = ValueCalculatorContext.create()
      .with(ValueCalculatorParameter.HOLDER, user)
      .with(ValueCalculatorParameter.HOLDER_STACK, stack);
    var cooldown = shieldType.getCooldown(ctx, parried);
    ((Player) user).getCooldowns().addCooldown(this, cooldown);
    setParried(stack, false);
  }

  @Override
  public UseAnim getUseAnimation(ItemStack stack) {
    return UseAnim.BLOCK;
  }

  @Override
  public int getUseDuration(ItemStack stack, LivingEntity user) {
    return MAX_USE_DURATION;
  }

  public static Float getAngleDifference(
    Player player,
    DamageSource source
  ) {
    if (source.getSourcePosition() == null) return null;

    var damageDirection = source.getSourcePosition().subtract(player.position());
    var playerRotation = player.getLookAngle();

    var dotProduct = damageDirection.dot(playerRotation);
    var aMagnitude = damageDirection.length();
    var bMagnitude = playerRotation.length();

    return (float) toDegrees(acos(dotProduct / (aMagnitude * bMagnitude)));
  }

  public static void setParried(ItemStack stack, boolean parried) {
    LegacyUtil.getOrCreateNbt(stack).putBoolean("parried", parried);
  }

  public static boolean hasParried(ItemStack stack) {
    return LegacyUtil.getOrCreateNbt(stack).getBoolean("parried");
  }

  @Override
  public boolean isValidRepairItem(ItemStack stack, ItemStack ingredient) {
    return ingredient.is(CELL_INFUSED_STEEL);
  }
}

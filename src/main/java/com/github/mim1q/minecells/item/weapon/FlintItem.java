package com.github.mim1q.minecells.item.weapon;

import com.github.mim1q.minecells.entity.nonliving.ShockwavePlacer;
import com.github.mim1q.minecells.item.weapon.interfaces.WeaponWithAbility;
import com.github.mim1q.minecells.item.weapon.melee.CustomMeleeWeapon;
import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.ParticleUtils;
import com.github.mim1q.minecells.valuecalculators.ModValueCalculators;
import dev.mim1q.gimm1q.screenshake.ScreenShakeUtils;
import dev.mim1q.gimm1q.valuecalculators.ValueCalculator;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FlintItem extends CustomMeleeWeapon implements WeaponWithAbility {
  private static final ValueCalculator ABILITY_DAMAGE_CALCULATOR = ModValueCalculators.of("melee/the_flint", "ability_damage", 0.0);
  private static final ValueCalculator ABILITY_COOLDOWN_CALCULATOR = ModValueCalculators.of("melee/the_flint", "ability_cooldown", 0.0);

  public FlintItem(Properties settings) {
    super("the_flint", settings);
  }

  @Override
  public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
    var tick = (3600 * 20) - remainingUseTicks;
    if (world.isClientSide()) {
      ParticleUtils.addAura(world, user.position().add(0.0D, 1.0D, 0.0D), ParticleTypes.FLAME, 1, 2.0, -0.1);
      if (tick == 20) {
        user.playSound(MineCellsSounds.CRIT, 0.5F, 0.9F);
      }
    }
  }

  @Override
  public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
    if (world.isClientSide()) return;

    var tick = (3600 * 20) - remainingUseTicks;
    if (user.isAlwaysTicking()) {
      var player = (Player) user;
      player.getCooldowns().addCooldown(this, tick >= 20 ? getAbilityCooldown(stack, user) : 20);
    } else return;

    if (tick < 20) return;

    user.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20, 0, false, false, false));

    List.of(-3F, 3F).forEach(degOffset -> {
      var offset = MathUtils.vectorRotateY(new Vec3(1.0, 0.0, 0.0), MathUtils.radians(user.getYRot() + degOffset));
      var placer = ShockwavePlacer.createLine(
        world,
        user.position(),
        user.position().add(offset.scale(12)),
        1.5F,
        MineCellsBlocks.SHOCKWAVE_FLAME_PLAYER.defaultBlockState(),
        user.getUUID(),
        getAbilityDamage(stack, null, null)
      );
      world.addFreshEntity(placer);
    });
    world.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(user.position(), 3.0, 2.0, 3.0), e -> e != user).forEach(entity -> {
      entity.hurt(world.damageSources().playerAttack((Player) user), getAbilityDamage(stack, user, entity) * 2);
      if (entity.distanceToSqr(user) < 4.0) {
        var knockback = user.position().subtract(entity.position()).normalize();
        entity.knockback(0.5, knockback.x, knockback.z);
      }
    });
    var flintHand = user.getItemInHand(InteractionHand.MAIN_HAND).is(this) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    user.swing(flintHand, true);
    world.playSound(null, user.getX(), user.getY(), user.getZ(), MineCellsSounds.FLINT_RELEASE, SoundSource.PLAYERS, 1.0F, 1.0F);
    world.playSound(null, user.getX(), user.getY(), user.getZ(), MineCellsSounds.HIT_FLOOR, SoundSource.PLAYERS, 1.0F, 1.0F);

    stack.hurtAndBreak(2, user, user.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);

    ScreenShakeUtils.shakeAround(
      (ServerLevel) world,
      user.position(),
      3.0f,
      20,
      0,
      5,
      "minecells:weapon_flint"
    );
  }

  @Override
  public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
    return stack;
  }

  @Override
  public UseAnim getUseAnimation(ItemStack stack) {
    return UseAnim.BOW;
  }

  @Override
  public int getUseDuration(ItemStack stack, LivingEntity user) {
    return 3600 * 20;
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
    world.playSound(null, user.getX(), user.getY(), user.getZ(), MineCellsSounds.FLINT_CHARGE, SoundSource.PLAYERS, 1.0F, 1.0F);
    return ItemUtils.startUsingInstantly(world, user, hand);
  }

  @Override
  public ValueCalculator getAbilityDamageCalculator() {
    return ABILITY_DAMAGE_CALCULATOR;
  }

  @Override
  public ValueCalculator getAbilityCooldownCalculator() {
    return ABILITY_COOLDOWN_CALCULATOR;
  }
}

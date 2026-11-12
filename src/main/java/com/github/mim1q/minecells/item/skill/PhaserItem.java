package com.github.mim1q.minecells.item.skill;

import com.github.mim1q.minecells.accessor.PlayerEntityAccessor;
import com.github.mim1q.minecells.item.weapon.interfaces.WeaponWithAbility;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.registry.MineCellsStatusEffects;
import com.github.mim1q.minecells.valuecalculators.ModValueCalculators;
import dev.mim1q.gimm1q.valuecalculators.ValueCalculator;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class PhaserItem extends Item implements WeaponWithAbility {
  private static final ValueCalculator ABILITY_DAMAGE_CALCULATOR = ModValueCalculators.of("spells/phaser", "damage", 0.0);
  private static final ValueCalculator ABILITY_COOLDOWN_CALCULATOR = ModValueCalculators.of("spells/phaser", "cooldown", 0.0);

  public PhaserItem(Properties settings) {
    super(settings);
  }

  private static boolean teleportBehindTarget(Level world, Player player, LivingEntity target) {
    if (target == null) {
      return false;
    }
    var raycast = world.clip(new ClipContext(player.getEyePosition(), target.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
    if (raycast.isInside()) {
      return false;
    }
    Vec3 targetPos = target.position().add(target.getViewVector(0.0F).multiply(-1.0D, 0.0D, -1.0D).scale(0.5D + target.getBbWidth()));
    if (
      world.getBlockState(BlockPos.containing(targetPos)).canOcclude()
        || world.getBlockState(BlockPos.containing(targetPos).above()).canOcclude()
    ) {
      return false;
    }
    if (world.isClientSide()) {
      return true;
    }
    world.playSound(null, player.getX(), player.getY(), player.getZ(), MineCellsSounds.TELEPORT_RELEASE, SoundSource.PLAYERS, 1.0F, 1.0F);
    target.addEffect(new MobEffectInstance(MineCellsStatusEffects.STUNNED, 30, 0, false, false, true));
    ((PlayerEntityAccessor) player).setInvincibilityFrames(10);
    player.teleportTo((ServerLevel) world, targetPos.x, targetPos.y, targetPos.z, Set.of(), target.yHeadRot, player.getXRot());
    return true;
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
    ItemStack stack = user.getItemInHand(hand);
    Vec3 searchPos = user.position().add(user.getLookAngle().scale(4.0D));
    var closestEntity = world.getNearestEntity(
      LivingEntity.class,
      TargetingConditions.forCombat(),
      user,
      searchPos.x,
      searchPos.y,
      searchPos.z,
      AABB.ofSize(searchPos, 8.0D, 8.0D, 8.0D)
    );

    boolean canTeleport = teleportBehindTarget(world, user, closestEntity);
    if (world.isClientSide()) {
      return InteractionResultHolder.success(stack);
    }

    if (canTeleport) {
      stack.hurtAndBreak(1, user, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
      user.addEffect(new MobEffectInstance(MineCellsStatusEffects.ASSASSINS_STRENGTH, 20 * 5));
      user.getCooldowns().addCooldown(this, getAbilityCooldown(stack, user));
      closestEntity.hurt(user.damageSources().mobAttack(user), getAbilityDamage(stack, user, closestEntity));
      return InteractionResultHolder.success(stack);
    }
    user.getCooldowns().addCooldown(this, 20);
    return InteractionResultHolder.fail(stack);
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

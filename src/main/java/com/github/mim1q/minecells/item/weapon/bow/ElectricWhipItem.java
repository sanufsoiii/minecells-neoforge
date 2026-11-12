package com.github.mim1q.minecells.item.weapon.bow;

import com.github.mim1q.minecells.entity.damage.MineCellsDamageSource;
import com.github.mim1q.minecells.item.weapon.interfaces.WeaponWithAbility;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.registry.MineCellsStatusEffects;
import com.github.mim1q.minecells.valuecalculators.ModValueCalculators;
import dev.mim1q.gimm1q.valuecalculators.ValueCalculator;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ElectricWhipItem extends Item implements WeaponWithAbility {
  private static final ValueCalculator ABILITY_DAMAGE_CALCULATOR = ModValueCalculators.of("spells/electric_whip", "damage", 0.0);
  private static final ValueCalculator ABILITY_COOLDOWN_CALCULATOR = ModValueCalculators.of("spells/electric_whip", "cooldown", 0.0);

  public ElectricWhipItem(Properties settings) {
    super(settings);
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {

    if (world.isClientSide()) {
      return InteractionResultHolder.success(user.getItemInHand(hand));
    }

    var userEyePos = user.getEyePosition().subtract(0, 0.5, 0);
    var direction = user.getLookAngle();
    var maxDistance = 5.5;
    var maxPos = userEyePos.add(direction.scale(maxDistance));
    var raycast = world.clip(new ClipContext(
      userEyePos,
      maxPos,
      ClipContext.Block.COLLIDER,
      ClipContext.Fluid.NONE,
      user
    ));

    var particleLength = 4;

    if (raycast.getType() == HitResult.Type.BLOCK) {
      maxPos = raycast.getLocation();
      particleLength = (int) raycast.getLocation().distanceTo(userEyePos);
    }

    ((ServerLevel) world).sendParticles(
      MineCellsParticles.ELECTRICITY.get(direction, particleLength, 0x95ddff, 1f),
      userEyePos.x(),
      userEyePos.y(),
      userEyePos.z(),
      1,
      0.0D,
      0.0D,
      0.0D,
      0.0D
    );

    user.getItemInHand(hand).hurtAndBreak(1, user, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);

    var length = maxPos.subtract(userEyePos).length();
    for (var delta = 0.0; delta < length; delta += 0.5) {
      var center = userEyePos.add(direction.scale(delta));
      var box = AABB.ofSize(center, 1.0, 1.0, 1.0);
      var entities = world.getEntities(
        user,
        box,
        it -> it instanceof LivingEntity
      );
      for (var entity : entities) {
        entity.hurt(
          MineCellsDamageSource.ELECTRICITY.get(world, user),
          getAbilityDamage(user.getItemInHand(hand), user, (LivingEntity) entity)
        );
        ((LivingEntity) entity).addEffect(
          new MobEffectInstance(
            MineCellsStatusEffects.ELECTRIFIED,
            20 * 3 + 1,
            2,
            false,
            false,
            true
          ),
          user
        );
      }
    }

    world.playSound(null, user.blockPosition(), MineCellsSounds.SHOCK, SoundSource.PLAYERS, 1f, 1f);
    user.getCooldowns().addCooldown(this, getAbilityCooldown(user.getItemInHand(hand), user));

    return InteractionResultHolder.success(user.getItemInHand(hand));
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

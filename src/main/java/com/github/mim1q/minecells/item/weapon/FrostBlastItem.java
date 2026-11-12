package com.github.mim1q.minecells.item.weapon;

import com.github.mim1q.minecells.item.weapon.interfaces.WeaponWithAbility;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.registry.MineCellsStatusEffects;
import com.github.mim1q.minecells.util.ParticleUtils;
import com.github.mim1q.minecells.valuecalculators.ModValueCalculators;
import dev.mim1q.gimm1q.valuecalculators.ValueCalculator;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FrostBlastItem extends Item implements WeaponWithAbility {
  private static final ValueCalculator ABILITY_DAMAGE_CALCULATOR = ModValueCalculators.of("spells/frost_blast", "damage", 0.0);
  private static final ValueCalculator ABILITY_COOLDOWN_CALCULATOR = ModValueCalculators.of("spells/frost_blast", "cooldown", 0.0);

  public FrostBlastItem(Properties settings) {
    super(settings);
  }

  @Override
  public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
    stack.hurtAndBreak(1, user, user.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
    user.playSound(MineCellsSounds.FROST_BLAST, 1.0F, 1.1F);
    if (user.level().isClientSide()) {
      for (int i = 0; i < 20; i++) {
        Vec3 pos = user.position().add(0.0D, 1.25D, 0.0D);
        Vec3 vel = Vec3.directionFromRotation(
          user.getXRot() + (user.getRandom().nextFloat() - 0.5F) * 45.0F,
          user.getYRot() + (user.getRandom().nextFloat() - 0.5F) * 45.0F
        );
        ParticleUtils.addParticle(
           world,
          ParticleTypes.SNOWFLAKE,
          pos,
          vel.scale(0.25D + user.getRandom().nextDouble() * 0.25D).add(0.0D, 0.1D, 0.0D)
        );
      }
      return stack;
    }
    if (user.isAlwaysTicking()) {
      ((Player) user).getCooldowns().addCooldown(this, getAbilityCooldown(stack, user));
    }
    Set<LivingEntity> entities = new HashSet<>();
    for (int i = 1; i <= 3; ++i) {
      Vec3 searchPos = user.position().add(user.getLookAngle().scale(i * 1.5F));
      AABB searchBox = AABB.ofSize(searchPos, 1.0D + 0.75D * i, 1.5D, 1.0D + 0.75D * i);
      entities.addAll(world.getEntitiesOfClass(LivingEntity.class, searchBox, e -> e != user));
    }
    for (LivingEntity entity : entities) {
      applyFreeze(entity);
      entity.hurt(world.damageSources().freeze(), getAbilityDamage(stack, user, entity));
    }
    return stack;
  }

  @Override
  public UseAnim getUseAnimation(ItemStack stack) {
    return UseAnim.BOW;
  }

  @Override
  public int getUseDuration(ItemStack stack, LivingEntity user) {
    return 20;
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
    return ItemUtils.startUsingInstantly(world, user, hand);
  }

  public static void applyFreeze(LivingEntity entity) {
    int duration = 20 * 5;
    Level world = entity.level();
    if (world.getBlockState(entity.blockPosition()).getFluidState().is(FluidTags.WATER)) {
      world.setBlockAndUpdate(entity.blockPosition(), Blocks.ICE.defaultBlockState());
      duration = 20 * 10;
    }
    entity.playSound(MineCellsSounds.FREEZE, 1.0F, 1.0F);
    entity.addEffect(new MobEffectInstance(MineCellsStatusEffects.FROZEN, duration, 0, false, false, true));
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

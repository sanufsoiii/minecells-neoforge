package com.github.mim1q.minecells.item.weapon;

import com.github.mim1q.minecells.accessor.PlayerEntityAccessor;
import com.github.mim1q.minecells.entity.damage.MineCellsDamageSource;
import com.github.mim1q.minecells.item.weapon.interfaces.WeaponWithAbility;
import com.github.mim1q.minecells.item.weapon.melee.CustomMeleeWeapon;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.ParticleUtils;
import com.github.mim1q.minecells.valuecalculators.ModValueCalculators;
import dev.mim1q.gimm1q.valuecalculators.ValueCalculator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class HattorisKatanaItem extends CustomMeleeWeapon implements WeaponWithAbility {
  private static final ValueCalculator ABILITY_DAMAGE_CALCULATOR = ModValueCalculators.of("melee/hattoris_katana", "ability_damage", 0.0);
  private static final ValueCalculator ABILITY_COOLDOWN_CALCULATOR = ModValueCalculators.of("melee/hattoris_katana", "ability_cooldown", 0.0);

  public HattorisKatanaItem(Properties settings) {
    super("hattoris_katana", settings);
  }

  @Override
  public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
    if (world.isClientSide()) {
      ParticleUtils.addAura(world, user.position().add(0.0D, 1.0D, 0.0D), ParticleTypes.END_ROD, 1, 3.0D, -0.2D);
    }
  }

  @Override
  public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
    if (user.isAlwaysTicking()) {
      Player player = (Player) user;
      player.getCooldowns().addCooldown(this, 20);
    }
  }

  @Override
  public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
    if (user.isAlwaysTicking()) {
      Player player = (Player) user;
      player.getCooldowns().addCooldown(this, getAbilityCooldown(stack, user));

      Vec3 start = player.position().add(0.0D, 0.25D, 0.0D);
      Vec3 direction = player.getViewVector(0.0F).multiply(1.0D, 0.0D, 1.0D).normalize();

      Vec3 hitPos = getHitPos(player, start, direction, 10.0D).subtract(direction.scale(0.5D));
      this.damageEntities(world, stack, player, start, hitPos);
      if (world.isClientSide()) {
        spawnTrailParticles(world, start, hitPos);
      } else {
        stack.hurtAndBreak(1, player, user.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        player.randomTeleport(hitPos.x, hitPos.y, hitPos.z, false);
        ((PlayerEntityAccessor) player).setInvincibilityFrames(10);
      }
      user.playSound(MineCellsSounds.KATANA_RELEASE, 2.0F, 1.0F);
    }
    return super.finishUsingItem(stack, world, user);
  }

  private void spawnTrailParticles(Level world, Vec3 start, Vec3 hitPos) {
    List<Vec3> increments = getIncrements(start, hitPos, 20);
    for (Vec3 increment : increments) {
      ParticleUtils.addAura(world, increment, ParticleTypes.END_ROD, 2, 3.0D, -0.1D);
      float speed = (float) (increment.distanceTo(hitPos) / 200.0F);
      ParticleUtils.addAura(world, increment, ParticleTypes.CAMPFIRE_COSY_SMOKE, 3, 0.5D, speed);
    }
    ParticleUtils.addParticle(world, ParticleTypes.FLASH, start.add(0.0D, 1.0D, 0.0D), Vec3.ZERO);
    ParticleUtils.addParticle(world, ParticleTypes.FLASH, hitPos.add(0.0D, 1.0D, 0.0D), Vec3.ZERO);
  }

  private Vec3 getHitPos(Player player, Vec3 start, Vec3 direction, double distance) {
    Vec3 end = start.add(direction.scale(distance));
    HitResult hit1 = player.level().clip(new ClipContext(
      start,
      end,
      ClipContext.Block.COLLIDER,
      ClipContext.Fluid.NONE,
      player
    ));

    HitResult hit2 = player.level().clip(new ClipContext(
      start.add(0.0D, 1.0D, 0.0D),
      end.add(0.0D, 1.0D, 0.0D),
      ClipContext.Block.COLLIDER,
      ClipContext.Fluid.NONE,
      player
    ));

    return hit1.distanceTo(player) < hit2.distanceTo(player)
      ? hit1.getLocation().multiply(1.0D, 0.0D, 1.0D).add(0.0D, player.getY(), 0.0D)
      : hit2.getLocation().multiply(1.0D, 0.0D, 1.0D).add(0.0D, player.getY(), 0.0D);
  }

  private List<Vec3> getIncrements(Vec3 start, Vec3 end, int count) {
    List<Vec3> result = new ArrayList<>();
    Vec3 diff = end.subtract(start);
    for (int i = 0; i <= count; i++) {
      result.add(start.add(diff.scale(i / (double) count)));
    }
    return result;
  }

  private void damageEntities(Level world, ItemStack stack, Player user, Vec3 start, Vec3 end) {
    List<LivingEntity> entities = new ArrayList<>();
    List<Vec3> increments = getIncrements(start, end, 10);
    for (Vec3 pos : increments) {
      world.getEntities(user, AABB.ofSize(pos, 1.5D, 1.5D, 1.5D)).forEach(entity -> {
        if (entity instanceof LivingEntity living && !entities.contains(entity)) {
          entity.hurt(MineCellsDamageSource.KATANA.get(world, user), getAbilityDamage(stack, user, living));
          Vec3 direction = pos.subtract(entity.position()).normalize();
          ((LivingEntity) entity).knockback(0.5F, direction.x(), direction.z());
          entities.add((LivingEntity) entity);
        }
      });
    }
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
    user.playSound(MineCellsSounds.KATANA_CHARGE, 1.0F, 1.0F);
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

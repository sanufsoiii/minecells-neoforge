package com.github.mim1q.minecells.item.weapon;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.item.weapon.interfaces.WeaponWithAbility;
import com.github.mim1q.minecells.item.weapon.melee.CustomMeleeWeapon;
import com.github.mim1q.minecells.network.ServerPacketHandler;
import com.github.mim1q.minecells.network.c2s.UseTentacleWeaponC2SPacket;
import com.github.mim1q.minecells.registry.MineCellsEntities;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.valuecalculators.ModValueCalculators;
import dev.mim1q.gimm1q.valuecalculators.ValueCalculator;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class TentacleItem extends CustomMeleeWeapon implements WeaponWithAbility {
  public HitResult hitResult = null;

  public static final ValueCalculator ABILITY_DAMAGE_CALCULATOR = ModValueCalculators.of("melee/conjunctivius_tentacle", "ability_damage", 0.0);
  private static final ValueCalculator ABILITY_COOLDOWN_CALCULATOR = ModValueCalculators.of("melee/conjunctivius_tentacle", "ability_cooldown", 0.0);

  public TentacleItem(Properties settings) {
    super("conjunctivius_tentacle", settings);
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
    if (world.isClientSide && hand == InteractionHand.MAIN_HAND) {
      if (this.hitResult != null && this.hitResult.getType() != HitResult.Type.MISS) {
        var pos = this.hitResult.getLocation();

        if (this.hitResult.getType() == HitResult.Type.ENTITY) {
          var targetEntity = ((EntityHitResult) this.hitResult).getEntity();
          pos = targetEntity.position().add(0.0D, targetEntity.getBbHeight() / 2.0D, 0.0D);
        }

        if (this.hitResult.getType() == HitResult.Type.BLOCK) {
          pos = ((BlockHitResult) hitResult).getBlockPos().getCenter();
        }

        world.playLocalSound(user.getX(), user.getY(), user.getZ(), MineCellsSounds.TENTACLE_CHARGE, user.getSoundSource(), 1.0F, 1.0F, false);

        var cooldown = getAbilityCooldown(user.getItemInHand(hand), user);

        if (user instanceof ServerPlayer serverPlayer) {
          serverPlayer.getCooldowns().addCooldown(this, cooldown);
        }

        ServerPacketHandler.CHANNEL.clientHandle().send(new UseTentacleWeaponC2SPacket(pos));

        return InteractionResultHolder.success(user.getItemInHand(hand));
      }
    }
    return super.use(world, user, hand);
  }

  @Override
  public boolean canCrit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
    return attacker.getPassengers().stream().anyMatch(it -> it.getType() == MineCellsEntities.TENTACLE_WEAPON);
  }

  @Override
  public ValueCalculator getAbilityDamageCalculator() {
    return ABILITY_DAMAGE_CALCULATOR;
  }

  @Override
  public ValueCalculator getAbilityCooldownCalculator() {
    return ABILITY_COOLDOWN_CALCULATOR;
  }

  @Override
  public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
    if (entity instanceof Player player) {
      if (!player.isLocalPlayer() || player.getCooldowns().isOnCooldown(this)) {
        return;
      }
    } else {
      return;
    }

    var maxDistance = MineCells.COMMON_CONFIG.baseTentacleMaxDistance();
    var minDistance = 3;
    var targetPos = entity.getEyePosition().add(entity.getViewVector(0.5F).scale(maxDistance));
    var entityRaycast = ProjectileUtil.getEntityHitResult(
      entity,
      entity.getEyePosition(),
      targetPos,
      AABB.ofSize(entity.getEyePosition(), maxDistance * 2, maxDistance * 2, maxDistance * 2),
      Objects::nonNull,
      maxDistance * maxDistance
    );
    if (
      entityRaycast != null
        && entityRaycast.getType() != HitResult.Type.MISS
        && entityRaycast.getLocation().distanceToSqr(entity.getEyePosition()) >= minDistance * minDistance
    ) {
      this.hitResult = entityRaycast;
      return;
    }
    this.hitResult = world.clip(new ClipContext(
      entity.getEyePosition(),
      targetPos,
      ClipContext.Block.COLLIDER,
      ClipContext.Fluid.NONE,
      entity
    ));

    if (
      this.hitResult != null
        && BlockPos.containing(this.hitResult.getLocation()).distToCenterSqr(entity.position()) <= minDistance * minDistance
    ) {
      this.hitResult = null;
    }
  }
}

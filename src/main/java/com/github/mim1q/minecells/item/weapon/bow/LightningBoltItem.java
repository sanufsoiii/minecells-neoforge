package com.github.mim1q.minecells.item.weapon.bow;

import com.github.mim1q.minecells.entity.damage.MineCellsDamageSource;
import com.github.mim1q.minecells.item.weapon.interfaces.CritIndicator;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.registry.MineCellsStatusEffects;
import com.github.mim1q.minecells.util.LegacyUtil;
import com.github.mim1q.minecells.valuecalculators.ModValueCalculators;
import dev.mim1q.gimm1q.screenshake.ScreenShakeUtils;
import dev.mim1q.gimm1q.valuecalculators.ValueCalculator;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorContext;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorParameter;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class LightningBoltItem extends Item implements CritIndicator {
  private static final ValueCalculator ABILITY_DAMAGE_CALCULATOR = ModValueCalculators.of("spells/lightning_bolt", "damage", 0.0);

  private static final int MAX_USE_TIME = 60 * 60 * 20;
  private static final double SELECT_DISTANCE = 6.0;
  private static final double MAX_DISTANCE = 12.0;

  public LightningBoltItem(Properties settings) {
    super(settings);
  }

  @Override
  public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
    if (world.isClientSide || !user.isAlwaysTicking()) return;

    var entity = getTargetedEntity(stack, world);
    if (entity == null) {
      user.releaseUsingItem();
      return;
    }

    var ticks = getUseDuration(stack, user) - remainingUseTicks;

    var intensity = 0;
    if (ticks > 20) intensity = 1;
    if (ticks > 40) intensity = 2;
    if (ticks > 60) intensity = 3;

    var damage = (float) ABILITY_DAMAGE_CALCULATOR.calculate(
      ValueCalculatorContext.create()
        .with(ValueCalculatorParameter.HOLDER, user)
        .with(ValueCalculatorParameter.HOLDER_STACK, stack)
        .with(ValueCalculatorParameter.TARGET, entity)
        .withVariable("INTENSITY", intensity)
    );

    if (ticks % 5 == 0) {
      ScreenShakeUtils.applyShake(
        (ServerPlayer) user,
        0.33f * intensity,
        20,
        "minecells:weapon_lightning_bolt"
      );
    }


    if (ticks % 10 == 0) {
      if (ticks > 40) {
        world.playSound(
          null,
          user.blockPosition(),
          MineCellsSounds.CRIT,
          user.getSoundSource(),
          0.4f,
          1.0f
        );
      }
      stack.hurtAndBreak(1, user, user.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);

      entity.hurt(
        MineCellsDamageSource.ELECTRICITY.get(world, user),
        damage
      );

      if (intensity > 0) {
        entity.addEffect(
          new MobEffectInstance(
            MineCellsStatusEffects.ELECTRIFIED,
            20 + 20 * intensity,
            intensity,
            false,
            false,
            true
          )
        );
      }

      if (ticks > 60) {
        user.hurt(
          world.damageSources().magic(),
          1.0f
        );
      }

      world.playSound(
        null,
        user.blockPosition(),
        MineCellsSounds.SHOCKER_RELEASE,
        user.getSoundSource(),
        0.2f,
        1.0f
      );
    }

    if (ticks % 3 == 0) {

      var color = getLightningColor(ticks);

      var userPos = user.position().add(0, user.getBbHeight() / 2.0, 0);
      var direction = entity.position().add(0, entity.getBbHeight() / 2.0, 0).subtract(userPos);
      ((ServerLevel) world).sendParticles(
        MineCellsParticles.ELECTRICITY.get(direction, (int) direction.length(), color, 1.0f),
        userPos.x(),
        userPos.y(),
        userPos.z(),
        1,
        0.0,
        0.0,
        0.0,
        0.0
      );
    }
  }

  @Override
  public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
    super.releaseUsing(stack, world, user, remainingUseTicks);
    if (world.isClientSide) return;

    setTargetedEntity(stack, null);
    ((Player) user).getCooldowns().addCooldown(this, 20);
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
    if (getTargetedEntity(user.getItemInHand(hand), world) == null) {
      return InteractionResultHolder.fail(user.getItemInHand(hand));
    }

    return ItemUtils.startUsingInstantly(world, user, hand);
  }

  @Override
  public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
    super.inventoryTick(stack, world, entity, slot, selected);

    if (world.isClientSide || !entity.isAlwaysTicking()) return;

    var player = (Player) entity;

    if (!selected || player.getCooldowns().isOnCooldown(this)) {
      setTargetedEntity(stack, null);
      return;
    }
    var startPos = entity.position().add(0, entity.getBbHeight() / 2.0, 0);
    var direction = entity.getLookAngle();
    var length = SELECT_DISTANCE;
    var endPos = startPos.add(direction.scale(length));

    var blockRaycast = world.clip(new ClipContext(
      startPos,
      endPos,
      ClipContext.Block.COLLIDER,
      ClipContext.Fluid.NONE,
      entity
    ));

    if (blockRaycast.getType() != Type.MISS) {
      length = blockRaycast.getLocation().distanceTo(startPos);
    }

    LivingEntity selectedEntity = null;
    for (var delta = 1.0; delta <= length; delta += 0.5) {
      var pos = startPos.add(direction.scale(delta));
      var box = AABB.ofSize(pos, 1.0, 1.0, 1.0);
      var entities = world.getEntitiesOfClass(LivingEntity.class, box, it -> it != entity);
      if (!entities.isEmpty()) {
        selectedEntity = entities.get(0);
        break;
      }
    }

    if (selectedEntity == null) {
      var currentTarget = getTargetedEntity(stack, world);
      if (currentTarget == null) return;

      if (!player.isUsingItem() || currentTarget.distanceTo(player) > MAX_DISTANCE) {
        setTargetedEntity(stack, null);
      }
      return;
    }

    setTargetedEntity(stack, selectedEntity);
  }

  @Override
  public UseAnim getUseAnimation(ItemStack stack) {
    return UseAnim.BOW;
  }

  @Override
  public int getUseDuration(ItemStack stack, LivingEntity user) {
    return MAX_USE_TIME;
  }

  private static void setTargetedEntity(ItemStack stack, @Nullable LivingEntity entity) {
    LegacyUtil.getOrCreateNbt(stack).putInt("targetId", entity == null ? -1 : entity.getId());
  }

  public static LivingEntity getTargetedEntity(ItemStack stack, Level world) {
    var id = LegacyUtil.getOrCreateNbt(stack).getInt("targetId");
    return id == -1
      ? null
      : (LivingEntity) world.getEntity(LegacyUtil.getOrCreateNbt(stack).getInt("targetId"));
  }

  // Fabric: allowComponentsUpdateAnimation(...) -> false (no re-equip animation when only the components change)
  @Override
  public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
    if (!slotChanged && ItemStack.isSameItem(oldStack, newStack)) {
      return false;
    }
    return super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged);
  }

  public static int getLightningColor(int ticks) {
    if (ticks > 60) return 0xff998c;
    if (ticks > 40) return 0xffc8a7;
    if (ticks > 20) return 0xf5ffbb;
    return 0xbec7ff;
  }

  @Override
  public boolean shouldShowCritIndicator(@Nullable Player player, @Nullable LivingEntity target, ItemStack stack) {
    return player != null && player.getTicksUsingItem() > 40;
  }
}

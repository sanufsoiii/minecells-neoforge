package com.github.mim1q.minecells.mixin.shield;

import com.github.mim1q.minecells.item.weapon.shield.CustomShieldItem;
import com.github.mim1q.minecells.item.weapon.shield.CustomShieldType;
import com.github.mim1q.minecells.item.weapon.shield.CustomShieldType.DamageContext;
import com.github.mim1q.minecells.item.weapon.shield.CustomShieldType.MeleeDamageContext;
import com.github.mim1q.minecells.item.weapon.shield.CustomShieldType.RangedDamageContext;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import dev.mim1q.gimm1q.screenshake.ScreenShakeUtils;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorContext;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorParameter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@Mixin(Player.class)
public abstract class ShieldPlayerEntityMixin extends LivingEntity {
  @Shadow public abstract boolean hurt(DamageSource source, float amount);
  @Shadow public abstract void playSound(SoundEvent sound, float volume, float pitch);
  @Unique private boolean minecells$shieldBlocking = false;
  @Unique private int minecells$lastBlockedTime = 0;
  @Unique private LivingEntity minecells$lastBlockedEntity = null;

  private ShieldPlayerEntityMixin(EntityType<? extends LivingEntity> entityType, Level world) {
    super(entityType, world);
  }

  @Inject(
    method = "hurt",
    at = @At("HEAD"),
    cancellable = true
  )
  private void minecells$onDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
    if (minecells$lastBlockedEntity == source.getEntity() && tickCount - minecells$lastBlockedTime < 10) {
      cir.setReturnValue(false);
      return;
    }

    if (minecells$shieldBlocking) {
      minecells$shieldBlocking = false;
      return;
    }

    var activeItem = getUseItem();
    if (activeItem.getItem() instanceof CustomShieldItem shield) {
      var ctx = ValueCalculatorContext.create()
        .with(ValueCalculatorParameter.HOLDER, getThis())
        .with(ValueCalculatorParameter.HOLDER_STACK, activeItem);

      if (source.getEntity() instanceof LivingEntity attacker) {
        ctx.with(ValueCalculatorParameter.TARGET, attacker);
      }

      var angleDifference = CustomShieldItem.getAngleDifference(getThis(), source);
      var parryTime = shield.shieldType.getParryTime();
      var damageContext = new DamageContext(source, getThis(), amount);
      var isParry = this.getTicksUsingItem() <= parryTime;
      var maxAngle = isParry ? shield.shieldType.getParryAngle() : shield.shieldType.getBlockAngle();

      if (angleDifference == null || angleDifference > maxAngle) return;

      level().playSound(null, getX(), getY(), getZ(), SoundEvents.SHIELD_BLOCK, getSoundSource(), 1f, 1f);
      activeItem.hurtAndBreak(1, getThis(), this.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);

      if (isParry) {
        applyShieldEffects(
          shield.shieldType,
          damageContext,
          shield.shieldType::onParry,
          shield.shieldType::onMeleeParry,
          shield.shieldType::onRangedParry,
          true,
          ctx
        );
        level().playSound(null, getX(), getY(), getZ(), MineCellsSounds.CRIT, getSoundSource(), 1f, 1f);
        CustomShieldItem.setParried(activeItem, true);

        cir.setReturnValue(false);
      } else {

        minecells$shieldBlocking = true;

        var reduction = shield.shieldType.getBlockDamageReduction(ctx);
        var result = hurt(source, amount * (1f - reduction));

        applyShieldEffects(
          shield.shieldType,
          damageContext,
          shield.shieldType::onBlock,
          shield.shieldType::onMeleeBlock,
          shield.shieldType::onRangedBlock,
          false,
          ctx
        );

        cir.setReturnValue(result);
      }
    }
  }

  @Unique
  private void applyShieldEffects(
    CustomShieldType shieldType,
    DamageContext context,
    Consumer<DamageContext> baseEffect,
    Consumer<MeleeDamageContext> meleeEffect,
    Consumer<RangedDamageContext> rangedEffect,
    boolean isParry,
    ValueCalculatorContext ctx
  ) {
    this.minecells$lastBlockedTime = tickCount;
    this.minecells$lastBlockedEntity = context.source().getDirectEntity() instanceof LivingEntity entity ? entity : null;

    if (level().isClientSide) return;
    baseEffect.accept(context);
    var source = context.source();

    var particle = shieldType.getParticle();

    if (particle != null) {
      var world = (ServerLevel) level();
      var particlePos = position()
        .add(0, getBbHeight() / 2.0, 0)
        .add(getLookAngle()
          .normalize()
          .scale(0.5)
        );

      world.sendParticles(
        shieldType.getParticle(),
        particlePos.x(),
        particlePos.y(),
        particlePos.z(),
        isParry ? 10 : 3,
        0.2,
        0.2,
        0.2,
        0.1
      );
    }

    var shakeModifier = isParry ? "minecells:shield_parry" : "minecells:shield_block";
    ScreenShakeUtils.applyShake(
      (ServerPlayer) getThis(),
      1.0f,
      20,
      shakeModifier
    );

    var attacker = source.getEntity();
    if (attacker instanceof LivingEntity livingAttacker) {
      var sourceEntity = source.getDirectEntity();
      if (sourceEntity instanceof Projectile projectile) {
        rangedEffect.accept(context.toRanged(livingAttacker, projectile));
      } else {
        if (isParry) {
          livingAttacker.setDeltaMovement(Vec3.ZERO);
          livingAttacker.knockback(1, livingAttacker.getX() - getX(), livingAttacker.getZ() - getZ());
          livingAttacker.hurt(level().damageSources().playerAttack(getThis()), shieldType.getParryDamage(ctx));
        }
        meleeEffect.accept(context.toMelee(livingAttacker));
      }
    }
  }

  @Unique
  private Player getThis() {
    return (Player) (Object) this;
  }
}

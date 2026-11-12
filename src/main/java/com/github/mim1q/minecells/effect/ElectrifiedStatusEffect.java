package com.github.mim1q.minecells.effect;

import com.github.mim1q.minecells.entity.damage.MineCellsDamageSource;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.registry.MineCellsStatusEffects;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ElectrifiedStatusEffect extends MobEffect {
  public ElectrifiedStatusEffect() {
    super(MobEffectCategory.HARMFUL, 0xCCF4FF);
  }

  @Override
  public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
    return true;
  }

  @Override
  public boolean applyEffectTick(LivingEntity entity, int amplifier) {
    if (entity.isDeadOrDying() || entity.level().isClientSide) return false;

    var damage = 1.0F;
    var interval = 15;
    if (entity.isInWaterOrBubble()) {
      damage *= 1.25F;
      interval = 10;
    }

    if (entity.tickCount % interval != 0) return false;

    entity.hurt(MineCellsDamageSource.ELECTRICITY.get(entity.level()), damage);
    entity.level().playSound(null, entity.blockPosition(), MineCellsSounds.SHOCK, SoundSource.NEUTRAL, 0.5F, 0.8F + entity.getRandom().nextFloat() * 0.4F);

    var particleSize = 0.3f + entity.getBbWidth() * 0.15f;
    if (entity.level() instanceof ServerLevel serverWorld) {

      for (int i = 0; i < 5; ++i) {
        serverWorld.sendParticles(
          MineCellsParticles.ELECTRICITY.get(Vec3.ZERO.offsetRandom(entity.getRandom(), 1.0f), 2, 0xFFFFFF, particleSize),
          entity.getX(),
          entity.getY() + entity.getBbHeight() / 2.0D,
          entity.getZ(),
          1,
          entity.getBbWidth() / 4.0,
          entity.getBbHeight() / 4.0,
          entity.getBbWidth() / 4.0,
          0.0D
        );
      }
    }

    return true;
  }

  @Override
  public void onEffectStarted(LivingEntity entity, int amplifier) {
    if ((amplifier == 1 && entity.isInWaterOrBubble()) || amplifier >= 2) {

      var entities = entity.level().getEntities(
        entity,
        AABB.ofSize(entity.position(), 10.0, 10.0, 10.0),
        e -> e instanceof LivingEntity && !e.isAlwaysTicking()
      );

      var effect = new MobEffectInstance(
        MineCellsStatusEffects.ELECTRIFIED,
        20 * 3 + 1,
        amplifier - 1,
        false,
        false,
        true
      );

      for (Entity e : entities) {
        if (
          e instanceof LivingEntity livingEntity
            && (e.distanceTo(entity) <= 3.0D)
            && e.level() instanceof ServerLevel serverWorld
        ) {

          var currentEffect = livingEntity.getEffect(MineCellsStatusEffects.ELECTRIFIED);
          if (currentEffect == null) {
            livingEntity.addEffect(effect);
          } else {
            currentEffect.update(effect);
          }

          var particlePos = entity.position().add(0, entity.getBbHeight() / 2.0D, 0);
          var targetPos = e.position().add(0, e.getBbHeight() / 2.0D, 0);
          var direction = targetPos.subtract(particlePos);
          var length = (int) (particlePos.distanceTo(targetPos) * 2);

          serverWorld.sendParticles(
            MineCellsParticles.ELECTRICITY.get(direction, length, 0xBBEEFF, 0.5F),
            particlePos.x(),
            particlePos.y(),
            particlePos.z(),
            1,
            0.0D,
            0.0D,
            0.0D,
            0.0D
          );
        }
      }
    }
  }
}

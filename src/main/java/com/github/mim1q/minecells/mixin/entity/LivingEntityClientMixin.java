package com.github.mim1q.minecells.mixin.entity;

import com.github.mim1q.minecells.accessor.LivingEntityAccessor;
import com.github.mim1q.minecells.effect.MineCellsEffectFlags;
import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityClientMixin extends Entity {

  protected LivingEntityClientMixin(EntityType<? extends LivingEntity> entityType, Level world) {
    super(entityType, world);
  }

  @Inject(method = "tick", at = @At("HEAD"))
  private void minecells$spawnEffectParticles(CallbackInfo ci) {
    if (!level().isClientSide || this.getRandom().nextFloat() < 0.2F) {
      return;
    }
    LivingEntityAccessor accessor = ((LivingEntityAccessor) this);
    ParticleOptions particle = null;

    if (accessor.getMineCellsFlag(MineCellsEffectFlags.FROZEN)) {
      particle = ParticleTypes.SNOWFLAKE;
    }

    if (particle != null) {
      ParticleUtils.addInBox(
        level(),
        particle,
        this.getBoundingBox().inflate(0.1D),
        1,
        new Vec3(0.001D, 0.001D, 0.001D)
      );
    }
  }
}

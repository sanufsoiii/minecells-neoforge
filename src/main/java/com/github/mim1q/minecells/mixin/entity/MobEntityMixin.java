package com.github.mim1q.minecells.mixin.entity;

import com.github.mim1q.minecells.accessor.LivingEntityAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobEntityMixin extends Entity {
  public MobEntityMixin(EntityType<?> type, Level world) {
    super(type, world);
  }

  @Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
  private void minecells$cancelTickNewAi(CallbackInfo ci) {
    if (((LivingEntityAccessor)this).shouldActFrozen()) {
      ci.cancel();
    }
  }

  @Inject(method = "getHeadRotSpeed", at = @At("RETURN"), cancellable = true)
  private void minecells$getMaxLookYawChange(CallbackInfoReturnable<Integer> cir) {
    if (((LivingEntityAccessor)this).shouldActFrozen()) {
      cir.setReturnValue(0);
    }
  }

  @Inject(method = "getMaxHeadXRot", at = @At("RETURN"), cancellable = true)
  private void minecells$getMaxLookPitchChange(CallbackInfoReturnable<Integer> cir) {
    if (((LivingEntityAccessor)this).shouldActFrozen()) {
      cir.setReturnValue(0);
    }
  }
}

package com.github.mim1q.minecells.mixin.client;

import com.github.mim1q.minecells.entity.nonliving.ElevatorEntity;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class BipedEntityModelMixin<T extends LivingEntity> extends AgeableListModel<T> {
  @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
  public void setAngles(T livingEntity, float f, float g, float h, float i, float j, CallbackInfo ci) {
    if (livingEntity.getVehicle() instanceof ElevatorEntity) {
      this.riding = false;
    }
  }

}

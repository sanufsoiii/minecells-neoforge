package com.github.mim1q.minecells.mixin.compat.firstperson;

import com.github.mim1q.minecells.entity.nonliving.ElevatorEntity;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SuppressWarnings("UnresolvedMixinReference")
@Pseudo
@Mixin(targets = "dev.tr7zw.firstperson.modsupport.PlayerAnimatorSupport")
public class PlayerAnimatorSupportMixin {
  @Inject(
    method = "applyOffset(Lnet/minecraft/client/player/AbstractClientPlayer;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;",
    at = @At("HEAD"),
    cancellable = true
  )
  void applyOffset(AbstractClientPlayer player, float delta, Vec3 original, Vec3 current, CallbackInfoReturnable<Vec3> cir) {
    if (player.isPassenger() && player.getVehicle() instanceof ElevatorEntity) {
      float bodyYaw = Mth.rotLerp(delta, player.yBodyRotO, player.yBodyRot);
      float yaw = (90.0F - bodyYaw) * Mth.DEG_TO_RAD;
      float x = Mth.cos(yaw) * 0.25F;
      float z = Mth.sin(yaw) * 0.25F;
      cir.setReturnValue(original.add(x, 0.0D, -z));
    }
  }
}

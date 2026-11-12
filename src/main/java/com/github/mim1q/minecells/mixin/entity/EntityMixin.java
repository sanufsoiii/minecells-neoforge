package com.github.mim1q.minecells.mixin.entity;

import com.github.mim1q.minecells.accessor.EntityAccessor;
import com.github.mim1q.minecells.entity.nonliving.TentacleWeaponEntity;
import com.github.mim1q.minecells.util.MathUtils;
import net.minecraft.commands.CommandSource;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin implements EntityAccessor, Nameable, EntityAccess, CommandSource {
  @Shadow public abstract Vec3 position();
  @Shadow public abstract float getVisualRotationYInDegrees();
  @Shadow public abstract boolean isAlwaysTicking();

  @Accessor("dimensions")
  public abstract void setDimensions(EntityDimensions dimensions);

  @Inject(method = "positionRider(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity$MoveFunction;)V", at = @At("HEAD"), cancellable = true)
  @SuppressWarnings("ConstantConditions")
  private void updatePassengerPosition(Entity passenger, Entity.MoveFunction positionUpdater, CallbackInfo ci) {
    if (passenger instanceof TentacleWeaponEntity && this.isAlwaysTicking()) {
      double zOffset = ((Player) (Object) this).getMainArm() == HumanoidArm.RIGHT ? -0.35D : 0.35D;
      Vec3 pos = this.position();
      float yaw = this.getVisualRotationYInDegrees();
      Vec3 offset = MathUtils.vectorRotateY(new Vec3(0.0D, 1.0D, zOffset), MathUtils.radians(yaw));
      positionUpdater.accept(passenger, pos.x + offset.x, pos.y + offset.y, pos.z + offset.z);
      ci.cancel();
    }
  }
}

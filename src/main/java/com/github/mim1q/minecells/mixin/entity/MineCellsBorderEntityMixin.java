package com.github.mim1q.minecells.mixin.entity;

import com.github.mim1q.minecells.accessor.MineCellsBorderEntity;
import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.util.MathUtils;
import net.minecraft.commands.CommandSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.entity.EntityAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class MineCellsBorderEntityMixin implements Nameable, EntityAccess, CommandSource, MineCellsBorderEntity {
  @Shadow public int tickCount;
  @Shadow public abstract BlockPos blockPosition();
  @Shadow private Level level;
  @Shadow public abstract void stopRiding();

  @Unique
  private final WorldBorder minecellsBorder = new WorldBorder();

  @Override
  public WorldBorder getMineCellsBorder() {
    return minecellsBorder;
  }

  @Inject(method = "tick", at = @At("HEAD"))
  public void minecells$updateBorderOnTick(CallbackInfo ci) {
    if (MineCellsDimension.isMineCellsDimension(level)) {
      if (tickCount % 20 == 0) {
        var pos = MathUtils.getClosestMultiplePosition(blockPosition(), 1024);
        minecellsBorder.setCenter(pos.getX() + 0.5D, pos.getZ() + 0.5D);
        minecellsBorder.setSize(1023);
      }
      if (minecellsBorder.getDistanceToBorder((Entity)(Object)this) <= 2.0) {
        stopRiding();
      }
    }
  }

  @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
  public void minecells$cancelStartRiding(Entity entity, CallbackInfoReturnable<Boolean> cir) {
    if (minecellsBorder.getDistanceToBorder(entity) < 2.0D) {
      cir.setReturnValue(false);
    }
  }
}

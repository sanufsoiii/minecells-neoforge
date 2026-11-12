package com.github.mim1q.minecells.mixin.compat.lithium;

import com.github.mim1q.minecells.accessor.MineCellsBorderEntity;
import com.github.mim1q.minecells.dimension.MineCellsDimension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

@SuppressWarnings("UnresolvedMixinReference")
@Pseudo
@Mixin(targets = "me.jellysquid.mods.lithium.common.entity.LithiumEntityCollisions")
public abstract class LithiumEntityCollisionsMixin {
  @Inject(
    method = "getEntityWorldBorderCollisions(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Z)Ljava/util/List;",
    at = @At("TAIL"),
    cancellable = true
  )
  private static void minecells$injectGetEntityWorldBorderCollisions(
    Level world,
    Entity entity,
    AABB box,
    boolean includeWorldBorder,
    CallbackInfoReturnable<List<VoxelShape>> cir
  ) {
    if (entity != null && MineCellsDimension.isMineCellsDimension(world)) {
      var border = ((MineCellsBorderEntity) entity).getMineCellsBorder();
      var shape = Shapes.box(
        border.getMinX(), Double.NEGATIVE_INFINITY, border.getMinZ(),
        border.getMaxX(), Double.POSITIVE_INFINITY, border.getMaxZ()
      );
      var result = new ArrayList<>(cir.getReturnValue());
      result.add(Shapes.join(Shapes.INFINITY, shape, BooleanOp.ONLY_FIRST));
      cir.setReturnValue(result);
    }
  }
}

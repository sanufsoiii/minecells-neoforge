package com.github.mim1q.minecells.mixin.entity;

import com.github.mim1q.minecells.accessor.MineCellsBorderEntity;
import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

@Mixin(Entity.class)
public abstract class BorderEntityCollisionMixin {

  @Inject(
    method = "collectColliders",
    at = @At("TAIL"),
    require = 0,
    cancellable = true
  )
  private static void minecells$modifyWorldBorderWhenAdjustingMovement(
    Entity entity, Level world, List<VoxelShape> regularCollisions, AABB movingEntityBoundingBox, CallbackInfoReturnable<List<VoxelShape>> cir, @Local(ordinal = 0) ImmutableList.Builder<VoxelShape> builder
  ) {
    if (entity != null && MineCellsDimension.isMineCellsDimension(world)) {
      var border = ((MineCellsBorderEntity) entity).getMineCellsBorder();
      var shape = Shapes.box(
        border.getMinX(), Double.NEGATIVE_INFINITY, border.getMinZ(),
        border.getMaxX(), Double.POSITIVE_INFINITY, border.getMaxZ()
      );
      builder.add(Shapes.join(Shapes.INFINITY, shape, BooleanOp.ONLY_FIRST));
      cir.setReturnValue(builder.build());
    }
  }
}

package com.github.mim1q.minecells.mixin.world;

import com.github.mim1q.minecells.dimension.MineCellsDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public abstract class WorldMixin implements LevelAccessor, AutoCloseable {
  @Inject(method = "updateNeighbourForOutputSignal", at = @At("HEAD"), cancellable = true)
  private void minecells$cancelUpdateComparators(BlockPos pos, Block block, CallbackInfo ci) {
    if (
      MineCellsDimension.isMineCellsDimension((Level)(Object)this)
      && (!this.hasChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ())))
    ) {
      ci.cancel();
    }
  }
}

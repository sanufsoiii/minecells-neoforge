package com.github.mim1q.minecells.mixin.world;

import com.github.mim1q.minecells.world.placement.InsideGridPlacement;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {
  @Inject(
    method = "findNearestMapStructure(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/HolderSet;Lnet/minecraft/core/BlockPos;IZ)Lcom/mojang/datafixers/util/Pair;",
    at = @At("RETURN"),
    cancellable = true)
  private void minecells$injectLocateStructure(ServerLevel world, HolderSet<Structure> structures, BlockPos center, int radius, boolean skipReferencedStructures, CallbackInfoReturnable<@Nullable Pair<BlockPos, Holder<Structure>>> cir) {
    var returnValue = cir.getReturnValue();
    if (returnValue == null) {
      structures.stream().forEach(entry -> {
        var placements = world.getChunkSource().getGeneratorState().getPlacementsForStructure(entry);
        placements.forEach(
          placement -> {
            if (placement instanceof InsideGridPlacement gridPlacement) {
              var closest = gridPlacement.getClosestPosition(new ChunkPos(center), world.getSeed());
              if (closest != null) {
                cir.setReturnValue(Pair.of(closest, entry));
              }
            }
          }
        );
      });
    }
  }
}

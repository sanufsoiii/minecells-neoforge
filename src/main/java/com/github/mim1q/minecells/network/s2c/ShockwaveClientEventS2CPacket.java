package com.github.mim1q.minecells.network.s2c;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

public record ShockwaveClientEventS2CPacket(
  int blockId,
  BlockPos pos,
  boolean end
) {
  public ShockwaveClientEventS2CPacket(Block block, BlockPos postiion, boolean end) {
    this(BuiltInRegistries.BLOCK.getId(block), postiion, end);
  }
}

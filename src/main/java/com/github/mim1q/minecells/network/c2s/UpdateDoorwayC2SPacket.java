package com.github.mim1q.minecells.network.c2s;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public record UpdateDoorwayC2SPacket(
  BlockPos doorwayPos,
  ResourceLocation dimensionId,
  boolean onlyOwnerCanUse
) {
}

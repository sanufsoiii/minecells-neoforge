package com.github.mim1q.minecells.network.s2c;

import net.minecraft.core.BlockPos;

public record OpenDoorwayScreenS2CPacket(
  BlockPos pos,
  BlockPos posOverride
) {
}

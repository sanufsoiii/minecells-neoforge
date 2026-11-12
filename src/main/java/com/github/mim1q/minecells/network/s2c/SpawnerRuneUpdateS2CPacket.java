package com.github.mim1q.minecells.network.s2c;

import net.minecraft.core.BlockPos;

public record SpawnerRuneUpdateS2CPacket(
  BlockPos pos,
  long lastActivationTime,
  float cooldown
) {
}

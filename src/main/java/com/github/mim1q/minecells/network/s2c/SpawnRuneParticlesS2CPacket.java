package com.github.mim1q.minecells.network.s2c;

import net.minecraft.world.phys.AABB;

public record SpawnRuneParticlesS2CPacket(
  double minX, double minY, double minZ, double maxX, double maxY, double maxZ
) {
  public SpawnRuneParticlesS2CPacket(AABB box) {
    this(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
  }
}

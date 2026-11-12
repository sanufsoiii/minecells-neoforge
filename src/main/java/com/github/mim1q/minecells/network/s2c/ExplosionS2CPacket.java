package com.github.mim1q.minecells.network.s2c;

import net.minecraft.world.phys.Vec3;

public record ExplosionS2CPacket(
  Vec3 pos,
  float radius
) {
}

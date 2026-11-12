package com.github.mim1q.minecells.network.s2c;

import net.minecraft.world.phys.Vec3;

public record ConnectS2CPacket(
  Vec3 pos0,
  Vec3 pos1
) {
}

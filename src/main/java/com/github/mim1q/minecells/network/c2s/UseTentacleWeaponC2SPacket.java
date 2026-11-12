package com.github.mim1q.minecells.network.c2s;

import net.minecraft.world.phys.Vec3;

public record UseTentacleWeaponC2SPacket(
  Vec3 targetPos
) {
}

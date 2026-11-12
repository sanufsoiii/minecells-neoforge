package com.github.mim1q.minecells.accessor;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

public interface FallResetEntity {
  void minecells$initDimensionChange(Entity result, ServerLevel destination);
}

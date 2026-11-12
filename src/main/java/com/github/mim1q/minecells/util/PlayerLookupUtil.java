package com.github.mim1q.minecells.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

import java.util.Collection;

/**
 * Same semantics as Fabric API's PlayerLookup#tracking.
 */
public final class PlayerLookupUtil {
  private PlayerLookupUtil() {
  }

  /** Players tracking the entity (the entity itself is not included). */
  public static Collection<ServerPlayer> tracking(Entity entity) {
    if (!(entity.level().getChunkSource() instanceof ServerChunkCache chunkCache)) {
      throw new IllegalArgumentException("Only supported on server worlds!");
    }
    return chunkCache.chunkMap.getPlayersWatching(entity);
  }

  /** Players tracking the chunk containing the given block position. */
  public static Collection<ServerPlayer> tracking(ServerLevel world, BlockPos pos) {
    return world.getChunkSource().chunkMap.getPlayers(new ChunkPos(pos), false);
  }
}

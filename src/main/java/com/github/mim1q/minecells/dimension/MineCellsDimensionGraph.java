package com.github.mim1q.minecells.dimension;

import java.util.HashMap;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;

public class MineCellsDimensionGraph {
  private final HashMap<MineCellsDimension, Node> dimensionGraph = new HashMap<>();

  private Node add(MineCellsDimension dimension, Node... upstreamNodes) {
    var node = new Node(dimension, upstreamNodes);
    dimensionGraph.put(dimension, node);
    return node;
  }

  public MineCellsDimensionGraph() {
    var overworld = add(MineCellsDimension.OVERWORLD);
    var prisonersQuarters = add(MineCellsDimension.PRISONERS_QUARTERS,
      overworld
    );
    var promenadeOfTheCondemned = add(MineCellsDimension.PROMENADE_OF_THE_CONDEMNED,
      prisonersQuarters
    );
    var insufferableCrypt = add(MineCellsDimension.INSUFFERABLE_CRYPT,
      prisonersQuarters
    );
    var ramparts = add(MineCellsDimension.RAMPARTS,
      promenadeOfTheCondemned
    );
    var blackBridge = add(MineCellsDimension.BLACK_BRIDGE,
      ramparts
    );
  }

  public boolean canTraverseToOverworld(MineCellsDimension dimension, BiPredicate<MineCellsDimension, MineCellsDimension> predicate) {
    var node = dimensionGraph.get(dimension);
    return node != null && node.canTraverseToOverworld(predicate);
  }

  private record Node(MineCellsDimension dimension, Node... upstreamNodes) {
    public boolean canTraverseToOverworld(BiPredicate<MineCellsDimension, MineCellsDimension> predicate) {
      if (dimension == MineCellsDimension.OVERWORLD) return true;
      for (var upstream : upstreamNodes) {
        if (predicate.test(dimension, upstream.dimension) && upstream.canTraverseToOverworld(predicate)) {
          return true;
        }
      }
      return false;
    }
  }

  public void saveStuckPlayer(ServerPlayer player) {
    if (!MineCellsDimension.isMineCellsDimension(player.level())) {
      return;
    }
    var stuck = false; // todo
    if (stuck) {
      player.server.execute(() -> {
        player.sendSystemMessage(Component.translatable("chat.minecells.stuck_message"));
        var spawnDimension = player.getRespawnDimension();
        var spawnPos = player.getRespawnPosition();
        if (spawnDimension == null || spawnPos == null) {
          spawnDimension = MineCellsDimension.OVERWORLD.key;
          spawnPos = player.level().getSharedSpawnPos();
        }
        player.teleportTo(player.server.getLevel(spawnDimension), spawnPos.getX(), spawnPos.getY(), spawnPos.getZ(), player.getYRot(), player.getXRot());
      });
    }
  }
}

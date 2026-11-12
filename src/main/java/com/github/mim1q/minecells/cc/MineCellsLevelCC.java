package com.github.mim1q.minecells.cc;

import net.minecraft.network.chat.Component;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.util.MathUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.Scoreboard;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.Component;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.scoreboard.ScoreboardComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.scoreboard.ScoreboardComponentInitializer;

import java.util.*;


public class MineCellsLevelCC implements ScoreboardComponentInitializer {
  public static final ComponentKey<PortalsCC> PORTALS = ComponentRegistry.getOrCreate(MineCells.createId("portals"), PortalsCC.class);
  public static final ComponentKey<OverworldEntriesCC> OVERWORLD_ENTRIES = ComponentRegistry.getOrCreate(MineCells.createId("overworld_entries"), OverworldEntriesCC.class);

  @Override
  public void registerScoreboardComponentFactories(ScoreboardComponentFactoryRegistry registry) {
    registry.registerScoreboardComponent(PORTALS, PortalsCC::new);
    registry.registerScoreboardComponent(OVERWORLD_ENTRIES, (sb, sv) -> new OverworldEntriesCC());
  }

  public static class PortalsCC implements AutoSyncedComponent {
    private final ArrayList<PortalData> portals = new ArrayList<>();
    private final HashMap<UUID, List<PortalData>> portalMap = new HashMap<>();
    private final Scoreboard provider;

    public PortalsCC(Scoreboard provider, MinecraftServer server) {
      this.provider = provider;
    }

    @Override
    public void readFromNbt(CompoundTag nbt, @NotNull HolderLookup.Provider registryLookup) {
      portals.clear();
      portalMap.clear();

      var list = nbt.getList("portals", CompoundTag.TAG_COMPOUND);
      for (var compound : list) {
        addPortal(PortalData.fromNbt((CompoundTag) compound));
      }
    }

    @Override
    public void writeToNbt(@NotNull CompoundTag nbt, @NotNull HolderLookup.Provider registryLookup) {
      var list = new ListTag();
      for (var portal : portals) {
        list.add(portal.createNbt());
      }
      nbt.put("portals", list);
    }

    @Override
    public boolean shouldSyncWith(ServerPlayer player) {
      return portalMap.containsKey(player.getUUID());
    }

    @Override
    public void writeSyncPacket(RegistryFriendlyByteBuf buf, ServerPlayer recipient) {
      var list = portalMap.get(recipient.getUUID());
      if (list == null) list = List.of();

      buf.writeVarInt(list.size());
      for (var portal : list) {
        buf.writeNbt(portal.createNbt());
      }
    }

    @Override
    public void applySyncPacket(RegistryFriendlyByteBuf buf) {
      portals.clear();
      portalMap.clear();

      var size = buf.readVarInt();
      for (int i = 0; i < size; i++) {
        var portalNbt = buf.readNbt();
        if (portalNbt == null) continue;
        addPortal(PortalData.fromNbt(portalNbt));
      }
    }

    private Optional<PortalData> createPortalDataForPlayer(ServerPlayer player) {
      var maxPortals = 1;
      var list = portalMap.get(player.getUUID());

      if (list != null && list.size() > maxPortals) {
        return Optional.empty();
      }

      var index = portals.size();
      var pos = MathUtils.getSpiralPosition(index).multiply(1024);
      var portal = new PortalData(player.getUUID(), new BlockPos(pos), EnumSet.noneOf(MineCellsDimension.class));
      addPortal(portal);

      PORTALS.sync(provider);

      return Optional.of(portal);
    }

    private void addPortal(PortalData portal) {
      portals.add(portal);
      portalMap.computeIfAbsent(portal.owner, k -> new ArrayList<>()).add(portal);
    }

    public static List<PortalData> getPortals(ServerPlayer player) {
      return PORTALS.get(player.server.getScoreboard()).portalMap.get(player.getUUID());
    }

    public static boolean createPortal(ServerPlayer player) {
      var component = PORTALS.get(player.server.getScoreboard());
      return component.createPortalDataForPlayer(player).isPresent();
    }

    public static PortalData getOrCreatePortal(ServerPlayer player) {
      var component = PORTALS.get(player.server.getScoreboard());
      var list = component.portalMap.get(player.getUUID());
      if (list == null || list.isEmpty()) {
        return component.createPortalDataForPlayer(player).get();
      }

      return list.get(0);
    }

    public static Optional<PortalData> findDataOfPosition(Level world, BlockPos pos) {
      var centerPos = new BlockPos(MathUtils.getClosestMultiplePosition(pos, 1024));
      return PORTALS.get(world.getScoreboard()).portals.stream().filter(p -> p.runCenter.equals(centerPos)).findFirst();
    }

    public static void visitDimension(ServerLevel world, BlockPos posOverride, MineCellsDimension dimension) {
      var data = findDataOfPosition(world, posOverride);
      data.ifPresent(it -> it.visitedDimensions.add(dimension));

      PORTALS.sync(world.getScoreboard());
    }
  }

  public record PortalData(
    UUID owner, BlockPos runCenter, EnumSet<MineCellsDimension> visitedDimensions
  ) {
    public CompoundTag createNbt() {
      var nbt = new CompoundTag();
      nbt.putString("owner", owner.toString());
      nbt.putLong("run_center", runCenter.asLong());
      var list = new ListTag();
      for (var dimension : visitedDimensions) {
        list.add(StringTag.valueOf(dimension.key.location().toString()));
      }
      nbt.put("visited_dimensions", list);
      return nbt;
    }

    public static PortalData fromNbt(CompoundTag nbt) {
      var set = EnumSet.noneOf(MineCellsDimension.class);
      var dimensions = nbt.getList("visited_dimensions", Tag.TAG_STRING);
      for (var dim : dimensions) {
        set.add(MineCellsDimension.of(ResourceLocation.tryParse(dim.getAsString())));
      }
      return new PortalData(UUID.fromString(nbt.getString("owner")), BlockPos.of(nbt.getLong("run_center")), set);
    }
  }

  public static class OverworldEntriesCC implements Component {
    private final HashMap<UUID, Data> entries = new HashMap<>();

    public static Optional<Data> getPlayerEntrancePoint(ServerPlayer player, BlockPos pos, ServerLevel world) {
      var entries = OVERWORLD_ENTRIES.get(world.getScoreboard());
      var entry = entries.entries.get(player.getUUID());
      if (entry == null || !entry.entrancePos.equals(pos)) return Optional.empty();

      return Optional.of(entry);
    }

    public static void setPlayerEntrancePoint(
      ServerPlayer player,
      BlockPos portalPos,
      BlockPos entrancePos,
      float entranceRot,
      ServerLevel world
    ) {
      var entries = OVERWORLD_ENTRIES.get(world.getScoreboard());
      entries.entries.put(player.getUUID(), new Data(portalPos, entrancePos, entranceRot));
    }

    public static Tuple<BlockPos, Float> getPlayerEntrancePos(
      ServerPlayer player
    ) {
      var world = player.serverLevel();
      var entries = OVERWORLD_ENTRIES.get(world.getScoreboard());

      var entry = entries.entries.get(player.getUUID());
      if (entry != null) {
        return new Tuple<>(entry.posOverride, entry.entranceRotation);
      }

      if (player.getRespawnDimension() == MineCellsDimension.OVERWORLD.key) {
        var spawnPoint = player.getRespawnPosition();
        var spawnRot = player.getRespawnAngle();
        if (spawnPoint != null) return new Tuple<>(spawnPoint, spawnRot);
      }

      return new Tuple<>(world.getServer().overworld().getSharedSpawnPos(), world.getServer().overworld().getSharedSpawnAngle());

    }

    @Override
    public void readFromNbt(CompoundTag tag, @NotNull HolderLookup.Provider registryLookup) {
      entries.clear();
      for (var key : tag.getAllKeys()) {
        var data = tag.getLongArray(key);
        entries.put(
          UUID.fromString(key),
          new Data(
            BlockPos.of(data[0]),
            BlockPos.of(data[1]),
            (float) data[2]
          )
        );
      }
    }

    @Override
    public void writeToNbt(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registryLookup) {
      entries.forEach((k, v) -> {
        tag.putLongArray(k.toString(), new long[]{v.posOverride.asLong(), v.entrancePos.asLong(), (long) v.entranceRotation});
      });
    }

    public record Data(BlockPos posOverride, BlockPos entrancePos, float entranceRotation) {
    }
  }
}

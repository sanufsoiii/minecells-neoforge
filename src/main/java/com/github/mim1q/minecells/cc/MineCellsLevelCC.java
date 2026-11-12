package com.github.mim1q.minecells.cc;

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
import org.jetbrains.annotations.NotNull;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.*;


/**
 * Level-wide Mine Cells data. On Fabric this was two Cardinal Components attached to the scoreboard
 * ({@code minecells:portals}, {@code minecells:overworld_entries}); on NeoForge both are {@link SavedData}
 * stored in the overworld's data storage, with the same NBT layout. The portals component was auto-synced
 * to players owning a portal; that sync is done here with a NeoForge payload.
 */
public class MineCellsLevelCC {
  private static final String PORTALS_DATA_NAME = "minecells_portals";
  private static final String OVERWORLD_ENTRIES_DATA_NAME = "minecells_overworld_entries";

  public static void init(IEventBus modBus) {
    modBus.addListener(RegisterPayloadHandlersEvent.class, event ->
      event.registrar(MineCells.MOD_ID).playToClient(
        SyncPortalsS2CPayload.TYPE,
        SyncPortalsS2CPayload.CODEC,
        (payload, context) -> PortalsCC.applySyncPacket(payload)
      )
    );
    // CCA synced auto-synced components to players when they joined
    NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> {
      if (event.getEntity() instanceof ServerPlayer player) {
        PortalsCC.get(player.server).syncWith(player);
      }
    });
  }

  public record SyncPortalsS2CPayload(List<CompoundTag> portals) implements CustomPacketPayload {
    public static final Type<SyncPortalsS2CPayload> TYPE = new Type<>(MineCells.createId("sync_portals"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncPortalsS2CPayload> CODEC = StreamCodec.composite(
      ByteBufCodecs.COMPOUND_TAG.apply(ByteBufCodecs.list()),
      SyncPortalsS2CPayload::portals,
      SyncPortalsS2CPayload::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
      return TYPE;
    }
  }

  public static class PortalsCC extends SavedData {
    private static final SavedData.Factory<PortalsCC> FACTORY = new SavedData.Factory<>(
      PortalsCC::new,
      (nbt, registryLookup) -> {
        var data = new PortalsCC();
        data.readFromNbt(nbt, registryLookup);
        return data;
      },
      null
    );
    /** Client-side copy, filled by {@link SyncPortalsS2CPayload}. */
    private static PortalsCC clientInstance = new PortalsCC();

    private final ArrayList<PortalData> portals = new ArrayList<>();
    private final HashMap<UUID, List<PortalData>> portalMap = new HashMap<>();
    private MinecraftServer server;

    public PortalsCC() {
    }

    public static PortalsCC get(MinecraftServer server) {
      var data = server.overworld().getDataStorage().computeIfAbsent(FACTORY, PORTALS_DATA_NAME);
      data.server = server;
      return data;
    }

    public static PortalsCC get(Level world) {
      if (world.getServer() != null) {
        return get(world.getServer());
      }
      return clientInstance;
    }

    public void readFromNbt(CompoundTag nbt, @NotNull HolderLookup.Provider registryLookup) {
      portals.clear();
      portalMap.clear();

      var list = nbt.getList("portals", CompoundTag.TAG_COMPOUND);
      for (var compound : list) {
        addPortal(PortalData.fromNbt((CompoundTag) compound));
      }
    }

    public void writeToNbt(@NotNull CompoundTag nbt, @NotNull HolderLookup.Provider registryLookup) {
      var list = new ListTag();
      for (var portal : portals) {
        list.add(portal.createNbt());
      }
      nbt.put("portals", list);
    }

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag nbt, @NotNull HolderLookup.Provider registryLookup) {
      writeToNbt(nbt, registryLookup);
      return nbt;
    }

    public boolean shouldSyncWith(ServerPlayer player) {
      return portalMap.containsKey(player.getUUID());
    }

    private SyncPortalsS2CPayload createSyncPacket(ServerPlayer recipient) {
      var list = portalMap.get(recipient.getUUID());
      if (list == null) list = List.of();
      return new SyncPortalsS2CPayload(list.stream().map(PortalData::createNbt).toList());
    }

    private static void applySyncPacket(SyncPortalsS2CPayload payload) {
      var data = new PortalsCC();
      for (var portalNbt : payload.portals()) {
        if (portalNbt == null) continue;
        data.addPortal(PortalData.fromNbt(portalNbt));
      }
      clientInstance = data;
    }

    private void syncWith(ServerPlayer player) {
      if (shouldSyncWith(player)) {
        PacketDistributor.sendToPlayer(player, createSyncPacket(player));
      }
    }

    /** Fabric: PORTALS.sync(scoreboard) */
    private void sync() {
      if (server == null) return;
      for (var player : server.getPlayerList().getPlayers()) {
        syncWith(player);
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
      setDirty();

      sync();

      return Optional.of(portal);
    }

    private void addPortal(PortalData portal) {
      portals.add(portal);
      portalMap.computeIfAbsent(portal.owner, k -> new ArrayList<>()).add(portal);
    }

    public static List<PortalData> getPortals(ServerPlayer player) {
      return get(player.server).portalMap.get(player.getUUID());
    }

    public static boolean createPortal(ServerPlayer player) {
      var component = get(player.server);
      return component.createPortalDataForPlayer(player).isPresent();
    }

    public static PortalData getOrCreatePortal(ServerPlayer player) {
      var component = get(player.server);
      var list = component.portalMap.get(player.getUUID());
      if (list == null || list.isEmpty()) {
        return component.createPortalDataForPlayer(player).get();
      }

      return list.get(0);
    }

    public static Optional<PortalData> findDataOfPosition(Level world, BlockPos pos) {
      var centerPos = new BlockPos(MathUtils.getClosestMultiplePosition(pos, 1024));
      return get(world).portals.stream().filter(p -> p.runCenter.equals(centerPos)).findFirst();
    }

    public static void visitDimension(ServerLevel world, BlockPos posOverride, MineCellsDimension dimension) {
      var data = findDataOfPosition(world, posOverride);
      data.ifPresent(it -> it.visitedDimensions.add(dimension));
      get(world).setDirty();

      get(world).sync();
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

  public static class OverworldEntriesCC extends SavedData {
    private static final SavedData.Factory<OverworldEntriesCC> FACTORY = new SavedData.Factory<>(
      OverworldEntriesCC::new,
      (nbt, registryLookup) -> {
        var data = new OverworldEntriesCC();
        data.readFromNbt(nbt, registryLookup);
        return data;
      },
      null
    );

    private final HashMap<UUID, Data> entries = new HashMap<>();

    public static OverworldEntriesCC get(MinecraftServer server) {
      return server.overworld().getDataStorage().computeIfAbsent(FACTORY, OVERWORLD_ENTRIES_DATA_NAME);
    }

    public static Optional<Data> getPlayerEntrancePoint(ServerPlayer player, BlockPos pos, ServerLevel world) {
      var entries = get(world.getServer());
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
      var entries = get(world.getServer());
      entries.entries.put(player.getUUID(), new Data(portalPos, entrancePos, entranceRot));
      entries.setDirty();
    }

    public static Tuple<BlockPos, Float> getPlayerEntrancePos(
      ServerPlayer player
    ) {
      var world = player.serverLevel();
      var entries = get(world.getServer());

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

    public void writeToNbt(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registryLookup) {
      entries.forEach((k, v) -> {
        tag.putLongArray(k.toString(), new long[]{v.posOverride.asLong(), v.entrancePos.asLong(), (long) v.entranceRotation});
      });
    }

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registryLookup) {
      writeToNbt(tag, registryLookup);
      return tag;
    }

    public record Data(BlockPos posOverride, BlockPos entrancePos, float entranceRotation) {
    }
  }
}

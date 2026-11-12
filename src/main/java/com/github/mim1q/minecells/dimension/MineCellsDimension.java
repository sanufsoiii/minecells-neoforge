package com.github.mim1q.minecells.dimension;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.cc.MineCellsLevelCC;
import com.github.mim1q.minecells.dimension.DimensionRequirement.AccessFromDimension;
import com.github.mim1q.minecells.dimension.DimensionRequirement.GetAdvancement;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.structure.grid.GridBasedStructureUtils;
import com.github.mim1q.minecells.structure.grid.GridPiecesGenerator;
import com.github.mim1q.minecells.structure.grid.GridPiecesGenerator.RoomGridGenerator.SpecialPoint;
import com.github.mim1q.minecells.structure.grid.generator.*;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.TeleportUtils;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.Music;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public enum MineCellsDimension {
  OVERWORLD(ResourceLocation.parse("overworld"), 0.0, null),
  PRISONERS_QUARTERS(MineCells.createId("prison"), 1024.0, new PrisonGridGenerator(0, 0)),
  INSUFFERABLE_CRYPT(MineCells.createId("insufferable_crypt"), 1024.0, new InsufferableCryptGridGenerator(0, 0)),
  PROMENADE_OF_THE_CONDEMNED(MineCells.createId("promenade"), 1024.0, new BetterPromenadeGridGenerator(0, 0)),
  RAMPARTS(MineCells.createId("ramparts"), -384.0, new RampartsGridGenerator(0, 0)),
  BLACK_BRIDGE(MineCells.createId("black_bridge"), 384.0, new BlackBridgeGridGenerator(0, 0));

  public final ResourceKey<Level> key;
  private final ResourceLocation id;
  public final String translationKey;
  public final double borderSize;
  public final GridPiecesGenerator.RoomGridGenerator baseGenerator;

  MineCellsDimension(ResourceLocation id, double borderSize, GridPiecesGenerator.RoomGridGenerator baseGenerator) {
    this.key = ResourceKey.create(Registries.DIMENSION, id);
    this.id = id;
    this.translationKey = (id.toLanguageKey("dimension"));
    this.borderSize = borderSize;
    this.baseGenerator = baseGenerator;
  }

  public Tuple<Vec3, Integer> getNonOverworldTeleportPosition(BlockPos pos, ServerLevel world, ResourceLocation specialPoint) {
    return getNonOverworldTeleportPosition(pos, world, specialPoint, true);
  }

  public Tuple<Vec3, Integer> getNonOverworldTeleportPosition(BlockPos pos, ServerLevel destination, ResourceLocation specialPoint, boolean applySafeOffset) {
    Optional<SpecialPoint> point = Optional.empty();
    try {
      point = GridBasedStructureUtils.getSpecialPoint(destination, pos, specialPoint);
    } catch (Exception e) {
      MineCells.LOGGER.error("Failed to get entrance point", e);
    }
    var runCenter = new BlockPos(MathUtils.getClosestMultiplePosition(pos, 1024));

    if (point.isPresent()) {
      var tpPos = Vec3.atBottomCenterOf(runCenter.offset((point.get().offset())));
      if (applySafeOffset) {
        tpPos = tpPos.add(Vec3.atLowerCornerOf(point.get().facing().rotate(Direction.NORTH).getNormal()).scale(-0.5));
      }
      return new Tuple<>(
        tpPos,
        point.get().facing().rotate(0, 360)
      );
    }

    var spawnOffset = getOffset();
    var tpPos = runCenter.offset(spawnOffset.getA());
    return new Tuple<>(Vec3.atBottomCenterOf(tpPos), spawnOffset.getB().intValue());
  }

  public void teleportPlayer(ServerPlayer player, ServerLevel world, @Nullable BlockPos posOverride, ResourceLocation specialPoint) {
    var teleportPos = getNonOverworldTeleportPosition(
      player,
      posOverride == null
        ? new BlockPos(MathUtils.getClosestMultiplePosition(player.blockPosition(), 1024))
        : posOverride,
      world,
      specialPoint
    );
    var destination = getWorld(world);
    TeleportUtils.teleportToDimension(player, destination, teleportPos.getA(), teleportPos.getB());
  }

  private Tuple<Vec3, Integer> getNonOverworldTeleportPosition(ServerPlayer player, BlockPos pos, ServerLevel world, ResourceLocation specialPoint) {
    var destination = getWorld(world);
    if (this == OVERWORLD) {
      var data = MineCellsLevelCC.OverworldEntriesCC.getPlayerEntrancePoint(player, pos, world);
      if (data.isPresent()) {
        return new Tuple<>(Vec3.atCenterOf(data.get().posOverride()), (int) data.get().entranceRotation());
      }
      if (player.getRespawnDimension() == OVERWORLD.key && player.getRespawnPosition() != null) {
        return new Tuple<>(Vec3.atCenterOf(player.getRespawnPosition()), (int) player.getRespawnAngle());
      }

      return new Tuple<>(Vec3.atBottomCenterOf(destination.getSharedSpawnPos()), 0);
    }

    return getNonOverworldTeleportPosition(pos, destination, specialPoint);
  }

  private Tuple<Vec3i, Float> getOffset() {
    return new Tuple<>(Vec3i.ZERO, 0f);
  }

  public ServerLevel getWorld(ServerLevel world) {
    return world.getServer().getLevel(key);
  }

  public static MineCellsDimension of(ResourceKey<Level> key) {
    for (MineCellsDimension dimension : values()) {
      if (dimension.key.equals(key)) {
        return dimension;
      }
    }
    return null;
  }

  public static MineCellsDimension of(Level world) {
    return of(world.dimension());
  }

  public static Level getWorld(Level world, ResourceKey<Level> key) {
    MinecraftServer server = world.getServer();
    if (server == null) {
      return null;
    }
    return server.getLevel(key);
  }

  public static boolean isMineCellsDimension(Level world) {
    return world != null && world.dimension().location().getNamespace().equals("minecells");
  }

  public static String getTranslationKey(ResourceKey<Level> dimension) {
    ResourceLocation id = dimension.location();
    return "dimension." + id.getNamespace() + "." + id.getPath();
  }

  public static String getTranslationKey(String key) {
    ResourceLocation id = ResourceLocation.parse(key);
    return "dimension." + id.getNamespace() + "." + id.getPath();
  }

  public static MineCellsDimension of(ResourceLocation id) {
    return Arrays.stream(values()).filter(value -> value.id.equals(id)).findFirst().orElse(null);
  }

  public static Double getFallResetHeight(Level world) {
    if (!isMineCellsDimension(world)) return null;
    return switch (of(world)) {
      case RAMPARTS -> 180.0;
      default -> null;
    };
  }

  public int getDimensionLevel() {
    return switch (this) {
      case PROMENADE_OF_THE_CONDEMNED -> 1;
      case RAMPARTS -> 2;
      default -> 0;
    };
  }

  public Music getMusic() {
    return switch (this) {
      case PRISONERS_QUARTERS -> MineCellsSounds.PRISONERS_QUARTERS;
      case PROMENADE_OF_THE_CONDEMNED -> MineCellsSounds.PROMENADE;
      case RAMPARTS -> MineCellsSounds.RAMPARTS;
      case INSUFFERABLE_CRYPT -> MineCellsSounds.INSUFFERABLE_CRYPT;
      default -> null;
    };
  }

  public int getColor() {
    return switch (this) {
      case OVERWORLD -> 0x8EF96D;
      case PRISONERS_QUARTERS -> 0x54EF88;
      case PROMENADE_OF_THE_CONDEMNED -> 0x93FFF7;
      case INSUFFERABLE_CRYPT -> 0xFF4CF4;
      case RAMPARTS -> 0xFFC540;
      case BLACK_BRIDGE -> 0x623cc9;
    };
  }

  public static int getColor(@Nullable Level world, int defaultColor) {
    if (world == null) return defaultColor;
    var dim = of(world);
    if (dim == null) return defaultColor;
    return dim.getColor();
  }

  public List<DimensionRequirement> getRequirements() {
    return requirements.getOrDefault(this, List.of());
  }

  public boolean canEnter(Player player, @Nullable MineCellsLevelCC.PortalData portal) {
    return getRequirements().stream().allMatch(requirement -> requirement.isMet(this, player, portal));
  }

  private static final Map<MineCellsDimension, List<DimensionRequirement>> requirements =
    ImmutableMap.<MineCellsDimension, List<DimensionRequirement>>builder()
      .put(OVERWORLD, List.of())
      .put(PRISONERS_QUARTERS, List.of())
      .put(PROMENADE_OF_THE_CONDEMNED, List.of(new AccessFromDimension(PRISONERS_QUARTERS)))
      .put(INSUFFERABLE_CRYPT, List.of(new GetAdvancement(MineCells.createId("vine_rune"))))
      .put(RAMPARTS, List.of(new AccessFromDimension(PROMENADE_OF_THE_CONDEMNED)))
      .put(BLACK_BRIDGE, List.of(new AccessFromDimension(RAMPARTS)))
      .build();

//  public boolean canMusicStart(ClientPlayerEntity player) {
//    return switch (this) {
//      case INSUFFERABLE_CRYPT -> player != null && ((LivingEntityAccessor) player).getMineCellsFlag(DISARMED);
//      case BLACK_BRIDGE -> player != null && MinecraftClient.getInstance().inGameHud.getBossBarHud() != null;
//      default -> true;
//    };
//  }
}

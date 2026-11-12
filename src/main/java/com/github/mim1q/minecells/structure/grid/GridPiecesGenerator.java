package com.github.mim1q.minecells.structure.grid;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;

import static com.github.mim1q.minecells.util.MathUtils.getClosestMultiplePosition;
import static com.github.mim1q.minecells.util.MathUtils.getRotatedOffsetWithinChunk;


@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class GridPiecesGenerator {
  public static List<GridPiece> generatePieces(BlockPos startPos, Optional<Heightmap.Types> projectStartToHeightmap, Structure.GenerationContext context, int size, RoomGridGenerator generator) {
    List<RoomData> roomDataList = generator.generate(context);
    List<GridPiece> pieces = new ArrayList<>();
    for (RoomData data : roomDataList) {
      if (data.terrainFit) {
        pieces.add(getTerrainFitPiece(data, startPos, projectStartToHeightmap, context, size));
      } else {
        pieces.add(new GridPiece(context, data.poolId, startPos.offset(data.pos.multiply(size)).offset(data.offset), data.rotation, size));
      }
    }
    return pieces;
  }

  public static GridPiece getTerrainFitPiece(RoomData data, BlockPos startPos, Optional<Heightmap.Types> projectStartToHeightmap, Structure.GenerationContext context, int size) {
    final var pos = startPos.offset(data.terrainSamplePos.multiply(size));
    final var heightmapPos = pos.offset(data.terrainSampleOffset);
    final var heightmapY = context.chunkGenerator().getFirstFreeHeight(heightmapPos.getX(), heightmapPos.getZ(), projectStartToHeightmap.orElse(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), context.heightAccessor(), context.randomState());
    final var heightDiff = heightmapY - startPos.getY();
    return new GridPiece(context, data.poolId, startPos.offset(data.pos.multiply(size)).offset(data.offset).offset(0, heightDiff, 0), data.rotation, size);
  }

  public static class RoomData {
    public final Vec3i pos;
    public final ResourceLocation poolId;
    public Rotation rotation = Rotation.NONE;
    public Vec3i offset = Vec3i.ZERO;
    public boolean terrainFit = false;
    public Vec3i terrainSamplePos;
    public Vec3i terrainSampleOffset = new Vec3i(8, 0, 8);
    public RoomGridGenerator.SpecialPoint specialPoint = null;

    public RoomData(Vec3i pos, ResourceLocation poolId) {
      this.pos = pos;
      this.poolId = poolId;
      this.terrainSamplePos = pos;
    }

    public static RoomData create(Vec3i pos, ResourceLocation poolId) {
      return new RoomData(pos, poolId);
    }

    public static RoomData create(int x, int y, int z, ResourceLocation poolId) {
      return create(new Vec3i(x, y, z), poolId);
    }

    public RoomData rotation(Rotation rotation) {
      this.rotation = rotation;
      return this;
    }

    public RoomData offset(Vec3i offset) {
      this.offset = offset;
      return this;
    }

    public RoomData offset(int x, int y, int z) {
      return offset(new Vec3i(x, y, z));
    }

    public RoomData terrainFitOffset(int x, int y, int z) {
      offset(x, y, z);
      this.terrainSampleOffset = this.offset;
      this.terrainFit();
      return this;
    }

    public RoomData terrainFit() {
      this.terrainFit = true;
      return this;
    }

    public RoomData terrainFit(Vec3i pos) {
      this.terrainFit = true;
      this.terrainSamplePos = pos;
      return this;
    }

    public RoomData terrainFit(int x, int y, int z) {
      return terrainFit(new Vec3i(x, y, z));
    }

    public RoomData terrainSampleOffset(int x, int y, int z) {
      terrainSampleOffset = new Vec3i(x, y, z);
      return this;
    }

    public RoomData specialPoint(ResourceLocation id, Vec3i offset, Rotation facing) {
      if (id == null) return this;
      this.specialPoint = new RoomGridGenerator.SpecialPoint(id, offset, facing);
      return this;
    }
  }

  public static abstract class RoomGridGenerator {
    public record SpecialPoint(
      ResourceLocation id,
      Vec3i offset,
      Rotation facing
    ) {
    }

    protected static final ResourceLocation EMPTY = ResourceLocation.fromNamespaceAndPath("minecraft", "empty");

    protected final List<RoomData> rooms = new ArrayList<>();
    protected final Set<Vec3i> usedPositions = new HashSet<>();
    protected final List<SpecialPoint> specialPoints = new ArrayList<>();

    protected abstract void addRooms(RandomSource random);

    public List<RoomData> generate(Structure.GenerationContext context) {
      var seed = getClosestMultiplePosition(context.chunkPos().getWorldPosition(), 1024).hashCode() ^ context.seed();
      context.random().setSeed(seed);

      rooms.clear();
      usedPositions.clear();
      specialPoints.clear();
      addRooms(context.random());
      return rooms;
    }

    void generateForTesting(RandomSource random) {
      rooms.clear();
      usedPositions.clear();
      specialPoints.clear();
      addRooms(random);
    }

    public List<SpecialPoint> generateSpecialPoints(Structure.GenerationContext context) {
      generate(context);
      return specialPoints;
    }

    protected final void addRoom(Vec3i pos, Rotation rotation, ResourceLocation poolId, Vec3i offset, boolean terrainFit) {
      var builder = RoomData.create(pos, poolId).rotation(rotation).offset(offset);
      if (terrainFit) {
        builder.terrainFit();
      }
      addRoom(builder);
    }

    protected final void addRoom(Vec3i pos, Rotation rotation, ResourceLocation poolId, Vec3i offset) {
      addRoom(pos, rotation, poolId, offset, false);
    }

    protected final void addRoom(Vec3i pos, Rotation rotation, ResourceLocation poolId) {
      addRoom(pos, rotation, poolId, Vec3i.ZERO);
    }

    protected final void addTerrainFitRoom(Vec3i pos, Rotation rotation, ResourceLocation poolId, Vec3i offset) {
      addRoom(pos, rotation, poolId, offset, true);
    }

    protected final void addTerrainFitRoom(Vec3i pos, Rotation rotation, ResourceLocation poolId) {
      addTerrainFitRoom(pos, rotation, poolId, Vec3i.ZERO);
    }

    protected void addRoom(RoomData roomData) {
      rooms.add(roomData);
      usedPositions.add(roomData.pos);
      if (roomData.specialPoint != null) {
        specialPoints.add(new SpecialPoint(
          roomData.specialPoint.id(),
          roomData.pos.multiply(16).offset(getRotatedOffsetWithinChunk(roomData.specialPoint.offset, roomData.rotation)),
          roomData.specialPoint.facing().getRotated(roomData.rotation)
        ));
      }
    }

    protected boolean isPositionUsed(Vec3i pos) {
      return usedPositions.contains(pos);
    }

    public abstract int getVersion();

    public static RoomGridGenerator single(ResourceLocation roomId, int version) {
      return single(roomId, Vec3i.ZERO, version);
    }

    public static RoomGridGenerator single(ResourceLocation roomId, Vec3i offset, int version) {
      return new Single(roomId, offset, version);
    }

    protected static RoomData room(int x, int y, int z, ResourceLocation poolId) {
      return RoomData.create(x, y, z, poolId);
    }

    protected static RoomData room(Vec3i pos, ResourceLocation poolId) {
      return RoomData.create(pos, poolId);
    }

    public static final class Single extends RoomGridGenerator {
      private final ResourceLocation roomId;
      private final Vec3i offset;
      private final int version;

      Single(ResourceLocation roomId, Vec3i offset, int version) {
        this.roomId = roomId;
        this.offset = offset;
        this.version = version;
      }

      @Override
      protected void addRooms(RandomSource random) {
        addRoom(Vec3i.ZERO, Rotation.getRandom(random), roomId, offset);
      }

      @Override
      public int getVersion() {
        return version;
      }
    }
  }
}

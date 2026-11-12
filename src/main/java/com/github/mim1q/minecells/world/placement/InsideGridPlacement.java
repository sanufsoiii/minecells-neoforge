package com.github.mim1q.minecells.world.placement;

import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.world.feature.MineCellsStructurePlacementTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

@SuppressWarnings("deprecation")
public class InsideGridPlacement extends StructurePlacement {
  private static final Map<CacheKey, List<ChunkPos>> CACHE = new ConcurrentHashMap<>(512);
  private static long cachedSeed = 0;

  public static final MapCodec<InsideGridPlacement> CODEC = RecordCodecBuilder.mapCodec(instance ->
    instance.group(
      Vec3i.offsetCodec(16).optionalFieldOf("locate_offset", Vec3i.ZERO).forGetter(InsideGridPlacement::locateOffset),
      ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("salt", 0).forGetter(InsideGridPlacement::salt),
      ExclusionZone.CODEC.optionalFieldOf("exclusion_zone").forGetter(InsideGridPlacement::exclusionZone),
      ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("grid_size", 64).forGetter(p -> p.gridSize),
      ExtraCodecs.NON_NEGATIVE_INT.fieldOf("min_distance").forGetter(p -> p.minDistance),
      ExtraCodecs.NON_NEGATIVE_INT.fieldOf("max_distance").forGetter(p -> p.maxDistance),
      ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_count", 1).forGetter(p -> p.maxCount),
      ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("separation", 0).forGetter(p -> p.separation)
    ).apply(instance, InsideGridPlacement::new)
  );

  private final int gridSize;
  private final int minDistance;
  private final int maxDistance;
  private final int maxCount;
  private final int separation;

  @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
  protected InsideGridPlacement(
    Vec3i locateOffset,
    int salt,
    Optional<ExclusionZone> exclusionZone,
    int gridSize,
    int minDistance,
    int maxDistance,
    int maxCount,
    int separation
  ) {
    super(locateOffset, FrequencyReductionMethod.DEFAULT, 1F, salt, exclusionZone);
    this.gridSize = gridSize;
    this.minDistance = minDistance;
    this.maxDistance = maxDistance;
    this.maxCount = maxCount;
    this.separation = separation;
  }

  @Override
  protected boolean isPlacementChunk(ChunkGeneratorStructureState calculator, int chunkX, int chunkZ) {
    var center = MathUtils.getClosestMultiplePosition(new Vec3i(chunkX, 0, chunkZ), gridSize);
    var centerChunkPos = new ChunkPos(center.getX(), center.getZ());
    return getStartChunks(centerChunkPos, calculator.getLevelSeed()).contains(new ChunkPos(chunkX, chunkZ));
  }

  protected List<ChunkPos> getStartChunks(ChunkPos center, long seed) {
    if (CACHE.size() >= 512 || seed != cachedSeed) {
      CACHE.clear();
      cachedSeed = seed;
    }
    var key = new CacheKey(center, seed, salt());
    if (CACHE.containsKey(key)) {
      return CACHE.get(key);
    }
    var candidateChunks = generateCandidateChunks(center, minDistance, maxDistance);
    var random = new WorldgenRandom(new LegacyRandomSource(0L));
    random.setLargeFeatureSeed(seed + salt(), center.x, center.z);
    var result = pickStartChunks(candidateChunks, maxCount, random);
    CACHE.put(key, result);
    return result;
  }

  protected List<ChunkPos> pickStartChunks(List<ChunkPos> chunks, int count, RandomSource random) {
    if (count >= chunks.size()) {
      return chunks;
    }
    var result = new ArrayList<ChunkPos>();
    var selection = new ArrayList<>(chunks);
    for (var i = 0; i < count && selection.size() > 0; i++) {
      var randomIndex = random.nextInt(selection.size());
      result.add(selection.get(randomIndex));
      selection.remove(randomIndex);
      if (separation > 0) {
        removeBySeparation(selection, separation, result.get(i));
      }
    }
    return result;
  }

  protected void removeBySeparation(List<ChunkPos> chunks, int separation, ChunkPos pos) {
    chunks.removeIf(chunk -> pos.getChessboardDistance(chunk) <= separation);
  }

  protected List<ChunkPos> generateCandidateChunks(ChunkPos center, int minDistance, int maxDistance) {
    var list = new ArrayList<ChunkPos>();
    for (int i = minDistance; i <= maxDistance; i++) {
      list.addAll(generateCandidateChunks(center, i));
    }
    return list;
  }

  protected List<ChunkPos> generateCandidateChunks(ChunkPos center, int distance) {
    if (distance == 0) {
      return List.of(center);
    }
    var set = new HashSet<ChunkPos>();
    var x = center.x;
    var z = center.z;
    for (int i = -distance; i <= distance; i++) {
      set.add(new ChunkPos(x - distance, z + i));
      set.add(new ChunkPos(x + distance, z + i));
      set.add(new ChunkPos(x + i, z - distance));
      set.add(new ChunkPos(x + i, z + distance));
    }
    return List.copyOf(set);
  }

  @Override
  public StructurePlacementType<?> type() {
    return MineCellsStructurePlacementTypes.INSIDE_GRID;
  }

  public BlockPos getClosestPosition(ChunkPos pos, long worldSeed) {
    var center = MathUtils.getClosestMultiplePosition(new Vec3i(pos.x, 0, pos.z), gridSize);
    var startChunks = getStartChunks(new ChunkPos(center.getX(), center.getZ()), worldSeed);
    if (startChunks.isEmpty()) {
      return null;
    }
    var closest = startChunks.get(0);
    for (var chunk : startChunks) {
      var distance = pos.getChessboardDistance(chunk);
      if (distance < closest.getChessboardDistance(pos)) {
        closest = chunk;
      }
    }
    return new BlockPos(closest.x * 16 + locateOffset().getX(), locateOffset().getY(), closest.z * 16 + locateOffset().getZ());
  }

  private record CacheKey(
    ChunkPos center,
    long seed,
    long salt
  ) {
    @Override
    public boolean equals(Object obj) {
      if (obj instanceof CacheKey other) {
        return center.equals(other.center) && seed == other.seed && salt == other.salt;
      }
      return false;
    }
  }
}

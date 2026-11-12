package com.github.mim1q.minecells.structure.grid;

import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.structure.grid.GridPiecesGenerator.RoomGridGenerator.SpecialPoint;
import com.github.mim1q.minecells.util.MathUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class GridBasedStructureUtils {
  private static long prevSeed = 0;
  private static final HashMap<Tuple<GridPiecesGenerator.RoomGridGenerator, Vec3i>, List<SpecialPoint>> SPECIAL_POINTS_CACHE = new HashMap<>();

  public static List<SpecialPoint> getSpecialPoints(
    ServerLevel world,
    Vec3i structureOrigin,
    GridPiecesGenerator.RoomGridGenerator generator
  ) {
    var seed = world.getSeed();
    if (prevSeed != seed) {
      SPECIAL_POINTS_CACHE.clear();
      prevSeed = seed;
    }

    var pos = MathUtils.getClosestMultiplePosition(structureOrigin, 1024);
    return SPECIAL_POINTS_CACHE.computeIfAbsent(new Tuple<>(generator, pos), it -> {
      var registryManager = world.registryAccess();
      var chunkGenerator = world.getChunkSource().getGenerator();
      var noiseConfig = world.getChunkSource().randomState();
      var structureTemplateManager = world.getStructureManager();
      var context = new Structure.GenerationContext(
        registryManager,
        chunkGenerator,
        chunkGenerator.getBiomeSource(),
        noiseConfig,
        structureTemplateManager,
        seed,
        new ChunkPos(new BlockPos(structureOrigin)),
        world,
        (registryEntry) -> true
      );

      return generator.generateSpecialPoints(context);
    });
  }

  public static Optional<SpecialPoint> getSpecialPoint(
    ServerLevel world,
    Vec3i structureOrigin,
    GridPiecesGenerator.RoomGridGenerator generator,
    ResourceLocation id
  ) {
    for (var point : getSpecialPoints(world, structureOrigin, generator)) {
      if (point.id().equals(id)) {
        return Optional.of(point);
      }
    }

    return Optional.empty();
  }

  public static Optional<SpecialPoint> getSpecialPoint(
    ServerLevel world,
    Vec3i structureOrigin,
    MineCellsDimension dimension,
    ResourceLocation id
  ) {
    return getSpecialPoint(world, structureOrigin, dimension.baseGenerator, id);
  }

  public static Optional<SpecialPoint> getSpecialPoint(
    ServerLevel world,
    Vec3i structureOrigin,
    ResourceLocation id
  ) {
    var dimension = MineCellsDimension.of(world);
    if (dimension == null) {
      return Optional.empty();
    }

    return getSpecialPoint(world, structureOrigin, dimension, id);
  }

  public static void clearSpecialPointsCache() {
    SPECIAL_POINTS_CACHE.clear();
  }
}

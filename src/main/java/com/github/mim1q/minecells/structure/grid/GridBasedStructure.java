package com.github.mim1q.minecells.structure.grid;

import com.github.mim1q.minecells.structure.MineCellsStructures;
import com.github.mim1q.minecells.structure.grid.GridPiecesGenerator.RoomGridGenerator;
import com.github.mim1q.minecells.structure.grid.generator.*;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public class GridBasedStructure extends Structure {
  public static final MapCodec<GridBasedStructure> PRISON_CODEC = createMultipartGridBasedStructureCodec(
    PrisonGridGenerator::new, () -> MineCellsStructures.PRISON
  );

  public static final MapCodec<GridBasedStructure> PROMENADE_CODEC = createMultipartGridBasedStructureCodec(
    BetterPromenadeGridGenerator::new, () -> MineCellsStructures.PROMENADE
  );

  public static final MapCodec<GridBasedStructure> PROMENADE_WALL_X_CODEC = createGridBasedStructureCodec(
    ctx -> new PromenadeWallGenerator(false),
    () -> MineCellsStructures.PROMENADE_WALL_X,
    ctx -> Mth.abs(Mth.positiveModulo(ctx.chunkPos().z, 64)) == 32
      && Mth.positiveModulo(ctx.chunkPos().x, 16) == 0
  );
  public static final MapCodec<GridBasedStructure> PROMENADE_WALL_Z_CODEC = createGridBasedStructureCodec(
    ctx -> new PromenadeWallGenerator(true),
    () -> MineCellsStructures.PROMENADE_WALL_Z,
    ctx -> Mth.abs(Mth.positiveModulo(ctx.chunkPos().x, 64)) == 32
      && Mth.positiveModulo(ctx.chunkPos().z, 16) == 0
  );

  public static final MapCodec<GridBasedStructure> RAMPARTS_CODEC = createMultipartGridBasedStructureCodec(
    RampartsGridGenerator::new, () -> MineCellsStructures.RAMPARTS
  );

  public static final MapCodec<GridBasedStructure> BLACK_BRIDGE_CODEC = createMultipartGridBasedStructureCodec(
    BlackBridgeGridGenerator::new, () -> MineCellsStructures.BLACK_BRIDGE
  );

  public static MapCodec<GridBasedStructure> createGridBasedStructureCodec(
    Function<GenerationContext, RoomGridGenerator> generatorProvider,
    Supplier<StructureType<?>> typeSupplier
  ) {
    return createGridBasedStructureCodec(generatorProvider, typeSupplier, ctx -> true);
  }

  public static MapCodec<GridBasedStructure> createGridBasedStructureCodec(
    Function<GenerationContext, RoomGridGenerator> generatorProvider,
    Supplier<StructureType<?>> typeSupplier,
    Predicate<Structure.GenerationContext> spawnPredicate
  ) {
    return RecordCodecBuilder.mapCodec((instance ->
      instance.group(
        Structure.settingsCodec(instance),
        HeightProvider.CODEC.fieldOf("start_height").forGetter(GridBasedStructure::getHeightProvider),
        Heightmap.Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(GridBasedStructure::getProjectStartToHeightmap)
      ).apply(instance, (config, heightProvider, projectStartToHeightmap) -> new GridBasedStructure(config, heightProvider, projectStartToHeightmap, generatorProvider, typeSupplier, spawnPredicate))
    ));
  }

  public static MapCodec<GridBasedStructure> createMultipartGridBasedStructureCodec(
    BiFunction<Integer, Integer, RoomGridGenerator> generatorProvider,
    Supplier<StructureType<?>> typeSupplier
  ) {
    return createMultipartGridBasedStructureCodec(generatorProvider, typeSupplier, -32, -32, 4, 4);
  }

  public static MapCodec<GridBasedStructure> createMultipartGridBasedStructureCodec(
    BiFunction<Integer, Integer, RoomGridGenerator> generatorProvider,
    Supplier<StructureType<?>> typeSupplier,
    int startX,
    int startZ,
    int sizeX,
    int sizeZ
  ) {
    return createGridBasedStructureCodec(
      (ctx) -> {
        var x = Mth.positiveModulo(ctx.chunkPos().x - startX - 8, 64) / 16;
        var z = Mth.positiveModulo(ctx.chunkPos().z - startZ - 8, 64) / 16;
        return generatorProvider.apply(x, z);
      },
      typeSupplier,
      (ctx) -> {
        var x = Mth.positiveModulo(ctx.chunkPos().x - startX - 8, 64);
        var z = Mth.positiveModulo(ctx.chunkPos().z - startZ - 8, 64);
        return x % 16 == 0 && z % 16 == 0 && (x / 16) < sizeX && (z / 16) < sizeZ;
      }
    );
  }

  private final Function<GenerationContext, RoomGridGenerator> generatorProvider;
  private List<GridPiece> pieces = new ArrayList<>();
  private final HeightProvider heightProvider;
  private final Optional<Heightmap.Types> projectStartToHeightmap;
  private final Supplier<StructureType<?>> typeSupplier;
  private final Predicate<Structure.GenerationContext> spawnPredicate;

  protected GridBasedStructure(
    StructureSettings config,
    HeightProvider heightProvider,
    Optional<Heightmap.Types> projectStartToHeightmap,
    Function<GenerationContext, RoomGridGenerator> generatorProvider,
    Supplier<StructureType<?>> typeSupplier,
    Predicate<Structure.GenerationContext> spawnPredicate
  ) {
    super(config);
    this.generatorProvider = generatorProvider;
    this.heightProvider = heightProvider;
    this.projectStartToHeightmap = projectStartToHeightmap;
    this.typeSupplier = typeSupplier;
    this.spawnPredicate = spawnPredicate;
  }

  @Override
  public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
    if (!canSpawn(context)) {
      return Optional.empty();
    }
    ChunkPos chunkPos = context.chunkPos();
    int x = chunkPos.x * 16;
    int z = chunkPos.z * 16;
    int y = this.heightProvider.sample(context.random(), new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor()));
    int heightmapY = projectStartToHeightmap.map(
      type -> y + context.chunkGenerator().getFirstFreeHeight(x + 8, z + 8, type, context.heightAccessor(), context.randomState())
    ).orElse(0);
    BlockPos blockPos = new BlockPos(x, y + heightmapY, z);
    RoomGridGenerator generator = this.getGenerator(context);
    pieces = GridPiecesGenerator.generatePieces(blockPos, projectStartToHeightmap, context, 16, generator);
    return Optional.of(new Structure.GenerationStub(blockPos, collector -> {
      for (GridPiece piece : pieces) {
        collector.addPiece(piece);
      }
    }));
  }

  @Override
  public StructureType<?> type() {
    return typeSupplier.get();
  }

  protected boolean canSpawn(Structure.GenerationContext context) {
    return spawnPredicate.test(context);
  }

  protected RoomGridGenerator getGenerator(Structure.GenerationContext context) {
    return this.generatorProvider.apply(context);
  }

  public HeightProvider getHeightProvider() {
    return heightProvider;
  }

  public Optional<Heightmap.Types> getProjectStartToHeightmap() {
    return projectStartToHeightmap;
  }
}

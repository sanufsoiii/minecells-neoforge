package com.github.mim1q.minecells.structure.grid;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;

import java.util.*;

// Most of this code is adapted from Mojang's StructurePoolBasedGenerator, modified to work in Mine Cells's use case

@SuppressWarnings({"OptionalUsedAsFieldOrParameterType"})
public class MineCellsStructurePoolBasedGenerator {
  static final Logger LOGGER = LogUtils.getLogger();

  public MineCellsStructurePoolBasedGenerator() {
  }

  public static Optional<Structure.GenerationStub> generate(
    Structure.GenerationContext context,
    Holder<StructureTemplatePool> structurePool,
    Optional<ResourceLocation> id,
    int size,
    BlockPos pos,
    Optional<Heightmap.Types> projectStartToHeightmap,
    Rotation rotation
  ) {
    RegistryAccess dynamicRegistryManager = context.registryAccess();
    ChunkGenerator chunkGenerator = context.chunkGenerator();
    StructureTemplateManager structureTemplateManager = context.structureTemplateManager();
    LevelHeightAccessor heightLimitView = context.heightAccessor();
    RandomSource random = context.random();
    Registry<StructureTemplatePool> registry = dynamicRegistryManager.registryOrThrow(Registries.TEMPLATE_POOL);
    StructureTemplatePool structurePool2 = structurePool.value();
    if (structurePool2.size() == 0) {
      return Optional.empty();
    }
    StructurePoolElement structurePoolElement = structurePool2.getRandomTemplate(random);
    if (structurePoolElement == EmptyPoolElement.INSTANCE) {
      return Optional.empty();
    } else {
      BlockPos blockPos;
      if (id.isPresent()) {
        ResourceLocation identifier = id.get();
        Optional<BlockPos> optional = findStartingJigsawPos(structurePoolElement, identifier, pos, rotation, structureTemplateManager, random);
        if (optional.isEmpty()) {
          LOGGER.error("No starting jigsaw {} found in start pool {}", identifier, structurePool.unwrapKey().orElseThrow().location());
          return Optional.empty();
        }

        blockPos = optional.get();
      } else {
        blockPos = pos;
      }

      Vec3i vec3i = blockPos.subtract(pos);
      BlockPos blockPos2 = pos.subtract(vec3i);
      PoolElementStructurePiece poolStructurePiece = new PoolElementStructurePiece(
        structureTemplateManager,
        structurePoolElement,
        blockPos2,
        structurePoolElement.getGroundLevelDelta(),
        rotation,
        structurePoolElement.getBoundingBox(structureTemplateManager, blockPos2, rotation),
        LiquidSettings.IGNORE_WATERLOGGING
      );
      BoundingBox blockBox = poolStructurePiece.getBoundingBox();
      int i = (blockBox.maxX() + blockBox.minX()) / 2;
      int j = (blockBox.maxZ() + blockBox.minZ()) / 2;
      int k;
      k = projectStartToHeightmap.map(type -> pos.getY() + chunkGenerator.getFirstFreeHeight(i, j, type, heightLimitView, context.randomState())).orElseGet(blockPos2::getY);

      int l = blockBox.minY() + poolStructurePiece.getGroundLevelDelta();
      poolStructurePiece.move(0, k - l, 0);
      int m = k + vec3i.getY();
      return Optional.of(new Structure.GenerationStub(new BlockPos(i, m, j), (collector) -> {
        List<PoolElementStructurePiece> list = new ArrayList<>();
        list.add(poolStructurePiece);
        if (size > 0) {
          AABB box = new AABB(i - 128, m - 128, j - 128, i + 128 + 1, m + 128 + 1, j + 128 + 1);
          VoxelShape voxelShape = Shapes.join(Shapes.create(box), Shapes.create(AABB.of(blockBox)), BooleanOp.ONLY_FIRST);
          generate(context.randomState(), size, chunkGenerator, structureTemplateManager, heightLimitView, random, registry, poolStructurePiece, list, voxelShape);
          Objects.requireNonNull(collector);
          list.forEach(collector::addPiece);
        }
      }));
    }
  }

  private static Optional<BlockPos> findStartingJigsawPos(StructurePoolElement pool, ResourceLocation id, BlockPos pos, Rotation rotation, StructureTemplateManager structureManager, RandomSource random) {
    List<StructureTemplate.StructureBlockInfo> list = pool.getShuffledJigsawBlocks(structureManager, pos, rotation, random);
    Optional<BlockPos> optional = Optional.empty();

    for (StructureTemplate.StructureBlockInfo structureBlockInfo : list) {
      ResourceLocation identifier = ResourceLocation.tryParse(structureBlockInfo.nbt().getString("name"));
      if (id.equals(identifier)) {
        optional = Optional.of(structureBlockInfo.pos());
        break;
      }
    }

    return optional;
  }

  private static void generate(RandomState noiseConfig, int maxSize, ChunkGenerator chunkGenerator, StructureTemplateManager structureTemplateManager, LevelHeightAccessor heightLimitView, RandomSource random, Registry<StructureTemplatePool> structurePoolRegistry, PoolElementStructurePiece firstPiece, List<PoolElementStructurePiece> pieces, VoxelShape pieceShape) {
    StructurePoolGenerator structurePoolGenerator = new StructurePoolGenerator(structurePoolRegistry, maxSize, chunkGenerator, structureTemplateManager, pieces, random);
    structurePoolGenerator.structurePieces.addLast(new ShapedPoolStructurePiece(firstPiece, new MutableObject<>(pieceShape), 0));

    while (!structurePoolGenerator.structurePieces.isEmpty()) {
      ShapedPoolStructurePiece shapedPoolStructurePiece = structurePoolGenerator.structurePieces.removeFirst();
      structurePoolGenerator.generatePiece(shapedPoolStructurePiece.piece, shapedPoolStructurePiece.pieceShape, shapedPoolStructurePiece.currentSize, heightLimitView, noiseConfig);
    }

  }

  public static void generate(
    WorldGenLevel world,
    ChunkGenerator chunkGenerator,
    RegistryAccess registryManager,
    StructureTemplateManager structureTemplateManager,
    StructureManager structureAccessor,
    RandomState noiseConfig,
    RandomSource random,
    int seed,
    Holder<StructureTemplatePool> structurePool,
    int i,
    BlockPos pos,
    Rotation rotation
  ) {
    Structure.GenerationContext context = new Structure.GenerationContext(registryManager, chunkGenerator, chunkGenerator.getBiomeSource(), noiseConfig, structureTemplateManager, seed, new ChunkPos(pos), world, (registryEntry) -> true);
    Optional<Structure.GenerationStub> optional = generate(context, structurePool, Optional.empty(), i, pos, Optional.empty(), rotation);
    if (optional.isPresent()) {
      StructurePiecesBuilder structurePiecesCollector = optional.get().getPiecesBuilder();

      for (StructurePiece structurePiece : structurePiecesCollector.build().pieces()) {
        if (structurePiece instanceof PoolElementStructurePiece poolStructurePiece) {
          poolStructurePiece.place(world, structureAccessor, chunkGenerator, random, BoundingBox.infinite(), pos, false);
        }
      }
    }
  }

  static final class StructurePoolGenerator {
    private final Registry<StructureTemplatePool> registry;
    private final int maxSize;
    private final ChunkGenerator chunkGenerator;
    private final StructureTemplateManager structureTemplateManager;
    private final List<? super PoolElementStructurePiece> children;
    private final RandomSource random;
    final Deque<ShapedPoolStructurePiece> structurePieces = Queues.newArrayDeque();

    StructurePoolGenerator(Registry<StructureTemplatePool> registry, int maxSize, ChunkGenerator chunkGenerator, StructureTemplateManager structureTemplateManager, List<? super PoolElementStructurePiece> children, RandomSource random) {
      this.registry = registry;
      this.maxSize = maxSize;
      this.chunkGenerator = chunkGenerator;
      this.structureTemplateManager = structureTemplateManager;
      this.children = children;
      this.random = random.fork();
    }

    void generatePiece(PoolElementStructurePiece piece, MutableObject<VoxelShape> pieceShape, int minY, LevelHeightAccessor world, RandomState noiseConfig) {
      StructurePoolElement structurePoolElement = piece.getElement();
      BlockPos blockPos = piece.getPosition();
      Rotation blockRotation = piece.getRotation();
      StructureTemplatePool.Projection projection = structurePoolElement.getProjection();
      boolean bl = projection == StructureTemplatePool.Projection.RIGID;
      MutableObject<VoxelShape> mutableObject = new MutableObject<>();
      BoundingBox blockBox = piece.getBoundingBox();
      int i = blockBox.minY();
      Iterator<StructureTemplate.StructureBlockInfo> var15 = structurePoolElement.getShuffledJigsawBlocks(this.structureTemplateManager, blockPos, blockRotation, this.random).iterator();

      label93:
      while (var15.hasNext()) {
        StructureTemplate.StructureBlockInfo structureBlockInfo = var15.next();
        Direction direction = JigsawBlock.getFrontFacing(structureBlockInfo.state());
        BlockPos blockPos2 = structureBlockInfo.pos();
        BlockPos blockPos3 = blockPos2.relative(direction);
        int j = blockPos2.getY() - i;
        int k = -1;
        ResourceLocation identifier = ResourceLocation.parse(structureBlockInfo.nbt().getString("pool"));
        Optional<StructureTemplatePool> optional = this.registry.getOptional(identifier);
        if (optional.isPresent() && (optional.get().size() != 0 || Objects.equals(identifier, Pools.EMPTY.location()))) {
          Holder<StructureTemplatePool> fallback = optional.get().getFallback();
          if ((fallback.value().size() != 0 || Objects.equals(fallback.unwrapKey().get().location(), Pools.EMPTY.location()))) {
            boolean bl2 = blockBox.isInside(blockPos3);
            MutableObject<VoxelShape> mutableObject2;
            if (bl2) {
              mutableObject2 = mutableObject;
              if (mutableObject.getValue() == null) {
                mutableObject.setValue(Shapes.create(AABB.of(blockBox)));
              }
            } else {
              mutableObject2 = pieceShape;
            }

            List<StructurePoolElement> list = new ArrayList<>();
            if (minY != this.maxSize) {
              list.addAll(optional.get().getShuffledTemplates(this.random));
            }

            list.addAll(fallback.value().getShuffledTemplates(this.random));

            for (StructurePoolElement structurePoolElement2 : list) {
              if (structurePoolElement2 == EmptyPoolElement.INSTANCE) {
                break;
              }

              Iterator<Rotation> var31 = Rotation.getShuffled(this.random).iterator();

              label133:
              while (var31.hasNext()) {
                Rotation blockRotation2 = var31.next();
                List<StructureTemplate.StructureBlockInfo> list2 = structurePoolElement2.getShuffledJigsawBlocks(this.structureTemplateManager, BlockPos.ZERO, blockRotation2, this.random);
                structurePoolElement2.getBoundingBox(this.structureTemplateManager, BlockPos.ZERO, blockRotation2);
                Iterator<StructureTemplate.StructureBlockInfo> var36 = list2.iterator();

                StructureTemplatePool.Projection projection2;
                boolean bl3;
                int n;
                int o;
                int p;
                BoundingBox blockBox4;
                BlockPos blockPos6;
                int r;
                do {
                  StructureTemplate.StructureBlockInfo structureBlockInfo2;
                  do {
                    if (!var36.hasNext()) {
                      continue label133;
                    }

                    structureBlockInfo2 = var36.next();
                  } while (!JigsawBlock.canAttach(structureBlockInfo, structureBlockInfo2));

                  BlockPos blockPos4 = structureBlockInfo2.pos();
                  BlockPos blockPos5 = blockPos3.subtract(blockPos4);
                  BoundingBox blockBox3 = structurePoolElement2.getBoundingBox(this.structureTemplateManager, blockPos5, blockRotation2);
                  int m = blockBox3.minY();
                  projection2 = structurePoolElement2.getProjection();
                  bl3 = projection2 == StructureTemplatePool.Projection.RIGID;
                  n = blockPos4.getY();
                  o = j - n + JigsawBlock.getFrontFacing(structureBlockInfo.state()).getStepY();
                  if (bl && bl3) {
                    p = i + o;
                  } else {
                    if (k == -1) {
                      k = this.chunkGenerator.getFirstFreeHeight(blockPos2.getX(), blockPos2.getZ(), Heightmap.Types.WORLD_SURFACE_WG, world, noiseConfig);
                    }

                    p = k - n;
                  }

                  int q = p - m;
                  blockBox4 = blockBox3.moved(0, q, 0);
                  blockPos6 = blockPos5.offset(0, q, 0);
                } while (Shapes.joinIsNotEmpty(mutableObject2.getValue(), Shapes.create(AABB.of(blockBox4).deflate(0.25)), BooleanOp.ONLY_SECOND));

                mutableObject2.setValue(Shapes.joinUnoptimized(mutableObject2.getValue(), Shapes.create(AABB.of(blockBox4)), BooleanOp.ONLY_FIRST));
                r = piece.getGroundLevelDelta();
                int s;
                if (bl3) {
                  s = r - o;
                } else {
                  s = structurePoolElement2.getGroundLevelDelta();
                }

                PoolElementStructurePiece poolStructurePiece = new PoolElementStructurePiece(
                  this.structureTemplateManager,
                  structurePoolElement2,
                  blockPos6,
                  s,
                  blockRotation2,
                  blockBox4,
                  LiquidSettings.IGNORE_WATERLOGGING
                );
                int t;
                if (bl) {
                  t = i + j;
                } else if (bl3) {
                  t = p + n;
                } else {
                  if (k == -1) {
                    k = this.chunkGenerator.getFirstFreeHeight(blockPos2.getX(), blockPos2.getZ(), Heightmap.Types.WORLD_SURFACE_WG, world, noiseConfig);
                  }

                  t = k + o / 2;
                }

                piece.addJunction(new JigsawJunction(blockPos3.getX(), t - j + r, blockPos3.getZ(), o, projection2));
                poolStructurePiece.addJunction(new JigsawJunction(blockPos2.getX(), t - n + s, blockPos2.getZ(), -o, projection));
                this.children.add(poolStructurePiece);
                if (minY + 1 <= this.maxSize) {
                  this.structurePieces.addLast(new ShapedPoolStructurePiece(poolStructurePiece, mutableObject2, minY + 1));
                }
                continue label93;
              }
            }
          } else {
            LOGGER.warn("Empty or non-existent fallback pool: {}", fallback.unwrapKey().get());
          }
        } else {
          LOGGER.warn("Empty or non-existent pool: {}", identifier);
        }
      }
    }
  }

  private record ShapedPoolStructurePiece(PoolElementStructurePiece piece, MutableObject<VoxelShape> pieceShape,
                                          int currentSize) {
  }
}
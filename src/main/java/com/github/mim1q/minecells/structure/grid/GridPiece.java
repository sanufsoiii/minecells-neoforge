package com.github.mim1q.minecells.structure.grid;

import com.github.mim1q.minecells.structure.MineCellsStructures;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class GridPiece extends StructurePiece {

  private final RegistryAccess registryManager;
  private final StructureTemplateManager manager;
  private final ResourceLocation template;
  private final Rotation rotation;
  private final BlockPos pos;
  private final int size;

  public GridPiece(Structure.GenerationContext context, ResourceLocation poolId, BlockPos pos, Rotation rotation, int size) {
    super(MineCellsStructures.GRID_PIECE, 0, BoundingBox.fromCorners(pos, pos.offset(size, size, size)));
    this.manager = context.structureTemplateManager();
    StructureTemplatePool pool = context.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL).get(poolId);
    if (pool == null) {
      throw new RuntimeException("Pool not found: " + poolId);
    }
    this.pos = pos;
    this.rotation = rotation;
    this.size = size;
    this.registryManager = context.registryAccess();
    this.template = poolId;
  }

  public GridPiece(StructurePieceSerializationContext context, CompoundTag nbt) {
    super(MineCellsStructures.GRID_PIECE, nbt);
    this.manager = context.structureTemplateManager();
    this.pos = new BlockPos(nbt.getInt("PosX"), nbt.getInt("PosY"), nbt.getInt("PosZ"));
    this.rotation = Rotation.valueOf(nbt.getString("Rot"));
    this.size = nbt.getInt("Size");
    this.registryManager = context.registryAccess();
    this.template = ResourceLocation.parse(nbt.getString("Template"));
  }

  @Override
  protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag nbt) {
    nbt.putInt("PosX", pos.getX());
    nbt.putInt("PosY", pos.getY());
    nbt.putInt("PosZ", pos.getZ());
    nbt.putString("Rot", rotation.name());
    nbt.putInt("Size", size);
    nbt.putString("Template", template.toString());
  }

  @Override
  public void postProcess(WorldGenLevel world, StructureManager structureAccessor, ChunkGenerator chunkGenerator, RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
    BlockPos startingPos = this.getStartingPos();
    RandomState config = world.getChunkSource() instanceof ServerChunkCache ? ((ServerChunkCache) world.getChunkSource()).randomState() : null;
    Registry<StructureTemplatePool> poolRegistry = registryManager.registryOrThrow(Registries.TEMPLATE_POOL);
    var optPoolEntry = poolRegistry.getHolder(ResourceKey.create(Registries.TEMPLATE_POOL, this.template));
    if (optPoolEntry.isEmpty()) {
      return;
    }
    Holder<StructureTemplatePool> poolEntry = optPoolEntry.get();
    MineCellsStructurePoolBasedGenerator.generate(
      world,
      chunkGenerator,
      registryManager,
      manager,
      structureAccessor,
      config,
      random,
      (int)world.getSeed() + this.pos.hashCode(),
      poolEntry,
      8,
      startingPos,
      rotation
    );
  }

  private BlockPos getStartingPos() {
    return switch (rotation) {
      case CLOCKWISE_90 -> new BlockPos(pos.getX() + size - 1, pos.getY(), pos.getZ());
      case CLOCKWISE_180 -> new BlockPos(pos.getX() + size - 1, pos.getY(), pos.getZ() + size - 1);
      case COUNTERCLOCKWISE_90 -> new BlockPos(pos.getX(), pos.getY(), pos.getZ() + size - 1);
      default -> pos;
    };
  }

  @Override
  public StructurePieceType getType() {
    return MineCellsStructures.GRID_PIECE;
  }
}

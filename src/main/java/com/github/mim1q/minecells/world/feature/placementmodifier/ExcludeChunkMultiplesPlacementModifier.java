package com.github.mim1q.minecells.world.feature.placementmodifier;

import com.github.mim1q.minecells.world.feature.MineCellsPlacementModifiers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

public class ExcludeChunkMultiplesPlacementModifier extends PlacementModifier {
  public static final MapCodec<ExcludeChunkMultiplesPlacementModifier> CODEC = RecordCodecBuilder
    .<ExcludeChunkMultiplesPlacementModifier>mapCodec(
      instance -> instance.group(
        Codec.INT.fieldOf("multiple").forGetter(it -> it.multiple),
        Codec.INT.optionalFieldOf("x_offset", 0).forGetter(it -> it.xOffset),
        Codec.INT.optionalFieldOf("z_offset", 0).forGetter(it -> it.zOffset)
      ).apply(instance, ExcludeChunkMultiplesPlacementModifier::new)
    );

  private final int multiple;
  private final int xOffset;
  private final int zOffset;

  private ExcludeChunkMultiplesPlacementModifier(int multiple, int xOffset, int zOffset) {
    this.multiple = multiple;
    this.xOffset = xOffset;
    this.zOffset = zOffset;
  }

  @Override
  public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
    ChunkPos chunkPos = new ChunkPos(pos);
    return (chunkPos.x % multiple == 0 && chunkPos.z % multiple == 0) ? Stream.empty() : Stream.of(pos);
  }

  @Override
  public PlacementModifierType<?> type() {
    return MineCellsPlacementModifiers.EXCLUDE_CHUNK_MULTIPLES;
  }
}

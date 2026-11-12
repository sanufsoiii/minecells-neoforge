package com.github.mim1q.minecells.world.feature.tree;

import com.github.mim1q.minecells.world.feature.MineCellsPlacerTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

public class PromenadeFoliagePlacer extends FoliagePlacer {
  private static final Set<BlockPos> OFFSETS = Set.of(
    new BlockPos(0, 0, 0),
    new BlockPos(1, 0, 0),
    new BlockPos(-1, 0, 0),
    new BlockPos(0, 0, 1),
    new BlockPos(0, 0, -1)
  );

  public static final MapCodec<PromenadeFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
    (instance) -> foliagePlacerParts(instance).apply(instance, PromenadeFoliagePlacer::new)
  );

  public PromenadeFoliagePlacer(IntProvider radius, IntProvider offset) {
    super(radius, offset);
  }

  @Override
  protected FoliagePlacerType<?> type() {
    return MineCellsPlacerTypes.PROMENADE_FOLIAGE_PLACER;
  }

  @Override
  protected void createFoliage(LevelSimulatedReader world, FoliageSetter placer, RandomSource random, TreeConfiguration config, int trunkHeight, FoliageAttachment treeNode, int foliageHeight, int radius, int offset) {
    var blockPos = treeNode.pos().above(offset);
    var bl = treeNode.doubleTrunk();
    var foliageBlock = config.foliageProvider.getState(random, blockPos);
    if (treeNode instanceof PromenadeLeafNode leafNode) {
      foliageBlock = leafNode.leafBlock;
    }
    if (random.nextBoolean()) {
      this.generateSquare(world, placer, random, foliageBlock, blockPos, radius, -2, bl);
    }
    this.generateSquare(world, placer, random, foliageBlock, blockPos, radius + 2, -1, bl);
    this.generateSquare(world, placer, random, foliageBlock, blockPos, radius + 3, 0, bl);
    this.generateSquare(world, placer, random, foliageBlock, blockPos, radius + 2, 1, bl);
    if (random.nextBoolean()) {
      this.generateSquare(world, placer, random, foliageBlock, blockPos, radius, 2, bl);
    }

    var trunk = config.trunkProvider.getState(random, blockPos);
    var mutablePos = new BlockPos.MutableBlockPos();
    for (var offsetPos : OFFSETS) {
      mutablePos.setWithOffset(blockPos, offsetPos);
      placer.set(mutablePos, trunk);
    }
  }

  @Override
  public int foliageHeight(RandomSource random, int trunkHeight, TreeConfiguration config) {
    return 4;
  }

  @Override
  protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int radius, boolean giantTrunk) {
    var dist = dx + dz;
    if (dist > radius * 2 - 2) {
      return true;
    }
    if (dist > radius * 2 - 3) {
      return random.nextBoolean();
    }
    return false;
  }

  protected void generateSquare(LevelSimulatedReader world, FoliageSetter placer, RandomSource random, BlockState leavesState, BlockPos centerPos, int radius, int y, boolean giantTrunk) {
    int i = giantTrunk ? 1 : 0;
    BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

    for (int j = -radius; j <= radius + i; ++j) {
      for (int k = -radius; k <= radius + i; ++k) {
        if (!this.shouldSkipLocationSigned(random, j, y, k, radius, giantTrunk)) {
          mutable.setWithOffset(centerPos, j, y, k);
          if (TreeFeature.validTreePos(world, mutable)) {
            placer.set(mutable, leavesState);
          }
        }
      }
    }
  }

  public static class PromenadeLeafNode extends FoliagePlacer.FoliageAttachment {
    public final BlockState leafBlock;

    public PromenadeLeafNode(BlockPos pos, int radius, boolean giantTrunk, BlockState leafBlock) {
      super(pos, radius, giantTrunk);
      this.leafBlock = leafBlock;
    }
  }
}

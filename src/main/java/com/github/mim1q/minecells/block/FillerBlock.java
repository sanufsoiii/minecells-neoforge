package com.github.mim1q.minecells.block;

import java.util.ArrayList;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

@SuppressWarnings("deprecation")
public abstract class FillerBlock extends Block {

  private final Predicate<Block> targetBlockPredicate;
  protected static final int MAX_DEPTH = 7;
  private final boolean usable;

  public FillerBlock(Properties settings, Predicate<Block> targetBlockPredicate, boolean usable) {
    super(settings);
    this.targetBlockPredicate = targetBlockPredicate;
    this.usable = usable;
  }

  public FillerBlock(Properties settings, Block targetBlock, boolean usable) {
    super(settings);
    this.targetBlockPredicate = (block) -> block == targetBlock;
    this.usable = usable;
  }

  @Override
  public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
    if (!this.usable) {
      return InteractionResult.PASS;
    }
    BlockPos targetPos = this.findTarget(world, pos, 0);
    if (targetPos == null) {
      return InteractionResult.FAIL;
    }
    BlockState targetState = world.getBlockState(targetPos);
    return targetState.useWithoutItem(world, player, hit);
  }

  @Override
  public void destroy(LevelAccessor world, BlockPos pos, BlockState state) {
    if (world.isClientSide()) {
      return;
    }
    destroyNeighbors(world, pos, this, this.targetBlockPredicate);
  }

  private BlockPos findTarget(Level world, BlockPos pos, int depth) {
    if (depth >= MAX_DEPTH) {
      return null;
    }
    BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
    Direction[] dirs = Direction.values();
    for (Direction direction : dirs) {
      mutable.setWithOffset(pos, direction);
      BlockState neighborState = world.getBlockState(mutable);
      if (targetBlockPredicate.test(neighborState.getBlock())) {
        return mutable;
      }
      BlockPos newTargetPos = findTarget(world, mutable, depth + 1);
      if (newTargetPos != null) {
        return newTargetPos;
      }
    }
    return null;
  }

  public static void destroyNeighbors(LevelAccessor world, BlockPos pos, Block filler, Predicate<Block> targetPredicate) {
    for (BlockPos neighbor : getNeighbors(pos)) {
      Block block = world.getBlockState(neighbor).getBlock();
      if (block == filler || targetPredicate.test(block)) {
        world.destroyBlock(neighbor, true);
        destroyNeighbors(world, neighbor, filler, targetPredicate);
      }
    }
  }

  private static ArrayList<BlockPos> getNeighbors(BlockPos pos) {
    ArrayList<BlockPos> result = new ArrayList<>();
    result.add(pos.above());
    result.add(pos.below());
    result.add(pos.north());
    result.add(pos.south());
    result.add(pos.east());
    result.add(pos.west());
    return result;
  }
}

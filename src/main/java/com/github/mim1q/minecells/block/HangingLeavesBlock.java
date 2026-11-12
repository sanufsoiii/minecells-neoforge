package com.github.mim1q.minecells.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class HangingLeavesBlock extends HorizontalDirectionalBlock {
  public static final VoxelShape SHAPE = Block.box(2.0D, 6.0D, 2.0D, 14.0D, 16.0D, 14.0D);
  public static final MapCodec<HangingLeavesBlock> CODEC = HorizontalDirectionalBlock.simpleCodec(HangingLeavesBlock::new);

  public HangingLeavesBlock(Properties settings) {
    super(settings.offsetType(Block.OffsetType.XZ));
  }

  @Override
  protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(HorizontalDirectionalBlock.FACING);
  }

  @Override
  @SuppressWarnings("deprecation")
  public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
    if (neighborPos.equals(pos.above())) {
      boolean stay = neighborState.getBlock() instanceof LeavesBlock || neighborState.isFaceSturdy(world, neighborPos, Direction.DOWN);
      return stay ? state : Blocks.AIR.defaultBlockState();
    }
    return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext ctx) {
    if (ctx.getClickedFace() != Direction.DOWN) {
      return null;
    }
    BlockPos pos = ctx.getClickedPos().above();
    BlockState state = ctx.getLevel().getBlockState(pos);
    if (!(state.isFaceSturdy(ctx.getLevel(), pos, Direction.DOWN) || state.is(BlockTags.LEAVES))) {
      return null;
    }
    return this.defaultBlockState().setValue(
      HorizontalDirectionalBlock.FACING,
      ctx.getHorizontalDirection()
    );
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }
}

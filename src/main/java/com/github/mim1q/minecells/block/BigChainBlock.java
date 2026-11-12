package com.github.mim1q.minecells.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BigChainBlock extends ChainBlock {
  public static BooleanProperty CONNECTED = BooleanProperty.create("connected");

  public BigChainBlock(Properties settings) {
    super(settings);
    registerDefaultState(defaultBlockState().setValue(CONNECTED, false));
  }

  @Override
  public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
    return getHangingState(super.updateShape(state, direction, neighborState, world, pos, neighborPos), world, pos);
  }

  protected BlockState getHangingState(BlockState state, LevelAccessor world, BlockPos pos) {
    if (state.getValue(AXIS).isHorizontal()) {
      return state;
    }
    BlockState stateBelow = world.getBlockState(pos.below());
    boolean cageBelow = stateBelow.getBlock() instanceof CageBlock && stateBelow.getValue(CageBlock.FLIPPED);
    boolean solidBelow = stateBelow.isFaceSturdy(world, pos.below(), Direction.UP);
    return state.setValue(CONNECTED, cageBelow || solidBelow);
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext ctx) {
    BlockState state = super.getStateForPlacement(ctx);
    if (state == null) {
      return null;
    }
    return getHangingState(state, ctx.getLevel(), ctx.getClickedPos());
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(CONNECTED);
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return state.getValue(AXIS) == Direction.Axis.Y
      ? Shapes.empty()
      : super.getCollisionShape(state, world, pos, context);
  }

  public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext context) {
    return switch (state.getValue(AXIS)) {
      case X -> box(0.0D, 5.0D, 5.0D, 16.0D, 11.0D, 11.0D);
      case Z -> box(5.0D, 5.0D, 0.0D, 11.0D, 11.0D, 16.0D);
      default -> box(5.0D, 0.0D, 5.0D, 11.0D, 16.0D, 11.0D);
    };
  }
}

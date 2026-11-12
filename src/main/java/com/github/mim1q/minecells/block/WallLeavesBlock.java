package com.github.mim1q.minecells.block;

import com.github.mim1q.minecells.util.ModelUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class WallLeavesBlock extends Block {
  public static final DirectionProperty DIRECTION = BlockStateProperties.FACING;
  public static final VoxelShape SHAPE = Block.box(0, 0, 12, 16, 16, 16);
  public static final VoxelShape SHAPE_TOP = Block.box(0, 12, 0, 16, 16, 16);
  public static final VoxelShape SHAPE_BOTTOM = Block.box(0, 0, 0, 16, 4, 16);

  public WallLeavesBlock(Properties settings) {
    super(settings);
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(DIRECTION);
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    Direction dir = state.getValue(DIRECTION);
    if (dir == Direction.DOWN) {
      return SHAPE_TOP;
    }
    if (dir == Direction.UP) {
      return SHAPE_BOTTOM;
    }
    return ModelUtils.rotateShape(Direction.NORTH, dir, SHAPE);
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext ctx) {
    BlockPos pos = ctx.getClickedPos().offset(ctx.getClickedFace().getOpposite().getNormal());
    BlockState state = ctx.getLevel().getBlockState(pos);
    if (!(state.isFaceSturdy(ctx.getLevel(), pos, ctx.getClickedFace()) || state.is(BlockTags.LEAVES))) {
      return null;
    }
    return this.defaultBlockState().setValue(DIRECTION, ctx.getClickedFace());
  }

  @Override
  @SuppressWarnings("deprecation")
  public BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(DIRECTION, rotation.rotate(state.getValue(DIRECTION)));
  }

  @Override
  @SuppressWarnings("deprecation")
  public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
    if (direction == state.getValue(DIRECTION).getOpposite()) {
      boolean stay = neighborState.getBlock() instanceof LeavesBlock || neighborState.isFaceSturdy(world, neighborPos, direction);
      return stay ? state : Blocks.AIR.defaultBlockState();
    }
    return state;
  }

  @Override
  public float getMaxHorizontalOffset() {
    return 0.125F;
  }
}

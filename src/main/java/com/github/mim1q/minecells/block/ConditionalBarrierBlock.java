package com.github.mim1q.minecells.block;

import com.github.mim1q.minecells.entity.SewersTentacleEntity;
import com.github.mim1q.minecells.util.ModelUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ConditionalBarrierBlock extends HorizontalDirectionalBlock {
  public static final BooleanProperty OPEN = BooleanProperty.create("open");
  public static final VoxelShape SHAPE = box(0, 0, 6, 16, 16, 10);
  public static final MapCodec<ConditionalBarrierBlock> CODEC = simpleCodec(ConditionalBarrierBlock::new);

  public ConditionalBarrierBlock(Properties settings) {
    super(settings);
  }

  @Override
  protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(OPEN, FACING);
  }

  @Override
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return state.getValue(OPEN) ? Shapes.empty() : ModelUtils.rotateShape(Direction.NORTH, state.getValue(FACING), SHAPE);
  }

  @Override
  public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return state.getValue(OPEN) || (context instanceof EntityCollisionContext entityCtx && entityCtx.getEntity() instanceof SewersTentacleEntity)
      ? Shapes.empty()
      : super.getShape(state, world, pos, context);
  }

  @Override
  public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
    if (neighborState.getBlock() instanceof ConditionalBarrierBlock) {
      return state.setValue(OPEN, neighborState.getValue(OPEN));
    }
    return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
  }

  @Override
  public RenderShape getRenderShape(BlockState state) {
    return RenderShape.INVISIBLE;
  }
}

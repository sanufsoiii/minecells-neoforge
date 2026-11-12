package com.github.mim1q.minecells.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CageBlock extends Block {
  public static final BooleanProperty FLIPPED = BooleanProperty.create("flipped");
  private final boolean broken;

  private static final VoxelShape SIDES_SHAPE = Shapes.or(
    Block.box(1, 0, 1, 15, 16, 2),
    Block.box(1, 0, 14, 15, 16, 15),
    Block.box(1, 0, 2, 2, 16, 14),
    Block.box(14, 0, 2, 15, 16, 14)
  );

  private static final VoxelShape BOTTOM_SHAPE = Shapes.or(
    Block.box(0, 0, 0, 16, 2, 16),
    SIDES_SHAPE
  );

  private static final VoxelShape TOP_SHAPE = Shapes.or(
    Block.box(0, 14, 0, 16, 16, 16),
    SIDES_SHAPE
  );

  public CageBlock(Properties settings, boolean broken) {
    super(settings);
    this.broken = broken;
    registerDefaultState(defaultBlockState().setValue(FLIPPED, false));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(FLIPPED);
  }

  @Override
  public void destroy(LevelAccessor world, BlockPos pos, BlockState state) {
    super.destroy(world, pos, state);
    if (broken) {
      return;
    }
    BlockPos newPos = state.getValue(FLIPPED) ? pos.below() : pos.above();
    BlockState newState = world.getBlockState(newPos);
    if (newState.getBlock() instanceof CageBlock && newState.getValue(FLIPPED) != state.getValue(FLIPPED)) {
      world.destroyBlock(newPos, true);
    }
  }

  @Override
  public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
    if (!broken) {
      BlockPos newPos = state.getValue(FLIPPED) ? pos.below() : pos.above();
      world.setBlockAndUpdate(newPos, state.setValue(FLIPPED, !state.getValue(FLIPPED)));
    }
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext ctx) {
    if (ctx.getPlayer() == null) {
      return defaultBlockState();
    }
    boolean flipped = ctx.getClickedFace() == Direction.DOWN;
    BlockPos newPos = flipped ? ctx.getClickedPos().below() : ctx.getClickedPos().above();
    BlockState secondState = ctx.getLevel().getBlockState(newPos);
    BlockState newState = defaultBlockState().setValue(FLIPPED, flipped);
    if (broken || secondState.isAir()) {
      return newState;
    }
    return null;
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return state.getValue(FLIPPED) ? TOP_SHAPE : BOTTOM_SHAPE;
  }

  @Override
  public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
    return true;
  }
}

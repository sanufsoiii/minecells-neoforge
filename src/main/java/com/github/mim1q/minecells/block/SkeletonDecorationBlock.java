package com.github.mim1q.minecells.block;

import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SkeletonDecorationBlock extends Block {

  public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
  private final boolean sitting;
  private final Block hangingBlock;

  public static final VoxelShape SHAPE = box(
    3.0, 3.0, 3.0, 13.0, 13.0, 13.0
  );

  public SkeletonDecorationBlock(Properties settings) {
    super(settings);
    this.sitting = false;
    this.hangingBlock = null;
  }

  public SkeletonDecorationBlock(Properties settings, Block hanging) {
    super(settings);
    this.sitting = true;
    this.hangingBlock = hanging;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING);
  }

  @Override
  public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
    return true;
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext ctx) {
    if (ctx.getClickedFace() == Direction.DOWN) {
      if (this.hangingBlock != null && ctx.getLevel().getBlockState(ctx.getClickedPos().offset(ctx.getClickedFace().getOpposite().getNormal())).getBlock() instanceof ChainBlock) {
        return this.hangingBlock.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
      }
    } else if (ctx.getLevel().getBlockState(ctx.getClickedPos().below()).isRedstoneConductor(ctx.getLevel(), ctx.getClickedPos().below())) {
      return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }
    return null;
  }

  @Override
  @SuppressWarnings("deprecation")
  public BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  @Override
  @SuppressWarnings("deprecation")
  public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
    if (this.sitting) {
      return state;
    }
    if (neighborPos.equals(pos.above())) {
      if (neighborState.getBlock() == Blocks.CHAIN && neighborState.getValue(ChainBlock.AXIS) == Direction.Axis.Y) {
        return state;
      }
      return Blocks.AIR.defaultBlockState();
    }
    return state;
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  @Override
  public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
    if (state.is(MineCellsBlocks.SKELETON) || state.is(MineCellsBlocks.HANGED_SKELETON)) {
      return;
    }

    float chance = 0.2F;
    if (state.is(MineCellsBlocks.ROTTING_CORPSE) || state.is(MineCellsBlocks.HANGED_ROTTING_CORPSE)) {
      chance = 0.6F;
    }
    if (random.nextFloat() <= chance) {
      Vec3 particlePos = Vec3.atCenterOf(pos).add(random.nextFloat() - 0.5F, random.nextFloat() - 0.5F, random.nextFloat() - 0.5F);
      double velY = random.nextFloat() * 0.05F;
      world.addParticle(MineCellsParticles.FLY, particlePos.x, particlePos.y, particlePos.z, 0.0D, velY, 0.0D);
    }
  }
}

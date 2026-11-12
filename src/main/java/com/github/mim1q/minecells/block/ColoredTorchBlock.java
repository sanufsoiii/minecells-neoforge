package com.github.mim1q.minecells.block;

import com.github.mim1q.minecells.util.ModelUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ColoredTorchBlock extends Block {
  public static final VoxelShape SHAPE = box(6.0D, 3.0D, 0.0D, 10.0D, 14.0D, 4.0D);
  public static final VoxelShape STANDING_SHAPE = box(6.0D, 0.0D, 6.0D, 10.0D, 11.0D, 10.0D);
  public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
  public static final BooleanProperty STANDING = BooleanProperty.create("standing");

  public ColoredTorchBlock(Properties settings) {
    super(settings);
    registerDefaultState(defaultBlockState().setValue(STANDING, false));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(FACING);
    builder.add(STANDING);
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext ctx) {
    if (ctx.getClickedFace() == Direction.DOWN) return null;
    if (ctx.getClickedFace() == Direction.UP) return defaultBlockState().setValue(STANDING, true);
    BlockPos pos = ctx.getClickedPos().offset(ctx.getClickedFace().getOpposite().getNormal());
    if (ctx.getLevel().getBlockState(pos).isFaceSturdy(ctx.getLevel(), pos, ctx.getClickedFace())) {
      return defaultBlockState().setValue(FACING, ctx.getClickedFace());
    }
    return null;
  }

  @Override
  public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
    if (state.getValue(STANDING)) {
      return direction == Direction.DOWN ? Blocks.AIR.defaultBlockState() : state;
    }
    Direction facing = state.getValue(FACING);
    if (direction == facing.getOpposite() && !neighborState.isFaceSturdy(world, pos, facing)) {
      return Blocks.AIR.defaultBlockState();
    }
    return state;
  }

  @Override
  @SuppressWarnings("deprecation")
  public BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }
  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    if (state.getValue(STANDING)) return STANDING_SHAPE;
    return ModelUtils.rotateShape(Direction.SOUTH, state.getValue(FACING), SHAPE);
  }

  @Override
  public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
    if (random.nextFloat() > 0.5f) {
      return;
    }

    Vec3 particlePos = getOffsetPos(state.getValue(STANDING), pos, state.getValue(FACING));
    world.addParticle(ParticleTypes.SMOKE, particlePos.x(), particlePos.y(), particlePos.z(), 0.0D, 0.02D, 0.0D);
  }

  public static Vec3 getOffsetPos(boolean onGround, BlockPos pos, Direction direction) {
    if (onGround) {
      return Vec3.atBottomCenterOf(pos).add(0.0D, 0.75D, 0.0D);
    }
    double x = 0.5D - 0.4D * direction.getStepX();
    double z = 0.5D - 0.4D * direction.getStepZ();
    Vec3 offset = new Vec3(x, 1.0D, z);
    return offset.add(pos.getX(), pos.getY(), pos.getZ());
  }
}

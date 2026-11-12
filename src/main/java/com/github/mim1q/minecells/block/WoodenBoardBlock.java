package com.github.mim1q.minecells.block;

import com.github.mim1q.minecells.util.ModelUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class WoodenBoardBlock extends Block {
  public static final EnumProperty<Type> TYPE = EnumProperty.create("type", Type.class);
  public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

  public static final VoxelShape SHAPE = box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 2.0D);

  public WoodenBoardBlock(Properties settings) {
    super(settings);
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(TYPE, FACING);
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext ctx) {
    Direction facing = ctx.getHorizontalDirection().getOpposite();
    BlockState stateBelow = ctx.getLevel().getBlockState(ctx.getClickedPos().below());
    if (ctx.getClickedFace() == Direction.UP && stateBelow.is(this)) {
      facing = stateBelow.getValue(FACING);
    }
    BlockState stateAbove = ctx.getLevel().getBlockState(ctx.getClickedPos().above());
    if (ctx.getClickedFace() == Direction.DOWN && stateAbove.is(this)) {
      facing = stateAbove.getValue(FACING);
    }
    return defaultBlockState().setValue(FACING, facing);
  }

  @Override
  @SuppressWarnings("deprecation")
  public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
    if (player.getItemInHand(player.getUsedItemHand()).getItem() instanceof AxeItem) {
      world.setBlockAndUpdate(pos, state.cycle(TYPE));
      return InteractionResult.SUCCESS;
    }
    return InteractionResult.PASS;
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return ModelUtils.rotateShape(Direction.SOUTH, state.getValue(FACING), SHAPE);
  }

  @Override
  @SuppressWarnings("deprecation")
  public BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  public enum Type implements StringRepresentable {
    MIDDLE("middle"),
    BOARDED("boarded"),
    TOP("top"),
    TOP_INVERTED("top_inverted"),
    BOTTOM("bottom"),
    BOTTOM_INVERTED("bottom_inverted");

    private final String name;

    Type(String name) {
      this.name = name;
    }

    @Override
    public String getSerializedName() {
      return name;
    }
  }
}

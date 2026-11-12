package com.github.mim1q.minecells.block;

import com.github.mim1q.minecells.block.blockentity.ArrowSignBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import static java.lang.Math.floorMod;
import static java.lang.Math.round;


public class ArrowSignBlock extends BaseEntityBlock {
  public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
  public static final BooleanProperty MIDDLE = BooleanProperty.create("middle");
  public static final MapCodec<ArrowSignBlock> CODEC = simpleCodec(ArrowSignBlock::new);

  public ArrowSignBlock(Properties settings) {
    super(settings);
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext ctx) {
    var direction = ctx.getClickedFace();
    if (direction.getAxis().isHorizontal()) {
      return defaultBlockState().setValue(ROTATION, direction.get2DDataValue() * 4).setValue(MIDDLE, false);
    }
    var rotation = floorMod(round(ctx.getRotation() / 22.5f) - 8, 16);
    return defaultBlockState().setValue(ROTATION, rotation).setValue(MIDDLE, true);
  }

  @Override
  protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
    if (world.isClientSide) {
      return InteractionResult.SUCCESS;
    }
    var blockEntity = world.getBlockEntity(pos);
    if (blockEntity instanceof ArrowSignBlockEntity arrowSignBlockEntity) {
      if (arrowSignBlockEntity.getItemStack().isEmpty()) {
        var itemStack = player.getItemInHand(player.getUsedItemHand());
        if (!itemStack.isEmpty()) {
          arrowSignBlockEntity.setItemStack(itemStack.copy());
          return InteractionResult.SUCCESS;
        }
      }
      arrowSignBlockEntity.cycleVerticalRotation((player.isShiftKeyDown()) ? -1 : 1);
    }
    return InteractionResult.SUCCESS;
  }

  @Override
  public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
    super.setPlacedBy(world, pos, state, placer, itemStack);
    updateChainState(world, pos, state);
  }

  @Override
  public void neighborChanged(BlockState state, Level world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
    super.neighborChanged(state, world, pos, sourceBlock, sourcePos, notify);
    updateChainState(world, pos, state);
    if (sourcePos.equals(pos.above())) {
      world.neighborChanged(pos.below(), this, pos);
    }
  }

  private static void updateChainState(Level world, BlockPos pos, BlockState state) {
    if (world.isClientSide || !state.getValue(MIDDLE)) {
      return;
    }
    var blockEntity = world.getBlockEntity(pos);
    if (blockEntity instanceof ArrowSignBlockEntity arrowSignBlockEntity) {
      var stateAbove = world.getBlockState(pos.above());
      var blockEntityAbove = world.getBlockEntity(pos.above());
      if (blockEntityAbove instanceof ArrowSignBlockEntity arrowSignBlockEntityAbove) {
        stateAbove = arrowSignBlockEntityAbove.getChainState();
      }

      var stateBelow = world.getBlockState(pos.below());

      var chainAbove = stateAbove.getBlock() instanceof ChainBlock && stateAbove.getValue(ChainBlock.AXIS) == Axis.Y;
      var chainBelow = stateBelow.getBlock() instanceof ChainBlock && stateBelow.getValue(ChainBlock.AXIS) == Axis.Y;
      var signBelow = stateBelow.getBlock() instanceof ArrowSignBlock && stateBelow.getValue(MIDDLE);

      if (signBelow || chainBelow) {
        arrowSignBlockEntity.setChainState(chainAbove ? stateAbove : Blocks.CHAIN.defaultBlockState());
        return;
      }
      arrowSignBlockEntity.setChainState(Blocks.AIR.defaultBlockState());
    }
  }

  @Override
  public BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(ROTATION, floorMod(state.getValue(ROTATION) + rotation.ordinal() * 4, 16));
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new ArrowSignBlockEntity(pos, state);
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(ROTATION, MIDDLE);
  }
}

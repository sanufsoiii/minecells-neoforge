package com.github.mim1q.minecells.block.setupblocks;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.entity.nonliving.ElevatorEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

public class ElevatorAssemblerBlock extends SetupBlock {
  public static final Property<Boolean> WAITING = BooleanProperty.create("waiting");
  public static final Property<Boolean> UNBREAKABLE = BooleanProperty.create("unbreakable");

  public static final MapCodec<ElevatorAssemblerBlock> CODEC = simpleCodec(s -> new ElevatorAssemblerBlock());

  public ElevatorAssemblerBlock() {
    super(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).destroyTime(0.5F));
    this.registerDefaultState(
      this.stateDefinition.any()
        .setValue(WAITING, false)
        .setValue(UNBREAKABLE, false)
    );
  }

  @Override
  @SuppressWarnings("deprecation")
  public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
    boolean result = this.setup(world, pos, state);
    return result ? InteractionResult.SUCCESS : InteractionResult.FAIL;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(WAITING, UNBREAKABLE);
  }

  @Override
  public boolean setup(Level world, BlockPos pos, BlockState state) {
    if (state.getValue(WAITING)) {
      return false;
    }

    int maxHeight = MineCells.COMMON_CONFIG.elevator().maxAssemblyHeight;
    int minHeight = MineCells.COMMON_CONFIG.elevator().minAssemblyHeight;
    // Search for another elevator assembler
    int minY = Math.max(world.getMinBuildHeight(), pos.getY() - maxHeight);
    int maxY = Math.min(world.getMaxBuildHeight(), pos.getY() + maxHeight);
    int second = pos.getY();
    for (int y = minY; y <= maxY; y++) {
      if (y == pos.getY()) {
        continue;
      }
      if (world.getBlockState(new BlockPos(pos.getX(), y, pos.getZ())).getBlock() instanceof ElevatorAssemblerBlock) {
        second = y;
        break;
      }
    }

    if (Math.abs(pos.getY() - second) < minHeight) {
      return false;
    }

    boolean goingUp = second < pos.getY();

    int elevatorMinY = Math.min(pos.getY(), second);
    int elevatorMaxY = Math.max(pos.getY(), second);

    Block north = world.getBlockState(pos.north()).getBlock();
    Block south = world.getBlockState(pos.south()).getBlock();

    boolean rotated = north instanceof ChainBlock && south instanceof ChainBlock;

    if (ElevatorEntity.validateShaft(world, pos.getX(), pos.getZ(), elevatorMinY, elevatorMaxY, rotated)) {
      if (!world.isClientSide()) {
        var elevator = ElevatorEntity.spawn(world, pos.getX(), pos.getZ(), elevatorMinY, elevatorMaxY, rotated, goingUp);
        world.removeBlockEntity(pos);
        world.destroyBlock(pos, false);
        world.removeBlockEntity(pos.atY(second));
        world.destroyBlock(pos.atY(second), false);
        elevator.setUnbreakable(state.getValue(UNBREAKABLE));
      }
      return true;
    }
    return false;
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  @Override
  public RenderShape getRenderShape(BlockState state) {
    return RenderShape.MODEL;
  }
}

package com.github.mim1q.minecells.block.blockentity;

import com.github.mim1q.minecells.block.setupblocks.SetupBlock;
import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class SetupBlockEntity extends MineCellsBlockEntity {

  private boolean done = false;
  public SetupBlockEntity(BlockPos pos, BlockState state) {
    super(MineCellsBlockEntities.SETUP_BLOCK_ENTITY, pos, state);
  }

  public static void tick(Level world, BlockPos pos, BlockState state, SetupBlockEntity blockEntity) {
    if (blockEntity.done || world == null || world.isClientSide()) return;
    if (world.getGameTime() % 20 == 0 && state.getBlock() instanceof SetupBlock setupBlock) {
      blockEntity.done = setupBlock.setup(world, pos, state);
    }
  }
}

package com.github.mim1q.minecells.block.setupblocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.state.BlockState;

public class BeamPlacerBlock extends SetupBlock {
  public BeamPlacerBlock(Properties settings) {
    super(settings);
  }

  public static final MapCodec<BeamPlacerBlock> CODEC = simpleCodec(BeamPlacerBlock::new);

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  @Override
  public boolean setup(Level world, BlockPos pos, BlockState state) {
    BlockState stateAbove = world.getBlockState(pos.above());
    for (int i = 0; i < 32; i++) {
      if (!tryPlace(world, pos.below(i), stateAbove)) {
        break;
      }
    }
    world.setBlockAndUpdate(pos, stateAbove);
    return true;
  }

  protected boolean tryPlace(Level world, BlockPos pos, BlockState state) {
    BlockPos[] neighbors = { pos.south(), pos.east(), pos.north(), pos.west() };
    for (BlockPos neighbor : neighbors) {
      if (!world.getBlockState(neighbor).isRedstoneConductor(world, pos)) {
        world.setBlockAndUpdate(pos, state);
        return true;
      }
    }
    return false;
  }
}

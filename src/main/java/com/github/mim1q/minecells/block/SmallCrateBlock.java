package com.github.mim1q.minecells.block;

import net.minecraft.util.Mth;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.jetbrains.annotations.Nullable;

public class SmallCrateBlock extends GroundDecorationBlock {
  private static final IntegerProperty ROTATION = IntegerProperty.create("rotation", 0, 3);

  public SmallCrateBlock(Properties settings) {
    super(settings, Shape.BLOCK_12);
  }

  @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(ROTATION);
  }

  @Nullable @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
    var rotation = 3 - Mth.positiveModulo((int) ((ctx.getRotation() + 360 - 11.25f) / 22.5f), 4);
    return defaultBlockState().setValue(ROTATION, rotation);
  }
}

package com.github.mim1q.minecells.block.fluid;

import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.registry.MineCellsFluids;
import com.github.mim1q.minecells.registry.MineCellsItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public abstract class SewageFluid extends AbstractSewageFluid {

  @Override
  public net.neoforged.neoforge.fluids.FluidType getFluidType() {
    return MineCellsFluids.SEWAGE_TYPE;
  }

  @Override
  public Fluid getFlowing() {
    return MineCellsFluids.FLOWING_SEWAGE;
  }

  @Override
  public Fluid getSource() {
    return MineCellsFluids.STILL_SEWAGE;
  }

  @Override
  public Item getBucket() {
    return MineCellsItems.SEWAGE_BUCKET;
  }

  @Override
  protected BlockState createLegacyBlock(FluidState state) {
    return MineCellsBlocks.SEWAGE.defaultBlockState().setValue(BlockStateProperties.LEVEL, getLegacyLevel(state));
  }

  public static class Flowing extends SewageFluid {
    @Override
    protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
      super.createFluidStateDefinition(builder);
      builder.add(LEVEL);
    }

    @Override
    protected int getSlopeFindDistance(LevelReader world) {
      return 15;
    }

    @Override
    public int getAmount(FluidState state) {
      return state.getValue(LEVEL);
    }

    @Override
    public boolean isSource(FluidState state) {
      return false;
    }
  }

  public static class Still extends SewageFluid {
    @Override
    protected int getSlopeFindDistance(LevelReader world) {
      return 15;
    }

    @Override
    public int getAmount(FluidState state) {
      return 8;
    }

    @Override
    public boolean isSource(FluidState state) {
      return true;
    }
  }
}

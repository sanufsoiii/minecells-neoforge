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

public abstract class AncientSewageFluid extends AbstractSewageFluid {
  @Override
  public net.neoforged.neoforge.fluids.FluidType getFluidType() {
    return MineCellsFluids.ANCIENT_SEWAGE_TYPE;
  }

  @Override
  public Fluid getFlowing() {
    return MineCellsFluids.FLOWING_ANCIENT_SEWAGE;
  }

  @Override
  public Fluid getSource() {
    return MineCellsFluids.STILL_ANCIENT_SEWAGE;
  }

  @Override
  public Item getBucket() {
    return MineCellsItems.ANCIENT_SEWAGE_BUCKET;
  }

  @Override
  protected BlockState createLegacyBlock(FluidState state) {
    return MineCellsBlocks.ANCIENT_SEWAGE.defaultBlockState().setValue(BlockStateProperties.LEVEL, getLegacyLevel(state));
  }

  public static class Flowing extends AncientSewageFluid {
    @Override
    protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
      super.createFluidStateDefinition(builder);
      builder.add(LEVEL);
    }

    @Override
    public int getAmount(FluidState state) {
      return state.getValue(LEVEL);
    }

    @Override
    public boolean isSource(FluidState state) {
      return false;
    }

    @Override
    protected int getSlopeFindDistance(LevelReader world) {
      return 15;
    }
  }

  public static class Still extends AncientSewageFluid {
    @Override
    public int getAmount(FluidState state) {
      return 8;
    }

    @Override
    public boolean isSource(FluidState state) {
      return true;
    }

    @Override
    protected int getSlopeFindDistance(LevelReader world) {
      return 15;
    }
  }
}

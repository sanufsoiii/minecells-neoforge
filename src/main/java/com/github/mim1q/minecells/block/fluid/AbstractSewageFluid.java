package com.github.mim1q.minecells.block.fluid;

import com.github.mim1q.minecells.registry.MineCellsFluids;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public abstract class AbstractSewageFluid extends FlowingFluid {

  @Override
  public boolean isSame(Fluid fluid) {
    return fluid == this.getSource() || fluid == this.getFlowing();
  }

  @Override
  protected boolean canConvertToSource(Level world) {
    return false;
  }

  @Override
  protected void beforeDestroyingBlock(LevelAccessor world, BlockPos pos, BlockState state) {
    final BlockEntity blockEntity = state.hasBlockEntity() ? world.getBlockEntity(pos) : null;
    Block.dropResources(state, world, pos, blockEntity);
  }

  protected boolean canBeReplacedWith(FluidState fluidState, BlockGetter blockView, BlockPos blockPos, Fluid fluid, Direction direction) {
    return false;
  }

  @Override
  protected int getDropOff(LevelReader worldView) {
    return 1;
  }

  @Override
  public int getTickDelay(LevelReader worldView) {
    return 5;
  }

  @Override
  protected float getExplosionResistance() {
    return 100.0F;
  }

  @Override
  protected void animateTick(Level world, BlockPos pos, FluidState state, RandomSource random) {
    super.animateTick(world, pos, state, random);

    if (!world.getFluidState(pos.above()).isEmpty()) return;
    if (random.nextFloat() > 0.05) return;
    int color = state.is(MineCellsFluids.FLOWING_ANCIENT_SEWAGE) || state.is(MineCellsFluids.STILL_ANCIENT_SEWAGE)
      ? 0xebc331
      : 0x68dc47;
    world.addParticle(
      MineCellsParticles.RISING_BUBBLE.get(color),
      pos.getX() + random.nextDouble(),
      pos.getY() + state.getAmount() * 0.125 - random.nextDouble() * 0.2,
      pos.getZ() + random.nextDouble(),
      0.0, 0.05 + random.nextDouble() * 0.02, 0.0
    );
  }
}

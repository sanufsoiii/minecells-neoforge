package com.github.mim1q.minecells.block.blockentity;

import com.github.mim1q.minecells.block.BarrierControllerBlock;
import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BarrierControllerBlockEntity extends BlockEntity {
  private boolean wasOpen = false;
  public AnimationProperty openProgress = new AnimationProperty(0F, MathUtils::easeOutBounce);

  public BarrierControllerBlockEntity(BlockPos pos, BlockState state) {
    super(MineCellsBlockEntities.BARRIER_CONTROLLER, pos, state);
  }

  public void tick(Level world, BlockPos pos, BlockState state) {
    var open = state.getValue(BarrierControllerBlock.OPEN);
    if (world.isClientSide) {
      if (open != wasOpen) {
        wasOpen = open;
        openProgress.setupTransitionTo(
          open ? 1F : 0F,
          open ? 40F : 10F
        );
        world.playLocalSound(
          pos.getX(), pos.getY(), pos.getZ(),
          open ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE,
          SoundSource.BLOCKS,
          1.0F,
          1.0F,
          false
        );
      }
      return;
    }

    var block = state.getBlock();
    if (world.getGameTime() % 20 == 0 && block instanceof BarrierControllerBlock controller) {
      var shouldBeOpen = controller.shouldBeOpen(world, pos, state);
      world.setBlockAndUpdate(pos, state.setValue(BarrierControllerBlock.OPEN, shouldBeOpen));
    }
  }
}

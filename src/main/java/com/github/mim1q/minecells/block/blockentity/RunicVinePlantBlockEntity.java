package com.github.mim1q.minecells.block.blockentity;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.RunicVinePlantBlock;
import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.registry.MineCellsItems;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import static com.github.mim1q.minecells.block.RunicVinePlantBlock.ACTIVATED;

public class RunicVinePlantBlockEntity extends MineCellsBlockEntity {
  private static final String REQUIRED_MESSAGE = "block.minecells.runic_vine_plant.message";
  private static final ResourceLocation ADVANCEMENT_ID = MineCells.createId("vine_rune");
  private static final int MAX_BLOCKS_ABOVE = 24;

  private int usedTicks = 0;
  private int blocksAbove = 0;
  public final AnimationProperty wobble = new AnimationProperty(0.0F, MathUtils::easeInOutQuad);


  public RunicVinePlantBlockEntity(BlockPos pos, BlockState state) {
    super(MineCellsBlockEntities.RUNIC_VINE_PLANT, pos, state);
  }

  private void tick(Level world, BlockPos pos, BlockState state) {
    if (world.isClientSide()) {
      usedTicks = Math.max(0, usedTicks - 1);
      if (usedTicks >= MAX_BLOCKS_ABOVE - 2) {
        wobble.setupTransitionTo(1.0F, 2.0F);
      } else {
        wobble.setupTransitionTo(0.0F, 5.0F);
      }
      return;
    }
    if (blocksAbove > 0 && blocksAbove < MAX_BLOCKS_ABOVE && world.getGameTime() % 2 == 0) {
      BlockPos posAbove = pos.above(blocksAbove);
      BlockState stateAbove = world.getBlockState(posAbove);
      BlockState stateBelow = world.getBlockState(posAbove.below());
      if (
        (stateAbove.isAir() || stateAbove.is(MineCellsBlocks.RUNIC_VINE_STONE))
          && (stateBelow.is(MineCellsBlocks.RUNIC_VINE_PLANT) || stateBelow.is(MineCellsBlocks.RUNIC_VINE))
      ) {
        world.playSound(null, posAbove, SoundEvents.WET_GRASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        Vec3 particlePos = Vec3.atCenterOf(posAbove);
        ((ServerLevel) world).sendParticles(RunicVinePlantBlock.PARTICLE, particlePos.x(), particlePos.y(), particlePos.z(), 10, 0.25D, 0.5D, 0.25D, 0.01D);
        world.destroyBlock(posAbove, false);
        world.setBlockAndUpdate(posAbove, MineCellsBlocks.RUNIC_VINE.defaultBlockState());
        blocksAbove++;
      } else {
        blocksAbove = 0;
      }
    }
  }

  public static void tick(Level world, BlockPos pos, BlockState state, RunicVinePlantBlockEntity blockEntity) {
    blockEntity.tick(world, pos, state);
  }

  public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player) {
    usedTicks = MAX_BLOCKS_ABOVE;
    world.playSound(null, pos, SoundEvents.WET_GRASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
    if (state.getValue(ACTIVATED) || world.isClientSide) {
      return InteractionResult.SUCCESS;
    }
    if (player.getItemInHand(player.getUsedItemHand()).is(MineCellsItems.VINE_RUNE)) {
      player.getItemInHand(player.getUsedItemHand()).hurtAndBreak(1, (ServerLevel) world, (ServerPlayer) player, (user) -> {
      });
      blocksAbove = 1;
      world.setBlockAndUpdate(pos, state.setValue(ACTIVATED, true));
      var advancement = ((ServerLevel) world).getServer().getAdvancements().get(ADVANCEMENT_ID);
      ((ServerPlayer) player).getAdvancements().award(advancement, "vine_rune");
    } else {
      player.displayClientMessage(Component.translatable(REQUIRED_MESSAGE), true);
    }
    return InteractionResult.SUCCESS;
  }
}

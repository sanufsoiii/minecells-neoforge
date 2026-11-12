package com.github.mim1q.minecells.registry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Replacement for Fabric's StrippableBlockRegistry: axe stripping of Mine Cells logs and wood,
 * keeping the AXIS property like vanilla stripping does.
 */
public final class MineCellsStrippables {
  private static final Map<Block, Block> STRIPPABLES = new HashMap<>();

  private MineCellsStrippables() {
  }

  public static void register(Block input, Block stripped) {
    if (!input.defaultBlockState().hasProperty(RotatedPillarBlock.AXIS)) {
      throw new IllegalArgumentException("Input block is missing required 'AXIS' property!");
    }
    if (!stripped.defaultBlockState().hasProperty(RotatedPillarBlock.AXIS)) {
      throw new IllegalArgumentException("Stripped block is missing required 'AXIS' property!");
    }
    STRIPPABLES.put(input, stripped);
  }

  public static void onToolModification(BlockEvent.BlockToolModificationEvent event) {
    if (event.getItemAbility() != ItemAbilities.AXE_STRIP) return;
    var state = event.getState();
    var stripped = STRIPPABLES.get(state.getBlock());
    if (stripped == null) return;
    event.setFinalState(stripped.defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS)));
  }
}

package com.github.mim1q.minecells.block;

import com.github.mim1q.minecells.MineCells;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class MineCellsBlockTags {
  public static final TagKey<Block> CONJUNCTIVIUS_BREAKABLE = TagKey.create(Registries.BLOCK, MineCells.createId("conjunctivius_breakable"));
  public static final TagKey<Block> ELEVATOR_CHAINS = TagKey.create(Registries.BLOCK, MineCells.createId("elevator_chains"));
  public static final TagKey<Block> TREE_ROOT_REPLACEABLE = TagKey.create(Registries.BLOCK, MineCells.createId("tree_root_replaceable"));
  public static final TagKey<Block> RETURN_STONE_TARGETS = TagKey.create(Registries.BLOCK, MineCells.createId("return_stone_targets"));
}

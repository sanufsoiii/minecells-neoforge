package com.github.mim1q.minecells.registry.featureset;

import com.github.mim1q.minecells.block.HangingLeavesBlock;
import com.github.mim1q.minecells.block.WallLeavesBlock;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

import static com.github.mim1q.minecells.registry.MineCellsBlocks.wallLeafOffset;

public class LeavesSet extends FeatureSet {
  public final LeavesBlock leaves = registerBlockWithItem(name + "_leaves", new LeavesBlock(defaultBlockSettings()));
  public final WallLeavesBlock wallLeaves = registerBlockWithItem(name + "_wall_leaves", new WallLeavesBlock(wallLeafOffset(defaultBlockSettings()).noCollission().replaceable().instabreak()));
  public final HangingLeavesBlock hangingLeaves = registerBlockWithItem(name + "_hanging_leaves", new HangingLeavesBlock(defaultBlockSettings().noCollission().replaceable().instabreak()));

  private final List<ItemStack> stacks = Stream.of(leaves, wallLeaves, hangingLeaves).map(b -> b.asItem().getDefaultInstance()).toList();

  public LeavesSet(ResourceLocation identifier, Supplier<Item.Properties> defaultItemSettings, Supplier<BlockBehaviour.Properties> defaultBlockSettings) {
    super(identifier, defaultItemSettings, defaultBlockSettings);
  }

  @Override
  public List<ItemStack> getStacks() {
    return stacks;
  }
}

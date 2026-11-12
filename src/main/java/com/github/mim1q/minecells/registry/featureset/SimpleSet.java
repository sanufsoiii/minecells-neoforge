package com.github.mim1q.minecells.registry.featureset;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class SimpleSet extends FeatureSet {
  public final Block block;
  public final StairBlock stairs;
  public final SlabBlock slab = registerBlockWithItem(name + "_slab", new SlabBlock(defaultBlockSettings().noOcclusion()));

  private final List<ItemStack> stacks;

  public SimpleSet(ResourceLocation identifier, String baseSuffix, Supplier<Item.Properties> defaultItemSettings, Supplier<BlockBehaviour.Properties> defaultBlockSettings) {
    super(identifier, defaultItemSettings, defaultBlockSettings);
    block  = registerBlockWithItem(name + baseSuffix, new Block(defaultBlockSettings.get()));
    stairs = registerBlockWithItem(name + "_stairs", new StairBlock(block.defaultBlockState(), defaultBlockSettings.get()));
    stacks = Stream.of(block, stairs, slab).map(b -> b.asItem().getDefaultInstance()).toList();
  }

  @Override
  public List<ItemStack> getStacks() {
    return stacks;
  }
}

package com.github.mim1q.minecells.registry.featureset;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class StoneSet extends FeatureSet {
  public final BlockSetType blockSetType;
  public final Block block;
  public final StairBlock stairs;
  public final SlabBlock slab = registerBlockWithItem(name + "_slab", new SlabBlock(defaultBlockSettings().noOcclusion()));
  public final WallBlock wall = registerBlockWithItem(name + "_wall", new WallBlock(defaultBlockSettings()));

  private final List<ItemStack> stacks;

  public StoneSet(ResourceLocation identifier, String baseSuffix, Supplier<Item.Properties> defaultItemSettings, Supplier<BlockBehaviour.Properties> defaultBlockSettings) {
    super(identifier, defaultItemSettings, defaultBlockSettings);
    blockSetType = new BlockSetType(identifier.getPath());
    block = registerBlockWithItem(name + baseSuffix, new Block(defaultBlockSettings()));
    stairs = registerBlockWithItem(name + "_stairs", new StairBlock(block.defaultBlockState(), defaultBlockSettings()));
    stacks = Stream.of(
      block, stairs, slab, wall
    ).map(b -> b.asItem().getDefaultInstance()).toList();
  }

  public List<Block> getBlocks() {
    return List.of(block, stairs, slab, wall);
  }

  @Override
  public List<ItemStack> getStacks() {
    return stacks;
  }
}

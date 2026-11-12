package com.github.mim1q.minecells.registry.featureset;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class FullStoneSet extends StoneSet {
  public final ButtonBlock button = registerBlockWithItem(name + "_button", new ButtonBlock(blockSetType, 10, defaultBlockSettings().noCollission()));
  public final PressurePlateBlock pressurePlate = registerBlockWithItem(name + "_pressure_plate", new PressurePlateBlock(blockSetType, defaultBlockSettings().noCollission()));

  private final List<ItemStack> stacks = Stream.of(
    block, stairs, slab, wall, pressurePlate, button
  ).map(b -> b.asItem().getDefaultInstance()).toList();

  public FullStoneSet(
    ResourceLocation identifier,
    String baseSuffix,
    Supplier<Item.Properties> defaultItemSettings,
    Supplier<BlockBehaviour.Properties> defaultBlockSettings
  ) {
    super(identifier, baseSuffix, defaultItemSettings, defaultBlockSettings);
  }

  @Override
  public List<ItemStack> getStacks() {
    return stacks;
  }
}

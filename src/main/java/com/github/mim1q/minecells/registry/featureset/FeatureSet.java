package com.github.mim1q.minecells.registry.featureset;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

abstract class FeatureSet {
  protected final Supplier<Item.Properties> defaultItemSettings;
  protected final Supplier<BlockBehaviour.Properties> defaultBlockSettings;
  protected final String name;
  protected final String namespace;

  public FeatureSet(
    ResourceLocation identifier,
    Supplier<Item.Properties> defaultItemSettings,
    Supplier<BlockBehaviour.Properties> defaultBlockSettings
  ) {
    this.defaultItemSettings = defaultItemSettings;
    this.defaultBlockSettings = defaultBlockSettings;
    this.name = identifier.getPath();
    this.namespace = identifier.getNamespace();
  }

  protected ResourceLocation id(String name) { return ResourceLocation.fromNamespaceAndPath(namespace, name); }

  protected <I extends Item> I registerItem(String name, I item) {
    return Registry.register(BuiltInRegistries.ITEM, id(name), item);
  }

  protected <B extends Block> B registerBlock(String name, B block) {
    return Registry.register(BuiltInRegistries.BLOCK, id(name), block);
  }

  protected <B extends Block> B registerBlockWithItem(String name, B block) {
    registerItem(name, new BlockItem(block, defaultItemSettings.get()));
    return registerBlock(name, block);
  }

  protected Item.Properties defaultItemSettings() {
    return defaultItemSettings.get();
  }

  protected BlockBehaviour.Properties defaultBlockSettings() {
    return defaultBlockSettings.get();
  }

  public abstract List<ItemStack> getStacks();
}
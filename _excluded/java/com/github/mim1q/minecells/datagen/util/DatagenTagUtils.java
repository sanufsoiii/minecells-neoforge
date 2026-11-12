package com.github.mim1q.minecells.datagen.util;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public interface DatagenTagUtils extends DatagenUtils {
  default void addBlockTag(TagKey<Block> tag, Consumer<FabricTagProvider<Block>.FabricTagBuilder> consumer) {
    getInitializers().tags().block(tag, consumer);
  }

  default void addBlockTag(TagKey<Block> tag, List<Block> blocks) {
    getInitializers().tags().block(tag, t -> t.add(blocks.toArray(Block[]::new)));
  }

  default void addBlockTag(TagKey<Block> tag, Block... blocks) {
    getInitializers().tags().block(tag, t -> t.add(blocks));
  }

  default void addItemTag(TagKey<Item> tag, Consumer<FabricTagProvider<Item>.FabricTagBuilder> consumer) {
    getInitializers().tags().item(tag, consumer);
  }

  default void addItemTag(TagKey<Item> tag, ItemLike... items) {
    getInitializers().tags().item(tag, t -> t.add(Arrays.stream(items).map(ItemLike::asItem).toArray(Item[]::new)));
  }

  default void addItemTag(TagKey<Item> tag, List<ItemStack> stacks) {
    getInitializers().tags().item(tag, t -> t.add(stacks.stream().map(ItemStack::getItem).toArray(Item[]::new)));
  }

  default void addBlockEntityTag(TagKey<BlockEntityType<?>> tag, Consumer<FabricTagProvider<BlockEntityType<?>>.FabricTagBuilder> consumer) {
    getInitializers().tags().blockEntity(tag, consumer);
  }

  default void addBlockEntityTag(TagKey<BlockEntityType<?>> tag, BlockEntityType<?>... blockEntities) {
    getInitializers().tags().blockEntity(tag, t -> t.add(blockEntities));
  }

  default void addFluidTag(TagKey<Fluid> tag, Consumer<FabricTagProvider<Fluid>.FabricTagBuilder> consumer) {
    getInitializers().tags().fluid(tag, consumer);
  }

  default void addFluidTag(TagKey<Fluid> tag, Fluid... fluids) {
    getInitializers().tags().fluid(tag, t -> t.add(fluids));
  }

  default void addEnchantmentTag(TagKey<Enchantment> tag, Consumer<FabricTagProvider<Enchantment>.FabricTagBuilder> consumer) {
    getInitializers().tags().enchantment(tag, consumer);
  }

  default void addEnchantmentTag(TagKey<Enchantment> tag, Enchantment... enchantments) {
    getInitializers().tags().enchantment(tag, t -> t.add(enchantments));
  }

  default void addEntityTag(TagKey<EntityType<?>> tag, Consumer<FabricTagProvider<EntityType<?>>.FabricTagBuilder> consumer) {
    getInitializers().tags().entity(tag, consumer);
  }

  default void addEntityTag(TagKey<EntityType<?>> tag, EntityType<?>... entities) {
    getInitializers().tags().entity(tag, t -> t.add(entities));
  }
}

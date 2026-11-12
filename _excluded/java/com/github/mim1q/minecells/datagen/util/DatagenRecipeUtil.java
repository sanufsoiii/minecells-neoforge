package com.github.mim1q.minecells.datagen.util;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.world.level.ItemLike;

public interface DatagenRecipeUtil extends DatagenUtils {
  default void addStonecutterRecipe(ItemLike from, ItemLike to, int count) {
    getInitializers().recipe().add(it -> {
      FabricRecipeProvider.stonecutterResultFromBase(it, RecipeCategory.BUILDING_BLOCKS, to, from, count);
    });
  }
}

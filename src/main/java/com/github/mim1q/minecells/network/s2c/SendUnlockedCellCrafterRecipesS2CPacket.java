package com.github.mim1q.minecells.network.s2c;

import com.github.mim1q.minecells.recipe.CellForgeRecipe;
import com.github.mim1q.minecells.registry.MineCellsRecipeTypes;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;

public record SendUnlockedCellCrafterRecipesS2CPacket(
  Map<ResourceLocation, Boolean> requiredAdvancements
) {
  public SendUnlockedCellCrafterRecipesS2CPacket(ServerPlayer player) {
    this(
      getRecipesWithUnlockStatus(
        player,
        player.server.getRecipeManager().getAllRecipesFor(MineCellsRecipeTypes.CELL_FORGE_RECIPE_TYPE)
      )
    );
  }

  private static Map<ResourceLocation, Boolean> getRecipesWithUnlockStatus(ServerPlayer player, List<RecipeHolder<CellForgeRecipe>> recipes) {
    var recipesMap = new HashMap<ResourceLocation, Boolean>();
    for (var recipeEntry : recipes) {
      var recipe = recipeEntry.value();
      var isUnlocked = (recipe.requiredAdvancement().map(it -> {
        var advancementEntry = player.server.getAdvancements().get(it);
        return advancementEntry == null || player.getAdvancements().getOrStartProgress(advancementEntry).isDone();
      }));
      recipesMap.put(recipeEntry.id(), isUnlocked.orElse(true));
    }
    return recipesMap;
  }
}

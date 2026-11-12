package com.github.mim1q.minecells.compat.emi;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.SpikesBlock;
import com.github.mim1q.minecells.recipe.CellForgeRecipe;
import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.registry.MineCellsItems;
import com.github.mim1q.minecells.registry.MineCellsRecipeTypes;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.EmiWorldInteractionRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import static com.github.mim1q.minecells.block.SpikesBlock.BLOODY;

public class MineCellsEmiPlugin implements EmiPlugin {
  public static final ResourceLocation CELL_CRAFTER_ID = MineCells.createId("cell_crafter");

  public static final EmiRecipeCategory CELL_CRAFTER_CATEGORY = new EmiRecipeCategory(
    CELL_CRAFTER_ID, EmiStack.of(MineCellsBlocks.CELL_CRAFTER)
  );

  @Override
  public void register(EmiRegistry registry) {
    registry.addCategory(CELL_CRAFTER_CATEGORY);
    registry.addWorkstation(
      CELL_CRAFTER_CATEGORY,
      EmiIngredient.of(Ingredient.of(MineCellsBlocks.CELL_CRAFTER))
    );

    var recipes = registry.getRecipeManager()
      .getAllRecipesFor(MineCellsRecipeTypes.CELL_FORGE_RECIPE_TYPE)
      .stream()
      .map(RecipeHolder::value)
      .sorted(Comparator
        .comparingInt((CellForgeRecipe a) -> a.category().ordinal())
        .thenComparing((a, b) -> b.priority() - a.priority()))
      .toList();

    for (var recipe : recipes) {
      registry.addRecipe(
        new EmiCellCrafterRecipeDisplay(recipe)
      );
    }

    registry.addRecipe(
      EmiWorldInteractionRecipe.builder()
        .id(MineCells.createId("blood_bottle"))
        .leftInput(new EmiBlockIngredient(MineCellsBlocks.SPIKES.defaultBlockState()
          .setValue(BLOODY, true)
          .setValue(SpikesBlock.FACING, Direction.UP)
        ))
        .rightInput(EmiIngredient.of(Ingredient.of(Items.GLASS_BOTTLE)), false)
        .output(EmiStack.of(MineCellsItems.BLOOD_BOTTLE))
        .build()
    );
  }
}

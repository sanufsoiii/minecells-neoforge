package com.github.mim1q.minecells.mixin.client;

import com.github.mim1q.minecells.client.gui.toast.CellCrafterRecipeToast;
import com.github.mim1q.minecells.client.render.misc.AdvancementHintRenderer;
import com.github.mim1q.minecells.registry.MineCellsRecipeTypes;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldSessionTelemetryManager.class)
public class WorldSessionMixin {
  @Inject(method = "onAdvancementDone", at = @At("HEAD"))
  void minecells$onAdvancementMade(Level world, AdvancementHolder advancement, CallbackInfo ci) {
    AdvancementHintRenderer.setAdvancementRendered(advancement.id(), false);

    // Display toasts for unlocked Cell Crafter recipes
    var allRecipes = world.getRecipeManager().getAllRecipesFor(MineCellsRecipeTypes.CELL_FORGE_RECIPE_TYPE);
    var recipes = allRecipes.stream()
      .map(RecipeHolder::value)
      .filter(
        recipe -> recipe.requiredAdvancement()
          .map(it -> advancement.id().equals(it))
          .orElse(false)
      );
    recipes.forEach(recipe -> Minecraft.getInstance().getToasts().addToast(new CellCrafterRecipeToast(recipe)));
  }

  @Inject(method = "worldSessionStart", at = @At("HEAD"))
  void minecells$onLoad(CallbackInfo ci) {
    AdvancementHintRenderer.resetAdvancements();
  }
}

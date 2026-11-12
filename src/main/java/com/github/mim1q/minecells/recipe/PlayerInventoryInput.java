package com.github.mim1q.minecells.recipe;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record PlayerInventoryInput(
  Inventory inventory
) implements RecipeInput {
  @Override
  public ItemStack getItem(int slot) {
    return inventory.getItem(slot);
  }

  @Override
  public int size() {
    return inventory.getContainerSize();
  }
}

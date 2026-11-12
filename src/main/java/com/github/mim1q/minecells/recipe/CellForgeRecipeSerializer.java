package com.github.mim1q.minecells.recipe;

import com.github.mim1q.minecells.MineCells;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class CellForgeRecipeSerializer implements RecipeSerializer<CellForgeRecipe> {
  public static final CellForgeRecipeSerializer INSTANCE = new CellForgeRecipeSerializer();

  @Override
  public MapCodec<CellForgeRecipe> codec() {
    return CellForgeRecipe.CODEC;
  }

  @Override
  public StreamCodec<RegistryFriendlyByteBuf, CellForgeRecipe> streamCodec() {
    return CellForgeRecipe.STREAM_CODEC;
  }
}

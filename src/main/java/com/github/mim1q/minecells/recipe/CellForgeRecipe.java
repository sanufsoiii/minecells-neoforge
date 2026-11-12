package com.github.mim1q.minecells.recipe;

import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.registry.MineCellsItems;
import com.github.mim1q.minecells.registry.MineCellsRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public record CellForgeRecipe(
  ResourceLocation id,
  Map<Item, Integer> ingredients,
  ItemStack output,
  Optional<ResourceLocation> requiredAdvancement,
  int priority,
  Category category
) implements Recipe<PlayerInventoryInput> {

  public static final MapCodec<CellForgeRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
    Codec.unboundedMap(BuiltInRegistries.ITEM.byNameCodec(), Codec.INT).fieldOf("input").forGetter(CellForgeRecipe::ingredients),
    ItemStack.OPTIONAL_CODEC.fieldOf("output").forGetter(CellForgeRecipe::output),
    ResourceLocation.CODEC.optionalFieldOf("advancement").forGetter(CellForgeRecipe::requiredAdvancement),
    Codec.INT.optionalFieldOf("priority", 0).forGetter(CellForgeRecipe::priority),
    StringRepresentable.fromEnum(Category::values).optionalFieldOf("category", Category.OTHER).forGetter(CellForgeRecipe::category)
  ).apply(instance, CellForgeRecipe::create));

  public static final StreamCodec<RegistryFriendlyByteBuf, CellForgeRecipe> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

  @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
  private static CellForgeRecipe create(
    Map<Item, Integer> ingredients,
    ItemStack output,
    Optional<ResourceLocation> requiredAdvancement,
    int priority,
    Category category
  ) {
    return new CellForgeRecipe(null, ingredients, output, requiredAdvancement, priority, category);
  }

  public CellForgeRecipe withId(ResourceLocation newId) {
    return new CellForgeRecipe(newId, ingredients, output, requiredAdvancement, priority, category);
  }

  @Override
  public boolean matches(PlayerInventoryInput input, Level world) {
    var inventory = input.inventory();
    for (var ingredient : ingredients.entrySet()) {
      if (inventory.countItem(ingredient.getKey()) < ingredient.getValue()) return false;
    }
    return true;
  }

  @Override
  public ItemStack assemble(PlayerInventoryInput input, HolderLookup.Provider lookup) {
    var inventory = input.inventory();

    for (var ingredient : ingredients.entrySet()) {
      if (inventory.countItem(ingredient.getKey()) < ingredient.getValue()) return null;
      inventory.clearOrCountMatchingItems(stack -> stack.is(ingredient.getKey()), ingredient.getValue(), inventory);
    }
    return output.copy();
  }

  @Override
  public boolean canCraftInDimensions(int width, int height) {
    return true;
  }

  @Override
  public ItemStack getResultItem(HolderLookup.Provider registriesLookup) {
    return output;
  }

  @Override
  public NonNullList<Ingredient> getIngredients() {
    return NonNullList.of(Ingredient.EMPTY,
      ingredients.entrySet().stream().map(entry -> {
        var stack = new ItemStack(entry.getKey());
        stack.setCount(entry.getValue());
        return Ingredient.of(stack);
      }).toArray(Ingredient[]::new));
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return CellForgeRecipeSerializer.INSTANCE;
  }

  @Override
  public RecipeType<?> getType() {
    return MineCellsRecipeTypes.CELL_FORGE_RECIPE_TYPE;
  }

  @Override
  public boolean isSpecial() {
    return true;
  }

  public enum Category implements StringRepresentable {
    GEAR("gear", MineCellsItems.BLOOD_SWORD),
    DECORATION("decoration", MineCellsBlocks.KINGS_CREST_FLAG),
    OTHER("other", MineCellsItems.RESET_RUNE);

    private final String name;
    public final Item displayItem;
    private final String translationKey;

    Category(String name, ItemLike displayItem) {
      this.name = name;
      this.displayItem = displayItem.asItem();
      this.translationKey = "block.minecells.cell_crafter.category." + name;
    }

    @Override
    public String getSerializedName() {
      return name;
    }

    public Component getName() {
      return Component.translatable(translationKey);
    }
  }
}

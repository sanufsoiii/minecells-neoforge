package com.github.mim1q.minecells.datagen.util;

import com.github.mim1q.minecells.datagen.util.specific.CellCrafterRecipeProvider;
import com.github.mim1q.minecells.recipe.CellForgeRecipe;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator.Pack;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.*;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider.FabricTagBuilder;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.github.mim1q.minecells.datagen.util.DatagenModelUtils.getItemId;

public abstract class AllDatagenUtils implements
  DataGeneratorEntrypoint,
  DatagenBlockSetUtils {

  public abstract void initialize();

  private InitializerHolder initializers = InitializerHolder.createEmpty();

  @Override
  public InitializerHolder getInitializers() {
    return initializers;
  }

  @Override
  public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
    this.initializers = InitializerHolder.createEmpty();
    initialize();

    var pack = fabricDataGenerator.createPack();

    pack.addProvider(Models::new);
    pack.addProvider(Recipe::new);
    pack.addProvider(CellCrafterRecipes::new);

    // Loot tables
    List.of(
      LootContextParamSets.EMPTY, LootContextParamSets.CHEST, LootContextParamSets.COMMAND, LootContextParamSets.SELECTOR,
      LootContextParamSets.FISHING, LootContextParamSets.ENTITY, LootContextParamSets.EQUIPMENT, LootContextParamSets.ARCHAEOLOGY,
      LootContextParamSets.GIFT, LootContextParamSets.PIGLIN_BARTER, LootContextParamSets.VAULT, LootContextParamSets.ADVANCEMENT_REWARD,
      LootContextParamSets.ADVANCEMENT_ENTITY, LootContextParamSets.ADVANCEMENT_LOCATION, LootContextParamSets.BLOCK_USE,
      LootContextParamSets.ALL_PARAMS,
      LootContextParamSets.BLOCK, LootContextParamSets.SHEARING, LootContextParamSets.ENCHANTED_DAMAGE,
      LootContextParamSets.ENCHANTED_ITEM,
      LootContextParamSets.ENCHANTED_LOCATION, LootContextParamSets.ENCHANTED_ENTITY, LootContextParamSets.HIT_BLOCK
    ).forEach(it -> pack.addProvider(createOtherLootTable(it)));

    pack.addProvider(BlockLootTable::new);

    // Tags
    pack.addProvider(BlockTags::new);
    pack.addProvider(ItemTags::new);
    pack.addProvider(FluidTags::new);
    pack.addProvider(EntityTags::new);
    pack.addProvider(BlockEntityTags::new);
    pack.addProvider(EnchantmentTags::new);

    // Advancements
    pack.addProvider(Advancement::new);
  }

  private class Models extends FabricModelProvider {
    public Models(FabricDataOutput output) {
      super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockStateModelGenerator) {
      getInitializers().blockState().forEach(it -> it.accept(blockStateModelGenerator));
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerator) {
      getInitializers().itemModel().forEach(it -> it.accept(itemModelGenerator));
    }
  }

  private class Recipe extends FabricRecipeProvider {
    public Recipe(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
      super(output, registriesFuture);
    }

    @Override
    public void buildRecipes(RecipeOutput exporter) {
      getInitializers().recipe().forEach(it -> it.accept(exporter));
    }
  }

  private class BlockLootTable extends FabricBlockLootTableProvider {
    protected BlockLootTable(
      FabricDataOutput dataOutput,
      CompletableFuture<HolderLookup.Provider> registryLookup
    ) {
      super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {
      getInitializers().blockLootTable().forEach(it -> it.accept(this));
    }
  }

  private FabricDataGenerator.Pack.RegistryDependentFactory<SimpleFabricLootTableProvider> createOtherLootTable(
    LootContextParamSet type
  ) {
    return (output, registryLookup) -> new OtherLootTable(output, registryLookup, type);
  }

  private class OtherLootTable extends SimpleFabricLootTableProvider {
    public OtherLootTable(
      FabricDataOutput output,
      CompletableFuture<HolderLookup.Provider> registryLookup,
      LootContextParamSet lootContextType
    ) {
      super(output, registryLookup, lootContextType);
    }

    @Override
    public void generate(BiConsumer<ResourceKey<net.minecraft.world.level.storage.loot.LootTable>, net.minecraft.world.level.storage.loot.LootTable.Builder> lootTableBiConsumer) {
      var list = getInitializers().otherLootTable().get(lootContextType);
      if (list != null) {
        list.forEach(it -> it.accept(lootTableBiConsumer));
      }
    }
  }

  private class Advancement extends FabricAdvancementProvider {
    protected Advancement(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
      super(output, registryLookup);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider registryLookup, Consumer<AdvancementHolder> consumer) {
      getInitializers().advancements().forEach(consumer);
    }
  }

  private static <T> void configureTags(
    Function<TagKey<T>, FabricTagProvider<T>.FabricTagBuilder> provider,
    Map<TagKey<T>, List<Consumer<FabricTagProvider<T>.FabricTagBuilder>>> map
  ) {
    map.forEach((tag, values) -> {
      var builder = provider.apply(tag);
      values.forEach(it -> it.accept(builder));
    });
  }

  private class BlockTags extends FabricTagProvider.BlockTagProvider {
    public BlockTags(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
      super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
      configureTags(this::getOrCreateTagBuilder, getInitializers().tags().blockTags);
    }
  }

  private class ItemTags extends FabricTagProvider.ItemTagProvider {
    public ItemTags(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
      super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
      configureTags(this::getOrCreateTagBuilder, getInitializers().tags().itemTags);
    }
  }

  private class BlockEntityTags extends FabricTagProvider.BlockEntityTypeTagProvider {
    public BlockEntityTags(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
      super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
      configureTags(this::getOrCreateTagBuilder, getInitializers().tags().blockEntityTags);
    }
  }

  private class FluidTags extends FabricTagProvider.FluidTagProvider {
    public FluidTags(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
      super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
      configureTags(this::getOrCreateTagBuilder, getInitializers().tags().fluidTags);
    }
  }

  private class EnchantmentTags extends FabricTagProvider.EnchantmentTagProvider {
    public EnchantmentTags(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
      super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
      configureTags(this::getOrCreateTagBuilder, getInitializers().tags().enchantmentTags);
    }
  }

  private class EntityTags extends FabricTagProvider.EntityTypeTagProvider {
    public EntityTags(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
      super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
      configureTags(this::getOrCreateTagBuilder, getInitializers().tags().entityTags);
    }
  }

  private class CellCrafterRecipes extends CellCrafterRecipeProvider {
    protected CellCrafterRecipes(
      FabricDataOutput dataOutput,
      CompletableFuture<HolderLookup.Provider> registriesFuture
    ) {
      super(dataOutput, registriesFuture);
    }

    @Override
    protected void configure(BiConsumer<ResourceLocation, CellForgeRecipe> provider, HolderLookup.Provider lookup) {
      getInitializers().cellCrafterRecipes().forEach(it -> {
        provider.accept(it.id(), it);
      });
    }
  }
}

package com.github.mim1q.minecells.datagen.util.specific;

import com.github.mim1q.minecells.datagen.util.DatagenModelUtils;
import com.github.mim1q.minecells.datagen.util.DatagenTagUtils;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;

import static net.minecraft.data.models.BlockModelGenerators.createFenceGate;
import static net.minecraft.data.recipes.RecipeProvider.has;
import static net.minecraft.data.recipes.RecipeProvider.getHasName;

public interface DatagenWoodModelUtils extends DatagenModelUtils, DatagenTagUtils {
  default void addFence(FenceBlock block, Block base) {
//    var texture = TextureMap.all(base);
//    getInitializers().blockState().add(it -> {
//
//      var fencePost = Models.FENCE_POST.upload(block, texture, it.modelCollector);
//      var fenceSide = Models.FENCE_SIDE.upload(block, texture, it.modelCollector);
//
//      it.blockStateCollector.accept(createFenceBlockState(
//        block,
//        fencePost,
//        fenceSide
//      ));
//    });
//
//    getInitializers().itemModel().add(it -> {
//      var fenceInventory = new Model(Optional.of(Identifier.of("block/fence_inventory")), Optional.of("inventory"), TextureKey.ALL);
//      it.register(block.asItem(), fenceInventory);
//    });

    getInitializers().recipe().add(it -> {
      FabricRecipeProvider.fenceBuilder(block, Ingredient.of(base))
        .unlockedBy(getHasName(base), has(base))
        .save(it);
    });
  }

  default void addFenceGate(FenceGateBlock block, Block base) {
    getInitializers().blockState().add(it -> {
      var texture = TextureMapping.cube(base);

      var fenceGateOpen = ModelTemplates.CUSTOM_FENCE_GATE_OPEN.create(block, texture, it.modelOutput);
      var fenceGate = ModelTemplates.CUSTOM_FENCE_GATE_CLOSED.create(block, texture, it.modelOutput);
      var fenceGateWallOpen = ModelTemplates.CUSTOM_FENCE_GATE_WALL_OPEN.create(block, texture, it.modelOutput);
      var fenceGateWall = ModelTemplates.CUSTOM_FENCE_GATE_WALL_CLOSED.create(block, texture, it.modelOutput);

      it.blockStateOutput.accept(createFenceGate(
        block,
        fenceGateOpen,
        fenceGate,
        fenceGateWallOpen,
        fenceGateWall,
        true
      ));
    });

    getInitializers().recipe().add(it -> {
      FabricRecipeProvider.fenceGateBuilder(block, Ingredient.of(base))
        .unlockedBy(getHasName(base), has(base))
        .save(it);
    });
  }

  default void addSign(StandingSignBlock block, WallSignBlock wallSign, Item signItem, Block base) {
    addParticleOnly(block, base);
    addParticleOnly(wallSign, base);

    getInitializers().recipe().add(it -> {
      FabricRecipeProvider.signBuilder(block, Ingredient.of(base))
        .unlockedBy(getHasName(base), has(base))
        .save(it);
    });

    addGeneratedItem(block);
  }

  default void addLeaves(LeavesBlock block, SaplingBlock sapling) {
    getInitializers().blockState().add(it -> {
      var texture = TextureMapping.cube(block);
      var model = ModelTemplates.LEAVES.create(block, texture, it.modelOutput);
      it.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block, Variant.variant().with(VariantProperties.MODEL, model)));

      it.delegateItemModel(block, model);
    });

    getInitializers().blockLootTable().add(it -> {
      it.add(block, it.createLeavesDrops(block, sapling, 0.1f));
      it.dropSelf(sapling);
    });

    addBlockTag(BlockTags.LEAVES, block);
  }
}

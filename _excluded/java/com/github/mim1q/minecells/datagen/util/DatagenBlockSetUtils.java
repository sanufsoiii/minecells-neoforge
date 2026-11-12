package com.github.mim1q.minecells.datagen.util;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.ColoredTorchBlock;
import com.github.mim1q.minecells.block.FlagBlock;
import com.github.mim1q.minecells.block.SkeletonDecorationBlock;
import com.github.mim1q.minecells.datagen.util.specific.DatagenWoodModelUtils;
import com.github.mim1q.minecells.recipe.CellForgeRecipe;
import com.github.mim1q.minecells.registry.featureset.*;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.model.ModelTemplate;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable.Builder;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.github.mim1q.minecells.datagen.util.DatagenModelUtils.*;
import static net.minecraft.data.models.blockstates.VariantProperties.MODEL;
import static net.minecraft.data.models.blockstates.VariantProperties.Y_ROT;

public interface DatagenBlockSetUtils extends DatagenWoodModelUtils, DatagenTagUtils, DatagenLootTableUtils, DatagenRecipeUtil {
  default void addSimpleSet(SimpleSet set) {
    addBlock(set.block);
    addSlab(set.slab, set.block);
    addStairs(set.stairs, set.block);

    addSimpleDrop(set.block, set.slab, set.stairs);
  }

  default void addWoodSet(WoodSet set) {
    addBlock(set.planks);

    addPillar(set.log);
    addPillar(set.strippedLog);
    addPillar(set.wood, getBlockId(set.log).withSuffix("_side"));
    addPillar(set.strippedWood, getBlockId(set.strippedLog).withSuffix("_side"));

    addStairs(set.stairs, set.planks);
    addSlab(set.slab, set.planks);
    addFence(set.fence, set.planks);
    addFenceGate(set.fenceGate, set.planks);
    addButton(set.button, set.planks);
    addPressurePlate(set.pressurePlate, set.planks);
    addTrapdoor(set.trapdoor, set.planks);
    addDoor(set.door, set.planks);
    addSign(set.sign, set.wallSign, set.signItem, set.planks);

    //#region Drops
    addSimpleDrop(set.getBlocks().stream().filter(it -> !(it instanceof DoorBlock)).toArray(Block[]::new));
    getInitializers().blockLootTable().add(it -> it.add(set.door, it.createDoorTable(set.door)));
    //#endregion

    //#region Tags
    addBlockTag(BlockTags.PLANKS, set.planks);
    addBlockTag(BlockTags.LOGS_THAT_BURN, set.log, set.strippedLog, set.wood, set.strippedWood);
    addBlockTag(BlockTags.WOODEN_SLABS, set.slab);
    addBlockTag(BlockTags.WOODEN_STAIRS, set.stairs);
    addBlockTag(BlockTags.WOODEN_FENCES, set.fence);
    addBlockTag(BlockTags.FENCE_GATES, set.fenceGate);
    addBlockTag(BlockTags.WOODEN_BUTTONS, set.button);
    addBlockTag(BlockTags.WOODEN_PRESSURE_PLATES, set.pressurePlate);
    addBlockTag(BlockTags.WOODEN_TRAPDOORS, set.trapdoor);
    addBlockTag(BlockTags.WOODEN_DOORS, set.door);
    addBlockTag(BlockTags.WALL_SIGNS, set.wallSign);
    addBlockTag(BlockTags.STANDING_SIGNS, set.sign);
    addBlockTag(BlockTags.SIGNS, set.wallSign, set.sign);

    addBlockTag(BlockTags.MINEABLE_WITH_AXE, set.getBlocks());

    addItemTag(ItemTags.WOODEN_SLABS, set.slab);
    addItemTag(ItemTags.WOODEN_STAIRS, set.stairs);
    addItemTag(ItemTags.WOODEN_FENCES, set.fence);
    addItemTag(ItemTags.FENCE_GATES, set.fenceGate);
    addItemTag(ItemTags.WOODEN_BUTTONS, set.button);
    addItemTag(ItemTags.WOODEN_PRESSURE_PLATES, set.pressurePlate);
    addItemTag(ItemTags.WOODEN_TRAPDOORS, set.trapdoor);
    addItemTag(ItemTags.WOODEN_DOORS, set.door);
    addItemTag(ItemTags.SIGNS, tag -> tag.add(set.signItem));
    //#endregion
  }

  default void addStoneSet(StoneSet set, boolean baseBlockDrop, StoneSet... baseSets) {
    if (set.getClass() != StoneSet.class)
      throw new IllegalArgumentException("Subclasses of StoneSet must use specific methods");

    _addStoneSet(set, baseBlockDrop, baseSets);
  }

  private void _addStoneSet(StoneSet set, boolean baseBlockDrop, StoneSet... baseSets) {
    addBlock(set.block);
    addStairs(set.stairs, set.block);
    addSlab(set.slab, set.block);
    addWall(set.wall, set.block);

    if (baseBlockDrop) {
      addSimpleDrop(set.block);
    }
    addSimpleDrop(set.stairs, set.slab, set.wall);

    //#region Tags
    addBlockTag(BlockTags.MINEABLE_WITH_PICKAXE, set.getBlocks());
    //#endregion

    addStoneSetStonecutterRecipes(set, baseSets);
  }

  default void addFullStoneSet(FullStoneSet set, boolean baseBlockDrop, StoneSet... baseSets) {
    _addStoneSet(set, baseBlockDrop, baseSets);

    addButton(set.button, set.block);
    addPressurePlate(set.pressurePlate, set.block);

    //#region Tags
    addBlockTag(BlockTags.BUTTONS, set.button);
    addBlockTag(BlockTags.PRESSURE_PLATES, set.pressurePlate);

    addBlockTag(BlockTags.MINEABLE_WITH_PICKAXE, set.button, set.pressurePlate);

    addItemTag(ItemTags.BUTTONS, set.button);
    addItemTag(ItemTags.STONE_CRAFTING_MATERIALS, set.block);
    addItemTag(ItemTags.STONE_TOOL_MATERIALS, set.block);
    //#endregion

    //#region Drops
    addSimpleDrop(set.button, set.pressurePlate);
    //#endregion
  }

  default void addStoneSetStonecutterRecipes(StoneSet set, StoneSet... baseSets) {
    addStonecutterRecipe(set.block, set.stairs, 1);
    addStonecutterRecipe(set.block, set.slab, 2);
    addStonecutterRecipe(set.block, set.wall, 1);

    for (var baseSet : baseSets) {
      addStonecutterRecipe(baseSet.block, set.block, 1);
      addStonecutterRecipe(baseSet.block, set.stairs, 1);
      addStonecutterRecipe(baseSet.stairs, set.stairs, 1);
      addStonecutterRecipe(baseSet.block, set.slab, 2);
      addStonecutterRecipe(baseSet.slab, set.slab, 1);
      addStonecutterRecipe(baseSet.block, set.wall, 1);
      addStonecutterRecipe(baseSet.wall, set.wall, 1);
    }
  }

  default void addLeavesSet(LeavesSet set, SaplingBlock sapling) {
    addLeaves(set.leaves, sapling);

    getInitializers().blockState().add(it -> {
      var zeroTextureKey = TextureSlot.create("0");
      var baseTextureKey = TextureSlot.create("base");
      var detailTextureKey = TextureSlot.create("detail");

      var wallModel = new ModelTemplate(Optional.of(MineCells.createId("block/wall_leaves")), Optional.empty(),
        baseTextureKey, detailTextureKey
      )
        .create(set.wallLeaves, TextureMapping.singleSlot(baseTextureKey, getBlockId(set.wallLeaves)).put(detailTextureKey,
            getBlockId(set.wallLeaves).withSuffix("_detail")
          ), it.modelOutput
        );

      var hangingModel = new ModelTemplate(Optional.of(MineCells.createId("block/hanging_leaves")), Optional.empty(),
        zeroTextureKey
      )
        .create(set.hangingLeaves, TextureMapping.singleSlot(zeroTextureKey, getBlockId(set.hangingLeaves)),
          it.modelOutput
        );

      it.blockStateOutput.accept(
        MultiVariantGenerator.multiVariant(set.wallLeaves)
          .with(createRotateableCoordinates(wallModel))
      );

      it.blockStateOutput.accept(
        MultiVariantGenerator.multiVariant(set.hangingLeaves)
          .with(createHorizontalRotateableCoordinates(hangingModel))
      );

      it.delegateItemModel(set.wallLeaves.asItem(), wallModel);
      it.delegateItemModel(set.hangingLeaves.asItem(), hangingModel);
      it.createCrossBlockWithDefaultItem(sapling, BlockModelGenerators.TintState.NOT_TINTED,
        TextureMapping.singleSlot(TextureSlot.CROSS, getBlockId(sapling))
      );
    });

    addBlockTag(BlockTags.LEAVES, set.leaves);
    addItemTag(ItemTags.LEAVES, set.leaves);
    addBlockTag(BlockTags.SAPLINGS, sapling);
    addItemTag(ItemTags.SAPLINGS, sapling);
  }

  default void addColoredTorch(ColoredTorchBlock torch, String flameName) {
    getInitializers().blockState().add(it -> {
      var flameTextureKey = TextureSlot.create("flame");

      var flameTexture = MineCells.createId("block/colored_torch/" + flameName);
      var baseModel = MineCells.createId("block/template/colored_torch");
      var baseModelStanding = MineCells.createId("block/template/colored_torch_standing");

      var texture = new TextureMapping()
        .put(flameTextureKey, flameTexture);

      var model = new ModelTemplate(Optional.of(baseModel), Optional.empty(), flameTextureKey)
        .create(torch, texture, it.modelOutput);
      var modelStanding = new ModelTemplate(Optional.of(baseModelStanding), Optional.empty(), flameTextureKey)
        .createWithSuffix(torch, "_standing", texture, it.modelOutput);

      it.blockStateOutput.accept(MultiVariantGenerator.multiVariant(torch)
        .with(PropertyDispatch.properties(BlockStateProperties.HORIZONTAL_FACING, ColoredTorchBlock.STANDING)
          .generateList((dir, standing) -> {
            var variant = Variant.variant()
              .with(MODEL, standing ? modelStanding : model);
            if (!standing) {
              variant.with(Y_ROT, DatagenModelUtils.rotationFromDir(dir));
            }
            return List.of(variant);
          })
        ));

      it.delegateItemModel(torch, modelStanding);
    });

    addSimpleDrop(torch);
  }

  default void addFlag(FlagBlock flag, ItemLike ingredient, @Nullable ResourceLocation advancement) {
    addParticleOnly(flag, Blocks.OAK_PLANKS);
    addSimpleDrop(flag);

    getInitializers().blockState().add(it -> {
      var model = new ModelTemplate(Optional.of(BUILTIN_ENTITY_MODEL), Optional.of("inventory"));
      model.create(getItemId(flag), new TextureMapping(), it.modelOutput, (x, textures) -> {
          var json = model.createBaseTemplate(getItemId(flag), Map.of());
          json.addProperty("gui_light", "front");
          return json;
        }
      );
    });

    getInitializers().cellCrafterRecipes().add(new CellForgeRecipe(
      BuiltInRegistries.ITEM.getKey(flag.asItem()),
      Map.of(
        ingredient.asItem(), 2,
        Items.STICK, 1
      ),
      flag.asItem().getDefaultInstance(),
      Optional.ofNullable(advancement),
      100,
      CellForgeRecipe.Category.DECORATION
    ));

    addBlockTag(BlockTags.MINEABLE_WITH_AXE, flag);
  }

  default void addCorpse(SkeletonDecorationBlock sitting, SkeletonDecorationBlock hanging, Item drop, Item dropRare) {
    getInitializers().blockState().add(it -> {
      it.createNonTemplateHorizontalBlock(sitting);
      it.createNonTemplateHorizontalBlock(hanging);
    });

    getInitializers().blockLootTable().add(it -> {
      var dropBuilder = it.createSilkTouchOnlyTable(sitting)
        .withPool(LootPool.lootPool().when(it.hasSilkTouch().invert())
          .setRolls(UniformGenerator.between(1F, 3F)).add(LootItem.lootTableItem(drop))
          .setRolls(ConstantValue.exactly(1F)).add(LootItem.lootTableItem(dropRare)).when(
            LootItemRandomChanceCondition.randomChance(0.2f))
        );

      it.add(sitting, dropBuilder);
      it.add(hanging, dropBuilder);
    });
  }
}

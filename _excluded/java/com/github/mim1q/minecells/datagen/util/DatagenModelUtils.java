package com.github.mim1q.minecells.datagen.util;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.portal.DoorwayPortalBlock;
import com.github.mim1q.minecells.item.weapon.bow.CustomBowItem;
import com.github.mim1q.minecells.item.weapon.bow.CustomCrossbowItem;
import com.github.mim1q.minecells.item.weapon.shield.CustomShieldItem;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplate;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.Map;
import java.util.Optional;

import static net.minecraft.data.models.BlockModelGenerators.*;
import static net.minecraft.data.models.blockstates.VariantProperties.MODEL;
import static net.minecraft.data.models.blockstates.VariantProperties.Y_ROT;
import static net.minecraft.data.recipes.RecipeProvider.has;
import static net.minecraft.data.recipes.RecipeProvider.getHasName;

public interface DatagenModelUtils extends DatagenUtils, DatagenTagUtils {
  ResourceLocation BUILTIN_ENTITY_MODEL = ResourceLocation.parse("builtin/entity");

  static ResourceLocation getBlockId(Block block) {
    return BuiltInRegistries.BLOCK.getKey(block).withPrefix("block/");
  }

  static ResourceLocation getItemId(ItemLike item) {
    return BuiltInRegistries.ITEM.getKey(item.asItem()).withPrefix("item/");
  }

  static ResourceLocation getItemId(ItemLike item, String prefix) {
    return BuiltInRegistries.ITEM.getKey(item.asItem()).withPrefix("item/" + prefix);
  }

  default void addBlock(Block block) {
    getInitializers().blockState().add(it -> {
      it.createTrivialCube(block);

      it.delegateItemModel(block, getBlockId(block));
    });
  }

  default void addBlock(Block block, Block base, String suffix) {
    getInitializers().blockState().add(it -> {
      var texture = TextureMapping.cube(getBlockId(base).withSuffix(suffix));
      it.createTrivialBlock(block, texture, ModelTemplates.CUBE_ALL);

      it.delegateItemModel(block, getBlockId(block));
    });
  }

  default void addSingleBlockstate(Block block, ResourceLocation model) {
    getInitializers().blockState().add(it -> {
      it.blockStateOutput.accept(MultiVariantGenerator.multiVariant(
        block,
        Variant.variant()
          .with(VariantProperties.MODEL, model)
      ));
    });
  }

  default void addInvisibleBlock(Block block) {
    getInitializers().blockState().add(it -> {
      var model = ModelTemplates.PARTICLE_ONLY.create(block, TextureMapping.particle(Blocks.GLASS), it.modelOutput);
      it.blockStateOutput.accept(MultiVariantGenerator.multiVariant(
        block,
        Variant.variant()
          .with(VariantProperties.MODEL, model)
      ));
    });
  }

  default void addSingleBlockstate(Block block) {
    addSingleBlockstate(block, getBlockId(block));
  }

  default void addParticleOnly(Block block, Block base) {
    getInitializers().blockState().add(it -> {
      var texture = TextureMapping.particle(base);
      var model = ModelTemplates.PARTICLE_ONLY.create(block, texture, it.modelOutput);
      it.blockStateOutput.accept(
        MultiVariantGenerator.multiVariant(block, Variant.variant().with(VariantProperties.MODEL, model)));
    });
  }

  default void addGeneratedItem(ItemLike item) {
    getInitializers().itemModel().add(it -> {
      it.generateFlatItem(item.asItem(), ModelTemplates.FLAT_ITEM);
    });
  }

  default void addHandheldItem(ItemLike item) {
    getInitializers().itemModel().add(it -> {
      it.generateFlatItem(item.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
    });
  }

  default void addGeneratedItem(ItemLike item, ResourceLocation texture) {
    getInitializers().itemModel().add(it -> {
      ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(item.asItem()), TextureMapping.layer0(texture), it.output);
    });
  }

  default void addGeneratedTexture(ResourceLocation id, ResourceLocation texture) {
    getInitializers().itemModel().add(it -> {
      ModelTemplates.FLAT_ITEM.create(id, TextureMapping.layer0(texture), it.output);
    });
  }

  default void addGeneratedTexture(ResourceLocation texture) {
    addGeneratedTexture(texture, texture);
  }

  default void addPillar(Block block) {
    getInitializers().blockState().add(it -> {
      var texture = TextureMapping.column(block);
      var model = ModelTemplates.CUBE_COLUMN.create(block, texture, it.modelOutput);
      it.blockStateOutput.accept(createAxisAlignedPillarBlock(block, model));

      it.delegateItemModel(block, model);
    });
  }

  default void addPillar(Block block, ResourceLocation texture) {
    getInitializers().blockState().add(it -> {
      var textureMap = new TextureMapping()
        .put(TextureSlot.SIDE, texture)
        .put(TextureSlot.END, texture);
      var model = ModelTemplates.CUBE_COLUMN.create(block, textureMap, it.modelOutput);
      it.blockStateOutput.accept(createAxisAlignedPillarBlock(block, model));

      it.delegateItemModel(block, model);
    });
  }

  default void addStairs(StairBlock block, Block base) {
    getInitializers().blockState().add(it -> {
      var texture = TextureMapping.cube(base);
      var model = ModelTemplates.STAIRS_STRAIGHT.create(block, texture, it.modelOutput);
      var innerModel = ModelTemplates.STAIRS_INNER.create(block, texture, it.modelOutput);
      var outerModel = ModelTemplates.STAIRS_OUTER.create(block, texture, it.modelOutput);

      it.blockStateOutput.accept(createStairs(block, innerModel, model, outerModel));
      it.delegateItemModel(block, model);
    });

    getInitializers().recipe().add(it -> {
      FabricRecipeProvider.stairBuilder(block, Ingredient.of(base))
        .unlockedBy(getHasName(base), has(base))
        .save(it);
    });

    addBlockTag(BlockTags.STAIRS, block);
    addItemTag(ItemTags.STAIRS, block);
  }

  default void addSlab(SlabBlock block, Block base) {
    getInitializers().blockState().add(it -> {
      var texture = TextureMapping.cube(base);

      var modelBottom = ModelTemplates.SLAB_BOTTOM.create(block, texture, it.modelOutput);
      var modelTop = ModelTemplates.SLAB_TOP.create(block, texture, it.modelOutput);

      it.blockStateOutput.accept(createSlab(block, modelBottom, modelTop, getBlockId(base)));
      it.delegateItemModel(block, modelBottom);
    });

    getInitializers().recipe().add(it -> {
      FabricRecipeProvider.slabBuilder(RecipeCategory.BUILDING_BLOCKS, block, Ingredient.of(base))
        .unlockedBy(getHasName(base), has(base))
        .save(it);
    });

    addBlockTag(BlockTags.SLABS, block);
    addItemTag(ItemTags.SLABS, block);
  }

  default void addButton(ButtonBlock block, Block base) {
    getInitializers().blockState().add(it -> {
      var texture = TextureMapping.cube(base);

      var model = ModelTemplates.BUTTON.create(block, texture, it.modelOutput);
      var modelPressed = ModelTemplates.BUTTON_PRESSED.create(block, texture, it.modelOutput);

      it.blockStateOutput.accept(createButton(block, model, modelPressed));
      it.delegateItemModel(block, ModelTemplates.BUTTON_INVENTORY.create(block, texture, it.modelOutput));
    });

    getInitializers().recipe().add(it -> {
      FabricRecipeProvider.oneToOneConversionRecipe(it, block, base, RecipeCategory.BUILDING_BLOCKS.getFolderName(), 1);
    });
  }

  default void addPressurePlate(BasePressurePlateBlock block, Block base) {
    getInitializers().blockState().add(it -> {
      var texture = TextureMapping.cube(base);

      var modelUp = ModelTemplates.PRESSURE_PLATE_UP.create(block, texture, it.modelOutput);
      var modelDown = ModelTemplates.PRESSURE_PLATE_DOWN.create(block, texture, it.modelOutput);

      it.blockStateOutput.accept(createPressurePlate(block, modelUp, modelDown));
      it.delegateItemModel(block, modelUp);
    });

    getInitializers().recipe().add(it -> {
      FabricRecipeProvider.pressurePlateBuilder(RecipeCategory.BUILDING_BLOCKS, block, Ingredient.of(base))
        .unlockedBy(getHasName(base), has(base))
        .save(it);
    });
  }

  default void addDoor(DoorBlock block, Block base) {
    getInitializers().blockState().add(it -> {
      it.createDoor(block);
    });

    getInitializers().recipe().add(it -> {
      FabricRecipeProvider.doorBuilder(block, Ingredient.of(base))
        .unlockedBy(getHasName(base), has(base))
        .save(it);
    });
  }

  default void addTrapdoor(TrapDoorBlock block, Block base) {
    getInitializers().blockState().add(it -> {
      it.createTrapdoor(block);
    });

    getInitializers().recipe().add(it -> {
      FabricRecipeProvider.trapdoorBuilder(block, Ingredient.of(base))
        .unlockedBy(getHasName(base), has(base))
        .save(it);
    });
  }

  default void addWall(WallBlock block, Block base) {
    getInitializers().blockState().add(it -> {
      var texture = TextureMapping.cube(base);
      var modelPost = ModelTemplates.WALL_POST.create(block, texture, it.modelOutput);
      var modelSide = ModelTemplates.WALL_LOW_SIDE.create(block, texture, it.modelOutput);
      var modelSideTall = ModelTemplates.WALL_TALL_SIDE.create(block, texture, it.modelOutput);
      var modelInventory = ModelTemplates.WALL_INVENTORY.create(block, texture, it.modelOutput);

      it.blockStateOutput.accept(createWall(block, modelPost, modelSide, modelSideTall));

      it.delegateItemModel(block, modelInventory);
    });

    getInitializers().recipe().add(it -> {
      FabricRecipeProvider.wall(it, RecipeCategory.BUILDING_BLOCKS, block, base);
    });

    addBlockTag(BlockTags.WALLS, block);
    addItemTag(ItemTags.WALLS, block);
  }

  default void addBow(CustomBowItem bow) {
    getInitializers().itemModel().add(it -> {
      var model = new ModelTemplate(Optional.of(MineCells.createId("item/base_bow")), Optional.of("inventory"),
        TextureSlot.LAYER0
      );

      var modelPulling0 = model.create(
        getItemId(bow).withSuffix("_pulling_0"),
        TextureMapping.layer0(getItemId(bow, "bow/").withSuffix("_pulling_0")),
        it.output
      );

      var modelPulling1 = model.create(
        getItemId(bow).withSuffix("_pulling_1"),
        TextureMapping.layer0(getItemId(bow, "bow/").withSuffix("_pulling_1")),
        it.output
      );

      var modelPulling2 = model.create(
        getItemId(bow).withSuffix("_pulling_2"),
        TextureMapping.layer0(getItemId(bow, "bow/").withSuffix("_pulling_2")),
        it.output
      );

      var layer0Texture = getItemId(bow, "bow/");
      model.create(
        getItemId(bow),
        TextureMapping.layer0(layer0Texture),
        it.output,
        (id, textures) -> {
          var json = model.createBaseTemplate(id, Map.of(TextureSlot.LAYER0, layer0Texture));
          addPredicates(
            json,
            new Tuple<>(Map.of("minecells:pulling", 1f), modelPulling0),
            new Tuple<>(Map.of("minecells:pulling", 1f, "minecells:pull", 0.5f), modelPulling1),
            new Tuple<>(Map.of("minecells:pulling", 1f, "minecells:pull", 1f), modelPulling2)
          );
          return json;
        }
      );
    });
  }

  default void addCrossbow(CustomCrossbowItem crossbow) {
    getInitializers().itemModel().add(it -> {
      var model = new ModelTemplate(Optional.of(MineCells.createId("item/base_crossbow")), Optional.of("inventory"),
        TextureSlot.LAYER0
      );
      var modelPulling0 = model.create(
        getItemId(crossbow).withSuffix("_pulling_0"),
        TextureMapping.layer0(getItemId(crossbow, "bow/").withSuffix("_pulling_0")),
        it.output
      );

      var modelPulling1 = model.create(
        getItemId(crossbow).withSuffix("_pulling_1"),
        TextureMapping.layer0(getItemId(crossbow, "bow/").withSuffix("_pulling_1")),
        it.output
      );

      var modelPulling2 = model.create(
        getItemId(crossbow).withSuffix("_pulling_2"),
        TextureMapping.layer0(getItemId(crossbow, "bow/").withSuffix("_pulling_2")),
        it.output
      );

      var modelCharged = model.create(
        getItemId(crossbow).withSuffix("_charged"),
        TextureMapping.layer0(getItemId(crossbow, "bow/").withSuffix("_pulling_2")),
        it.output
      );

      model.create(
        getItemId(crossbow),
        TextureMapping.layer0(getItemId(crossbow, "bow/")),
        it.output,
        (id, textures) -> {
          var json = model.createBaseTemplate(id, Map.of(TextureSlot.LAYER0, getItemId(crossbow, "bow/")));
          addPredicates(
            json,
            new Tuple<>(Map.of("minecells:pulling", 1f), modelPulling0),
            new Tuple<>(Map.of("minecells:pulling", 1f, "minecells:pull", 0.5f), modelPulling1),
            new Tuple<>(Map.of("minecells:pulling", 1f, "minecells:pull", 1f), modelPulling2),
            new Tuple<>(Map.of("minecells:charged", 1f), modelCharged)
          );
          return json;
        }
      );
    });
  }

  default void addShield(CustomShieldItem shield) {
    addGeneratedItem(shield, getItemId(shield, "shield/"));
    getInitializers().itemModel().add(it -> {

    });
  }

  default void addGrass(Block grass, Block base, ResourceLocation overlay) {
    getInitializers().blockState().add(it -> {
      var overlayKey = TextureSlot.create("overlay");
      var model = new ModelTemplate(
        Optional.of(ResourceLocation.parse("block/grass_block")),
        Optional.empty(),
        TextureSlot.PARTICLE,
        TextureSlot.BOTTOM,
        TextureSlot.SIDE,
        overlayKey
      );

      it.createTrivialBlock(
        grass,
        TextureMapping
          .singleSlot(TextureSlot.PARTICLE, getBlockId(base))
          .put(TextureSlot.BOTTOM, getBlockId(base))
          .put(TextureSlot.SIDE, getBlockId(grass))
          .put(overlayKey, overlay),
        model
      );

      it.delegateItemModel(grass, getBlockId(grass));
    });

    getInitializers().blockLootTable().add(it -> {
      it.add(grass, it.createSingleItemTableWithSilkTouch(grass, base));
    });
  }

  default void addDoorway(DoorwayPortalBlock block) {
    getInitializers().blockState().add(it -> {
      var doorwayTextureKey = TextureSlot.create("0");
      var model = new ModelTemplate(
        Optional.of(MineCells.createId("block/template/doorway")),
        Optional.empty(),
        doorwayTextureKey
      ).create(
        block,
        TextureMapping.singleSlot(doorwayTextureKey,
          MineCells.createId("block/doorway/" + block.type.dimension.key.location().getPath())
        ),
        it.modelOutput
      );
      it.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block, Variant.variant()
        .with(VariantProperties.MODEL, model)
      ).with(createHorizontalFacingDispatch()));
    });
  }

  default void addCrossModel(ResourceLocation identifier) {
    getInitializers().blockState().add(it -> {
      new ModelTemplate(
        Optional.of(ResourceLocation.withDefaultNamespace("block/cross")),
        Optional.empty(),
        TextureSlot.CROSS, TextureSlot.PARTICLE
      ).create(
        identifier,
        TextureMapping.singleSlot(TextureSlot.CROSS, identifier).put(TextureSlot.PARTICLE, identifier),
        it.modelOutput
      );
    });
  }

  @SafeVarargs
  static void addPredicates(JsonObject json, Tuple<Map<String, Float>, ResourceLocation>... predicates) {
    var overrides = new JsonArray();
    for (var predicate : predicates) {
      var map = predicate.getA();
      var model = predicate.getB();
      var overrideJson = new JsonObject();
      var predicateJson = new JsonObject();
      map.forEach(predicateJson::addProperty);
      overrideJson.addProperty("model", model.toString());
      overrideJson.add("predicate", predicateJson);
      overrides.add(overrideJson);
    }

    json.add("overrides", overrides);
  }

  static PropertyDispatch createHorizontalRotateableCoordinates(ResourceLocation model) {
    return PropertyDispatch.property(BlockStateProperties.HORIZONTAL_FACING)
      .select(Direction.NORTH, Variant.variant()
        .with(MODEL, model).with(Y_ROT, VariantProperties.Rotation.R0)
      )
      .select(Direction.SOUTH, Variant.variant()
        .with(MODEL, model).with(Y_ROT, VariantProperties.Rotation.R180)
      )
      .select(Direction.EAST, Variant.variant()
        .with(MODEL, model).with(Y_ROT, VariantProperties.Rotation.R90)
      )
      .select(Direction.WEST, Variant.variant()
        .with(MODEL, model).with(Y_ROT, VariantProperties.Rotation.R270)
      );
  }

  static VariantProperties.Rotation rotationFromDir(Direction direction) {
    return switch (direction) {
      case EAST -> VariantProperties.Rotation.R90;
      case SOUTH -> VariantProperties.Rotation.R180;
      case WEST -> VariantProperties.Rotation.R270;
      default -> VariantProperties.Rotation.R0;
    };
  }

  static PropertyDispatch createRotateableCoordinates(ResourceLocation model) {
    return PropertyDispatch.property(BlockStateProperties.FACING)
      .select(Direction.DOWN, Variant.variant()
        .with(MODEL, model)
        .with(VariantProperties.X_ROT, VariantProperties.Rotation.R90)
      )
      .select(Direction.UP, Variant.variant()
        .with(MODEL, model)
        .with(VariantProperties.X_ROT, VariantProperties.Rotation.R270)
      )
      .select(Direction.NORTH, Variant.variant()
        .with(MODEL, model)
      )
      .select(Direction.SOUTH, Variant.variant()
        .with(MODEL, model)
        .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180)
      )
      .select(Direction.WEST, Variant.variant()
        .with(MODEL, model)
        .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270)
      )
      .select(Direction.EAST, Variant.variant()
        .with(MODEL, model)
        .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90)
      );
  }
}

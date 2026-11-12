package com.github.mim1q.minecells.registry;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.accessor.LivingEntityAccessor;
import com.github.mim1q.minecells.block.FlagBlock;
import com.github.mim1q.minecells.client.render.*;
import com.github.mim1q.minecells.client.render.blockentity.*;
import com.github.mim1q.minecells.client.render.blockentity.BarrierControllerRenderer.BarrierControllerModel;
import com.github.mim1q.minecells.client.render.blockentity.FlagBlockEntityRenderer.BiomeBannerBlockEntityModel;
import com.github.mim1q.minecells.client.render.blockentity.portal.DoorwayPortalBlockEntityRenderer;
import com.github.mim1q.minecells.client.render.blockentity.portal.RiftBlockEntityRenderer;
import com.github.mim1q.minecells.client.render.blockentity.portal.TeleporterBlockEntityRenderer;
import com.github.mim1q.minecells.client.render.blockentity.portal.TeleporterBlockEntityRenderer.TeleporterModel;
import com.github.mim1q.minecells.client.render.blockentity.statue.DecorativeStatueBlockEntityRenderer;
import com.github.mim1q.minecells.client.render.blockentity.statue.KingStatueModel;
import com.github.mim1q.minecells.client.render.conjunctivius.ConjunctiviusEntityRenderer;
import com.github.mim1q.minecells.client.render.conjunctivius.ConjunctiviusEyeRenderer;
import com.github.mim1q.minecells.client.render.conjunctivius.ConjunctiviusSpikeRenderer;
import com.github.mim1q.minecells.client.render.conjunctivius.ConjunctiviusTentacleRenderer;
import com.github.mim1q.minecells.client.render.item.BiomeBannerItemRenderer;
import com.github.mim1q.minecells.client.render.model.*;
import com.github.mim1q.minecells.client.render.model.conjunctivius.ConjunctiviusEntityModel;
import com.github.mim1q.minecells.client.render.model.nonliving.ElevatorEntityModel;
import com.github.mim1q.minecells.client.render.model.nonliving.ObeliskEntityModel;
import com.github.mim1q.minecells.client.render.model.nonliving.TentacleWeaponEntityModel;
import com.github.mim1q.minecells.client.render.model.nonliving.projectile.BigGrenadeEntityModel;
import com.github.mim1q.minecells.client.render.model.nonliving.projectile.ConjunctiviusProjectileEntityModel;
import com.github.mim1q.minecells.client.render.model.nonliving.projectile.DisgustingWormEggEntityModel;
import com.github.mim1q.minecells.client.render.model.nonliving.projectile.GrenadeEntityModel;
import com.github.mim1q.minecells.client.render.nonliving.*;
import com.github.mim1q.minecells.client.render.nonliving.projectile.*;
import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.effect.MineCellsEffectFlags;
import com.github.mim1q.minecells.item.weapon.bow.CustomBowItem;
import com.github.mim1q.minecells.item.weapon.bow.CustomCrossbowItem;
import com.github.mim1q.minecells.screen.cellcrafter.CellCrafterScreen;
import com.github.mim1q.minecells.util.LegacyUtil;
import com.github.mim1q.minecells.world.FoggyDimensionEffects;
import com.github.mim1q.minecells.world.PromenadeDimensionEffects;
import dev.mim1q.gimm1q.client.render.overlay.ModelOverlayFeatureRenderer;
import dev.mim1q.gimm1q.client.render.overlay.ModelOverlayVertexConsumer;
import dev.mim1q.gimm1q.client.render.overlay.OverlayUvMapper;
import java.util.Map.Entry;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class MineCellsRenderers {
  /** Layers declared through {@link #registerLayer}; added in {@code EntityRenderersEvent.RegisterLayerDefinitions}. */
  private static final Map<ModelLayerLocation, Supplier<LayerDefinition>> EXTRA_LAYERS = new LinkedHashMap<>();

  private static <T extends Entity> EntityRenderer<T> invisibleRenderer(Context ctx) {
    return new EntityRenderer<>(ctx) {
      @Override
      public ResourceLocation getTextureLocation(Entity entity) {
        return null;
      }
    };
  }

  public static final ModelLayerLocation LEAPING_ZOMBIE_LAYER = new ModelLayerLocation(MineCells.createId("leaping_zombie"), "main");
  public static final ModelLayerLocation SHOCKER_LAYER = new ModelLayerLocation(MineCells.createId("shocker"), "main");
  public static final ModelLayerLocation GRENADIER_LAYER = new ModelLayerLocation(MineCells.createId("grenadier"), "main");
  public static final ModelLayerLocation DISGUSTING_WORM_LAYER = new ModelLayerLocation(MineCells.createId("disgusting_worm"), "main");
  public static final ModelLayerLocation INQUISITOR_LAYER = new ModelLayerLocation(MineCells.createId("inquisitor"), "main");
  public static final ModelLayerLocation KAMIKAZE_LAYER = new ModelLayerLocation(MineCells.createId("kamikaze"), "main");
  public static final ModelLayerLocation PROTECTOR_LAYER = new ModelLayerLocation(MineCells.createId("protector"), "main");
  public static final ModelLayerLocation UNDEAD_ARCHER_LAYER = new ModelLayerLocation(MineCells.createId("undead_archer"), "main");
  public static final ModelLayerLocation SHIELDBEARER_LAYER = new ModelLayerLocation(MineCells.createId("shieldbearer"), "main");
  public static final ModelLayerLocation MUTATED_BAT_LAYER = new ModelLayerLocation(MineCells.createId("mutated_bat"), "main");
  public static final ModelLayerLocation SEWERS_TENTACLE_LAYER = new ModelLayerLocation(MineCells.createId("sewers_tentacle"), "main");
  public static final ModelLayerLocation RANCID_RAT_LAYER = new ModelLayerLocation(MineCells.createId("rancid_rat"), "main");
  public static final ModelLayerLocation RUNNER_LAYER = new ModelLayerLocation(MineCells.createId("runner"), "main");
  public static final ModelLayerLocation SCORPION_LAYER = new ModelLayerLocation(MineCells.createId("scorpion"), "main");
  public static final ModelLayerLocation FLY_LAYER = registerLayer("fly", FlyEntityModel::getTexturedModelData);
  public static final ModelLayerLocation SWEEPER_LAYER = registerLayer("sweeper", SweeperEntityModel::getTexturedModelData);

  public static final ModelLayerLocation CONJUNCTIVIUS_MAIN_LAYER = new ModelLayerLocation(MineCells.createId("conjunctivius"), "main");
  public static final ModelLayerLocation CONJUNCTIVIUS_EYE_LAYER = new ModelLayerLocation(MineCells.createId("conjunctivius"), "eye");
  public static final ModelLayerLocation CONJUNCTIVIUS_TENTACLE_LAYER = new ModelLayerLocation(MineCells.createId("conjunctivius"), "tentacle");
  public static final ModelLayerLocation CONJUNCTIVIUS_SPIKE_LAYER = new ModelLayerLocation(MineCells.createId("conjunctivius"), "spike");

  public static final ModelLayerLocation CONCIERGE_LAYER = registerLayer("concierge", ConciergeEntityModel::getTexturedModelData);

  public static final ModelLayerLocation GRENADE_LAYER = new ModelLayerLocation(MineCells.createId("grenade"), "main");
  public static final ModelLayerLocation BIG_GRENADE_LAYER = new ModelLayerLocation(MineCells.createId("big_grenade"), "main");
  public static final ModelLayerLocation DISGUSTING_WORM_EGG_LAYER = new ModelLayerLocation(MineCells.createId("disgusting_worm_egg"), "main");
  public static final ModelLayerLocation CONJUNCTIVIUS_PROJECTILE_LAYER = new ModelLayerLocation(MineCells.createId("conjunctivius_projectile"), "main");

  public static final ModelLayerLocation ELEVATOR_LAYER = new ModelLayerLocation(MineCells.createId("elevator"), "main");
  public static final ModelLayerLocation TENTACLE_WEAPON_LAYER = new ModelLayerLocation(MineCells.createId("tentacle_weapon"), "main");
  public static final ModelLayerLocation OBELISK_LAYER = new ModelLayerLocation(MineCells.createId("obelisk"), "main");

  public static final ModelLayerLocation BIG_DOOR_BARRIER_LAYER = registerLayer("barrier_controller", "big_door", BarrierControllerModel::getBigDoorTexturedModelData);

  public static final ModelLayerLocation FLAG_LAYER = registerLayer("flag", () -> BiomeBannerBlockEntityModel.getTexturedModelData(false));
  public static final ModelLayerLocation FLAG_LARGE_LAYER = registerLayer("flag", "large", () -> BiomeBannerBlockEntityModel.getTexturedModelData(true));
  public static final ModelLayerLocation ARROW_SIGN_LAYER = registerLayer("arrow_sign", ArrowSignBlockEntityRenderer::getTexturedModelData);

  public static final ModelLayerLocation KING_STATUE_LAYER = new ModelLayerLocation(MineCells.createId("king_statue"), "main");
  public static final ModelLayerLocation TELEPORTER_LAYER = registerLayer("teleporter", TeleporterModel::getTexturedModelData);

  private static ModelLayerLocation registerLayer(String path, String name, Supplier<LayerDefinition> provider) {
    var layer = new ModelLayerLocation(MineCells.createId(path), name);
    EXTRA_LAYERS.put(layer, provider);
    return layer;
  }

  private static ModelLayerLocation registerLayer(String path, Supplier<LayerDefinition> provider) {
    return registerLayer(path, "main", provider);
  }

  public static void init(IEventBus modBus) {
    modBus.addListener(EntityRenderersEvent.RegisterLayerDefinitions.class, MineCellsRenderers::registerLayerDefinitions);
    modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, MineCellsRenderers::registerRenderers);
    modBus.addListener(EntityRenderersEvent.AddLayers.class, MineCellsRenderers::addFeatureRenderers);
    modBus.addListener(RegisterDimensionSpecialEffectsEvent.class, MineCellsRenderers::registerDimensionEffects);
    modBus.addListener(RegisterMenuScreensEvent.class, event ->
      event.register(MineCellsScreenHandlerTypes.CELL_FORGE_SCREEN_HANDLER, CellCrafterScreen::new)
    );
    modBus.addListener(RegisterColorHandlersEvent.Block.class, MineCellsRenderers::registerBlockColors);
    modBus.addListener(RegisterColorHandlersEvent.Item.class, MineCellsRenderers::registerItemColors);
    modBus.addListener(RegisterClientExtensionsEvent.class, MineCellsRenderers::registerClientExtensions);
    modBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(MineCellsRenderers::initBlocks));
  }

  private static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
    EXTRA_LAYERS.forEach(event::registerLayerDefinition);
    event.registerLayerDefinition(KING_STATUE_LAYER, KingStatueModel::getTexturedModelData); // was in initBlocks() upstream
    event.registerLayerDefinition(LEAPING_ZOMBIE_LAYER, LeapingZombieEntityModel::getTexturedModelData);
    event.registerLayerDefinition(SHOCKER_LAYER, ShockerEntityModel::getTexturedModelData);
    event.registerLayerDefinition(GRENADIER_LAYER, GrenadierEntityModel::getTexturedModelData);
    event.registerLayerDefinition(DISGUSTING_WORM_LAYER, DisgustingWormEntityModel::getTexturedModelData);
    event.registerLayerDefinition(INQUISITOR_LAYER, InquisitorEntityModel::getTexturedModelData);
    event.registerLayerDefinition(KAMIKAZE_LAYER, KamikazeEntityModel::getTexturedModelData);
    event.registerLayerDefinition(PROTECTOR_LAYER, ProtectorEntityModel::getTexturedModelData);
    event.registerLayerDefinition(UNDEAD_ARCHER_LAYER, UndeadArcherEntityModel::getTexturedModelData);
    event.registerLayerDefinition(SHIELDBEARER_LAYER, ShieldbearerEntityModel::getTexturedModelData);
    event.registerLayerDefinition(MUTATED_BAT_LAYER, MutatedBatEntityModel::getTexturedModelData);
    event.registerLayerDefinition(SEWERS_TENTACLE_LAYER, SewersTentacleEntityModel::getTexturedModelData);
    event.registerLayerDefinition(RANCID_RAT_LAYER, RancidRatEntityModel::getTexturedModelData);
    event.registerLayerDefinition(RUNNER_LAYER, RunnerEntityModel::getTexturedModelData);
    event.registerLayerDefinition(SCORPION_LAYER, ScorpionEntityModel::getTexturedModelData);
    event.registerLayerDefinition(CONJUNCTIVIUS_MAIN_LAYER, ConjunctiviusEntityModel::getTexturedModelData);
    event.registerLayerDefinition(CONJUNCTIVIUS_EYE_LAYER, ConjunctiviusEyeRenderer.ConjunctiviusEyeModel::getTexturedModelData);
    event.registerLayerDefinition(CONJUNCTIVIUS_TENTACLE_LAYER, ConjunctiviusTentacleRenderer.ConjunctiviusTentacleModel::getTexturedModelData);
    event.registerLayerDefinition(CONJUNCTIVIUS_SPIKE_LAYER, ConjunctiviusSpikeRenderer.ConjunctiviusSpikeModel::getTexturedModelData);
    event.registerLayerDefinition(GRENADE_LAYER, GrenadeEntityModel::getTexturedModelData);
    event.registerLayerDefinition(BIG_GRENADE_LAYER, BigGrenadeEntityModel::getTexturedModelData);
    event.registerLayerDefinition(DISGUSTING_WORM_EGG_LAYER, DisgustingWormEggEntityModel::getTexturedModelData);
    event.registerLayerDefinition(CONJUNCTIVIUS_PROJECTILE_LAYER, ConjunctiviusProjectileEntityModel::getTexturedModelData);
    event.registerLayerDefinition(ELEVATOR_LAYER, ElevatorEntityModel::getTexturedModelData);
    event.registerLayerDefinition(TENTACLE_WEAPON_LAYER, TentacleWeaponEntityModel::getTexturedModelData);
    event.registerLayerDefinition(OBELISK_LAYER, ObeliskEntityModel::getTexturedModelData);
  }

  private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
    event.registerEntityRenderer(MineCellsEntities.LEAPING_ZOMBIE, LeapingZombieEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.SHOCKER, ShockerEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.GRENADIER, GrenadierEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.DISGUSTING_WORM, DisgustingWormEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.INQUISITOR, InquisitorEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.KAMIKAZE, KamikazeEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.PROTECTOR, ProtectorEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.UNDEAD_ARCHER, UndeadArcherEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.SHIELDBEARER, ShieldbearerEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.MUTATED_BAT, MutatedBatEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.SEWERS_TENTACLE, SewersTentacleEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.RANCID_RAT, RancidRatEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.RUNNER, RunnerEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.SCORPION, ScorpionEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.BUZZCUTTER, ctx -> new FlyEntityRenderer<>(ctx, "buzzcutter"));
    event.registerEntityRenderer(MineCellsEntities.SWEEPER, SweeperEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.CONJUNCTIVIUS, ConjunctiviusEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.CONCIERGE, ConciergeEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.GRENADE, GrenadeEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.BIG_GRENADE, BigGrenadeEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.DISGUSTING_WORM_EGG, DisgustingWormEggEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.MAGIC_ORB, MagicOrbEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.SCORPION_SPIT, ScorpionSpitEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.CONJUNCTIVIUS_PROJECTILE, ConjunctiviusProjectileEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.CUSTOM_ARROW, CustomArrowEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.ELEVATOR, ElevatorEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.TENTACLE_WEAPON, TentacleWeaponEntityRenderer::new);
    event.registerEntityRenderer(MineCellsEntities.CONJUNCTIVIUS_OBELISK, ctx -> new ObeliskEntityRenderer(ctx, "conjunctivius"));
    event.registerEntityRenderer(MineCellsEntities.CONCIERGE_OBELISK, ctx -> new ObeliskEntityRenderer(ctx, "concierge"));
    event.registerEntityRenderer(MineCellsEntities.ELITE_OBELISK, ctx -> new ObeliskEntityRenderer(ctx, "elite"));
    event.registerEntityRenderer(MineCellsEntities.SHOCKWAVE_PLACER, MineCellsRenderers::invisibleRenderer);
    event.registerEntityRenderer(MineCellsEntities.SPAWNER_RUNE, SpawnerRuneRenderer.Entity::new);

    event.registerBlockEntityRenderer(MineCellsBlockEntities.FLAG_BLOCK_ENTITY, FlagBlockEntityRenderer::new);
    event.registerBlockEntityRenderer(MineCellsBlockEntities.DECORATIVE_STATUE_BLOCK_ENTITY, DecorativeStatueBlockEntityRenderer::new);
    event.registerBlockEntityRenderer(MineCellsBlockEntities.RETURN_STONE, ReturnStoneBlockEntityRenderer::new);
    event.registerBlockEntityRenderer(MineCellsBlockEntities.RUNIC_VINE_PLANT, RunicVinePlantBlockEntityRenderer::new);
    event.registerBlockEntityRenderer(MineCellsBlockEntities.ARROW_SIGN, ArrowSignBlockEntityRenderer::new);
    event.registerBlockEntityRenderer(MineCellsBlockEntities.BARRIER_CONTROLLER, BarrierControllerRenderer::new);
    event.registerBlockEntityRenderer(MineCellsBlockEntities.TELEPORTER, TeleporterBlockEntityRenderer::new);
    event.registerBlockEntityRenderer(MineCellsBlockEntities.DOORWAY, DoorwayPortalBlockEntityRenderer::new);
    event.registerBlockEntityRenderer(MineCellsBlockEntities.RIFT, RiftBlockEntityRenderer::new);
    event.registerBlockEntityRenderer(MineCellsBlockEntities.CELL_CRAFTER, ctx -> new CellCrafterBlockEntityRenderer());
    event.registerBlockEntityRenderer(MineCellsBlockEntities.SPAWNER_RUNE, SpawnerRuneRenderer.BlockEntity::new);
  }

  // Fabric: DimensionEffectsAccessor.getIdentifierMap().put(...)
  private static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
    event.register(MineCells.createId("foggy"), new FoggyDimensionEffects());
    event.register(MineCells.createId("promenade"), new PromenadeDimensionEffects());
  }

  // Fabric: FluidRenderHandlerRegistry + SimpleFluidRenderHandler (tint 0xFFFFFF), BuiltinItemRendererRegistry for flags
  private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
    event.registerFluidType(
      fluidRenderer(MineCells.createId("block/fluid/toxic_sewage"), MineCells.createId("block/fluid/toxic_sewage_flowing")),
      MineCellsFluids.SEWAGE_TYPE
    );
    event.registerFluidType(
      fluidRenderer(MineCells.createId("block/fluid/ancient_sewage"), MineCells.createId("block/fluid/ancient_sewage_flowing")),
      MineCellsFluids.ANCIENT_SEWAGE_TYPE
    );

    for (var flag : MineCellsBlocks.FLAG_BLOCKS) {
      event.registerItem(new IClientItemExtensions() {
        private BlockEntityWithoutLevelRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
          if (renderer == null) {
            renderer = new BiomeBannerItemRenderer(Minecraft.getInstance().getEntityModels(), flag);
          }
          return renderer;
        }
      }, flag.asItem());
    }
  }

  private static IClientFluidTypeExtensions fluidRenderer(ResourceLocation still, ResourceLocation flowing) {
    return new IClientFluidTypeExtensions() {
      @Override
      public ResourceLocation getStillTexture() {
        return still;
      }

      @Override
      public ResourceLocation getFlowingTexture() {
        return flowing;
      }

      @Override
      public int getTintColor() {
        return 0xFFFFFFFF;
      }
    };
  }

  private static void setRenderLayer(RenderType type, Block... blocks) {
    for (var block : blocks) {
      ItemBlockRenderTypes.setRenderLayer(block, type);
    }
  }

  private static void setRenderLayer(RenderType type, Fluid... fluids) {
    for (var fluid : fluids) {
      ItemBlockRenderTypes.setRenderLayer(fluid, type);
    }
  }

  private static void initBlocks() {
    setRenderLayer(
      RenderType.cutout(),
      MineCellsBlocks.BIG_CHAIN,
      MineCellsBlocks.CHAIN_PILE,
      MineCellsBlocks.CAGE,
      MineCellsBlocks.BROKEN_CAGE,
      MineCellsBlocks.SPIKES,
      MineCellsBlocks.HANGED_SKELETON,
      MineCellsBlocks.SKELETON,
      MineCellsBlocks.CORPSE,
      MineCellsBlocks.ROTTING_CORPSE,
      MineCellsBlocks.HANGED_ROTTING_CORPSE,
      MineCellsBlocks.HANGED_CORPSE,
      MineCellsBlocks.WILTED_LEAVES.leaves,
      MineCellsBlocks.WILTED_LEAVES.hangingLeaves,
      MineCellsBlocks.WILTED_LEAVES.wallLeaves,
      MineCellsBlocks.ORANGE_WILTED_LEAVES.leaves,
      MineCellsBlocks.ORANGE_WILTED_LEAVES.hangingLeaves,
      MineCellsBlocks.ORANGE_WILTED_LEAVES.wallLeaves,
      MineCellsBlocks.RED_WILTED_LEAVES.leaves,
      MineCellsBlocks.RED_WILTED_LEAVES.hangingLeaves,
      MineCellsBlocks.RED_WILTED_LEAVES.wallLeaves,
      MineCellsBlocks.RUNIC_VINE,
      MineCellsBlocks.RUNIC_VINE_PLANT,
      MineCellsBlocks.UNBREAKABLE_CHAIN,
      MineCellsBlocks.CELL_CRAFTER,
      MineCellsBlocks.UNBREAKABLE_CELL_CRAFTER,
      MineCellsBlocks.ALCHEMY_EQUIPMENT_0,
      MineCellsBlocks.ALCHEMY_EQUIPMENT_2,
      MineCellsBlocks.PUTRID_WOOD.door,
      MineCellsBlocks.PRISON_TORCH,
      MineCellsBlocks.PROMENADE_TORCH,
      MineCellsBlocks.RAMPARTS_TORCH,
      MineCellsBlocks.WILTED_GRASS_BLOCK,
      MineCellsBlocks.BLOOMROCK_WILTED_GRASS_BLOCK,
      MineCellsBlocks.RED_PUTRID_SAPLING,
      MineCellsBlocks.ORANGE_PUTRID_SAPLING,
      MineCellsBlocks.PUTRID_SAPLING,
      MineCellsBlocks.SHOCKWAVE_FLAME,
      MineCellsBlocks.SHOCKWAVE_FLAME_PLAYER
    );
    setRenderLayer(
      RenderType.translucent(),
      MineCellsBlocks.ALCHEMY_EQUIPMENT_1
    );

    setRenderLayer(RenderType.translucent(), MineCellsFluids.STILL_SEWAGE, MineCellsFluids.FLOWING_SEWAGE);

    ItemProperties.register(
      MineCellsItems.HATTORIS_KATANA,
      ResourceLocation.parse("blocking"),
      (stack, world, entity, i) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
    );

    ItemProperties.register(
      MineCellsItems.CELL_HOLDER,
      MineCells.createId("cells"),
      (stack, world, entity, seed) -> {
        var nbt = LegacyUtil.getOrCreateNbt(stack);
        if (nbt == null) return 0f;

        var cells = nbt.getInt("Cells");
        if (cells > 128) return 1.0f;
        if (cells > 64) return 0.75f;
        if (cells > 0) return 0.5f;
        return 0f;
      }
    );

    MineCellsItems.BOWS.forEach(MineCellsRenderers::registerBowPredicate);
    MineCellsItems.CROSSBOWS.forEach(MineCellsRenderers::registerCrossbowPredicate);
    MineCellsItems.SHIELDS.forEach(MineCellsRenderers::registerShieldPredicate);
  }

  private static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
    event.register(
      (state, world, pos, tintIndex) -> (world == null || pos == null) ? 0x80CC80 : BiomeColors.getAverageFoliageColor(world, pos),
      MineCellsBlocks.WILTED_LEAVES.leaves, MineCellsBlocks.WILTED_LEAVES.hangingLeaves
    );

    // Blocks colored by dimension
    event.register(
      (state, world, pos, tintIndex) -> {
        if (world instanceof Level realWorld) {
          var dim = MineCellsDimension.of(realWorld);
          if (dim == null) return 0xFFC540;
          return dim.getColor();
        }
        return 0xFFC540;
      },
      MineCellsBlocks.SPAWNER_RUNE
    );

    event.register(
      (state, world, pos, tintIndex) -> {
        if (world == null || pos == null) return 0x80CC80;
        //noinspection deprecation
        long l = Mth.getSeed(pos.getX(), pos.getY(), pos.getZ());
        double x = Mth.clamp((((l & 15L) / 15.0F) - 0.5) * 0.5, -1, 1);
        x *= 0.5;
        x += 1;
        var color = BiomeColors.getAverageFoliageColor(world, pos);
        var r = (int) ((color >> 16 & 0xFF) * x);
        var g = (int) ((color >> 8 & 0xFF) * x);
        var b = (int) ((color & 0xFF) * x);
        return (r << 16) | (g << 8) | b;
      },
      MineCellsBlocks.WILTED_LEAVES.wallLeaves
    );

    event.register(
      (state, world, pos, tintIndex) -> world == null ? 0x80CC80 : BiomeColors.getAverageGrassColor(world, pos),
      MineCellsBlocks.WILTED_GRASS_BLOCK, MineCellsBlocks.BLOOMROCK_WILTED_GRASS_BLOCK
    );
  }

  private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
    event.register((stack, tintIndex) -> 0x80CC80,
      MineCellsBlocks.WILTED_LEAVES.leaves, MineCellsBlocks.WILTED_LEAVES.hangingLeaves, MineCellsBlocks.WILTED_LEAVES.wallLeaves,
      MineCellsBlocks.WILTED_GRASS_BLOCK, MineCellsBlocks.BLOOMROCK_WILTED_GRASS_BLOCK
    );

    for (var entry : MineCellsItems.DOORWAY_COLORS.entrySet()) {
      event.register((stack, tintIndex) -> tintIndex == 1 ? entry.getValue() : 0xFFFFFF, entry.getKey());
    }
  }

  // Fabric: LivingEntityFeatureRendererRegistrationCallback (called for every living entity renderer, players included)
  @SuppressWarnings("unchecked")
  private static void addFeatureRenderers(EntityRenderersEvent.AddLayers event) {
    for (var type : event.getEntityTypes()) {
      if (event.getRenderer(type) instanceof LivingEntityRenderer<?, ?> renderer) {
        addFeatureRenderers((LivingEntityRenderer<LivingEntity, EntityModel<LivingEntity>>) renderer);
      }
    }
    for (var skin : event.getSkins()) {
      if (event.getSkin(skin) instanceof LivingEntityRenderer<?, ?> renderer) {
        addFeatureRenderers((LivingEntityRenderer<LivingEntity, EntityModel<LivingEntity>>) renderer);
      }
    }
  }

  private static void addFeatureRenderers(LivingEntityRenderer<LivingEntity, EntityModel<LivingEntity>> entityRenderer) {
    final var iceTexture = ResourceLocation.parse("textures/block/ice.png");
    final var bloodOverlay = MineCells.createId("textures/entity/effect/blood_overlay.png");

    entityRenderer.addLayer(ModelOverlayFeatureRenderer.of(
          (entity) -> ((LivingEntityAccessor) entity).getMineCellsFlag(MineCellsEffectFlags.FROZEN),
          (entity, vertexConsumers) -> ModelOverlayVertexConsumer
            .of(vertexConsumers.getBuffer(RenderType.entityTranslucent(iceTexture)))
            .offset(2.0322f)
            .skipPlanes(),
          true
        ).apply((RenderLayerParent<LivingEntity, EntityModel<LivingEntity>>) entityRenderer));

        entityRenderer.addLayer(ModelOverlayFeatureRenderer.of(
          (entity) -> ((LivingEntityAccessor) entity).getMineCellsFlag(MineCellsEffectFlags.BLEEDING),
          (entity, vertexConsumers) -> ModelOverlayVertexConsumer
            .of(vertexConsumers.getBuffer(RenderType.entityTranslucent(bloodOverlay)))
            .offset(0.0321f)
            .mapUv(OverlayUvMapper.verticalScrollAnimation(-0.06f))
            .skipPlanes(),
          true
        ).apply((RenderLayerParent<LivingEntity, EntityModel<LivingEntity>>) entityRenderer));
  }

  private static void registerBowPredicate(CustomBowItem item) {
    ItemProperties.register(item, MineCells.createId("pulling"), (stack, world, entity, seed) ->
      entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
    );
    ItemProperties.register(item, MineCells.createId("pull"), (stack, world, entity, seed) -> {
      if (entity == null) {
        return 0.0F;
      } else {
        var stackItem = (CustomBowItem) stack.getItem();
        return entity.getUseItem() != stack
          ? 0.0F
          : (float) entity.getTicksUsingItem() / stackItem.getDrawTime(entity, stack);
      }
    });
  }

  private static void registerCrossbowPredicate(CustomCrossbowItem item) {
    ItemProperties.register(item, MineCells.createId("pull"), (stack, world, entity, seed) -> {
      if (entity == null) {
        return 0.0F;
      } else {
        var stackItem = (CustomCrossbowItem) stack.getItem();
        return CrossbowItem.isCharged(stack)
          ? 0.0F
          : (float) entity.getTicksUsingItem() / stackItem.getDrawTime(entity, stack);
      }
    });

    ItemProperties.register(
      item,
      MineCells.createId("pulling"),
      (stack, world, entity, seed) -> entity != null
        && entity.isUsingItem()
        && entity.getUseItem() == stack
        && !CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);

    ItemProperties.register(
      item,
      MineCells.createId("charged"),
      (stack, world, entity, seed) -> CrossbowItem.isCharged(stack) ? 1.0F : 0.0F
    );
  }

  private static void registerShieldPredicate(Item item) {
    ItemProperties.register(item, MineCells.createId("blocking"), (stack, world, entity, seed) ->
      entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
    );
  }
}
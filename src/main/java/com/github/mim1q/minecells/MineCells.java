package com.github.mim1q.minecells;

import com.github.mim1q.minecells.cc.MineCellsLevelCC;
import com.github.mim1q.minecells.config.MineCellsCommonConfig;
import com.github.mim1q.minecells.data.spawner_runes.SpawnerRunesReloadListener;
import com.github.mim1q.minecells.item.weapon.melee.CustomMeleeWeapon;
import com.github.mim1q.minecells.misc.SpecialWeaponLootEntry;
import com.github.mim1q.minecells.network.ServerPacketHandler;
import com.github.mim1q.minecells.registry.*;
import com.github.mim1q.minecells.structure.MineCellsStructures;
import com.github.mim1q.minecells.world.feature.MineCellsFeatures;
import com.github.mim1q.minecells.world.feature.MineCellsPlacementModifiers;
import com.github.mim1q.minecells.world.feature.MineCellsPlacerTypes;
import com.github.mim1q.minecells.world.feature.MineCellsStructurePlacementTypes;
import dev.mim1q.gimm1q.Gimm1q;
import dev.mim1q.gimm1q.valuecalculators.ValueCalculatorsReloadedCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(MineCells.MOD_ID)
public class MineCells {

  public static final MineCellsCommonConfig COMMON_CONFIG = MineCellsCommonConfig.createAndLoad();
  public static final SpawnerRunesReloadListener SPAWNER_RUNE_DATA = new SpawnerRunesReloadListener();

  public static final String MOD_ID = "minecells";
  public static final Logger LOGGER = LogManager.getLogger();

  /** Registered in {@link #onInitialize()} (inside RegisterEvent), not in the static initializer. */
  public static LootPoolEntryType SPECIAL_WEAPON_LOOT_ENTRY;

  private static boolean registered = false;

  public MineCells(IEventBus modBus, ModContainer container) {
    Gimm1q.init(modBus);

    // Vanilla registries are frozen outside of RegisterEvent. All of them are unfrozen for the whole
    // registration phase, so the original Fabric-style init() chain runs once, in the first RegisterEvent
    // (Attributes come first in NeoForge's registration order).
    modBus.addListener(EventPriority.HIGHEST, RegisterEvent.class, event -> {
      if (event.getRegistryKey().equals(Registries.ATTRIBUTE)) {
        onInitialize();
      }
    });
    modBus.addListener(EntityAttributeCreationEvent.class, MineCellsEntities::registerAttributes);
    modBus.addListener(net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.class, MineCellsEntities::registerSpawnPlacements);
    MineCellsLevelCC.init(modBus);

    NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, event -> event.addListener(SPAWNER_RUNE_DATA));
    NeoForge.EVENT_BUS.addListener(BlockEvent.BlockToolModificationEvent.class, MineCellsStrippables::onToolModification);

    ValueCalculatorsReloadedCallback.EVENT.register(ids -> {
      CustomMeleeWeapon.updateAttributes();
    });

    if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
      MineCellsClient.init(modBus, container);
    }
  }

  private static void onInitialize() {
    if (registered) return;
    registered = true;

    SPECIAL_WEAPON_LOOT_ENTRY = Registry.register(
      BuiltInRegistries.LOOT_POOL_ENTRY_TYPE,
      createId("special_weapon"),
      new LootPoolEntryType(SpecialWeaponLootEntry.CODEC)
    );

    COMMON_CONFIG.save();
    MineCellsEntities.init();
    MineCellsSounds.init();
    MineCellsBlocks.init();
    MineCellsBlockEntities.init();
    MineCellsFluids.init();
    MineCellsItems.init();
    MineCellsStatusEffects.init();
    MineCellsParticles.init();
    MineCellsStructures.init();
    MineCellsPlacerTypes.init();
    MineCellsStructureProcessorTypes.init();
    MineCellsFeatures.init();
    MineCellsStructurePlacementTypes.init();
    MineCellsPlacementModifiers.init();
    MineCellsPointOfInterestTypes.init();
    MineCellsCommands.init();
    MineCellsGameRules.init();
    MineCellsRecipeTypes.init();
    MineCellsScreenHandlerTypes.init();
    ServerPacketHandler.init();
  }

  public static ResourceLocation createId(String path) {
    return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
  }
}

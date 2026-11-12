package com.github.mim1q.minecells.registry;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.entity.*;
import com.github.mim1q.minecells.entity.boss.ConciergeEntity;
import com.github.mim1q.minecells.entity.boss.ConjunctiviusEntity;
import com.github.mim1q.minecells.entity.nonliving.ElevatorEntity;
import com.github.mim1q.minecells.entity.nonliving.ShockwavePlacer;
import com.github.mim1q.minecells.entity.nonliving.SpawnerRuneEntity;
import com.github.mim1q.minecells.entity.nonliving.TentacleWeaponEntity;
import com.github.mim1q.minecells.entity.nonliving.obelisk.ConciergeObeliskEntity;
import com.github.mim1q.minecells.entity.nonliving.obelisk.ConjunctiviusObeliskEntity;
import com.github.mim1q.minecells.entity.nonliving.obelisk.EliteObeliskEntity;
import com.github.mim1q.minecells.entity.nonliving.projectile.*;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class MineCellsEntities {
  public static final Set<SpawnEggItem> SPAWN_EGGS = new HashSet<>();

  public static final EntityType<LeapingZombieEntity> LEAPING_ZOMBIE = registerEntity("leaping_zombie", MobCategory.MONSTER, LeapingZombieEntity::new, 0.75F, 1.9F);
  public static final EntityType<ShockerEntity> SHOCKER = registerEntity("shocker", MobCategory.MONSTER, ShockerEntity::new, 0.9F, 3.0F);
  public static final EntityType<GrenadierEntity> GRENADIER = registerEntity("grenadier", MobCategory.MONSTER, GrenadierEntity::new, 0.8F, 1.9F);
  public static final EntityType<DisgustingWormEntity> DISGUSTING_WORM = registerEntity("disgusting_worm", MobCategory.MONSTER, DisgustingWormEntity::new, 0.9F, 0.6F);
  public static final EntityType<InquisitorEntity> INQUISITOR = registerEntity("inquisitor", MobCategory.MONSTER, InquisitorEntity::new, 0.75F, 1.9F);
  public static final EntityType<KamikazeEntity> KAMIKAZE = registerEntity("kamikaze", MobCategory.MONSTER, KamikazeEntity::new, 0.75F, 0.75F);
  public static final EntityType<ProtectorEntity> PROTECTOR = registerEntity("protector", MobCategory.MONSTER, ProtectorEntity::new, 0.75F, 1.9F);
  public static final EntityType<UndeadArcherEntity> UNDEAD_ARCHER = registerEntity("undead_archer", MobCategory.MONSTER, UndeadArcherEntity::new, 0.75F, 1.9F);
  public static final EntityType<ShieldbearerEntity> SHIELDBEARER = registerEntity("shieldbearer", MobCategory.MONSTER, ShieldbearerEntity::new, 0.75F, 1.9F);
  public static final EntityType<MutatedBatEntity> MUTATED_BAT = registerEntity("mutated_bat", MobCategory.MONSTER, MutatedBatEntity::new, 0.9F, 0.9F);
  public static final EntityType<SewersTentacleEntity> SEWERS_TENTACLE = registerEntity("sewers_tentacle", MobCategory.MONSTER, SewersTentacleEntity::new, EntityDimensions.scalable(0.75F, 2.25F));
  public static final EntityType<RancidRatEntity> RANCID_RAT = registerEntity("rancid_rat", MobCategory.MONSTER, RancidRatEntity::new, 0.5F, 0.75F);
  public static final EntityType<RunnerEntity> RUNNER = registerEntity("runner", MobCategory.MONSTER, RunnerEntity::new, 0.8F, 2.1F);
  public static final EntityType<ScorpionEntity> SCORPION = registerEntity("scorpion", MobCategory.MONSTER, ScorpionEntity::new, 0.8F, 1.5F);
  public static final EntityType<FlyEntity> BUZZCUTTER = registerEntity("buzzcutter", MobCategory.MONSTER, FlyEntity::new, 0.75F, 0.75F);
  public static final EntityType<SweeperEntity> SWEEPER = registerEntity("sweeper", MobCategory.MONSTER, SweeperEntity::new, 0.9F, 1.6F);
  public static final EntityType<ConjunctiviusEntity> CONJUNCTIVIUS = registerEntity("conjunctivius", MobCategory.MONSTER, ConjunctiviusEntity::new, 5.0F, 5.0F);
  public static final EntityType<ConciergeEntity> CONCIERGE = registerEntity("concierge", MobCategory.MONSTER, ConciergeEntity::new, 1.8F, 3.5F);
  public static final EntityType<GrenadeEntity> GRENADE = registerEntity("grenade", MobCategory.MISC, GrenadeEntity::new, 0.5F, 0.5F);
  public static final EntityType<BigGrenadeEntity> BIG_GRENADE = registerEntity("big_grenade", MobCategory.MISC, BigGrenadeEntity::new, 0.75F, 0.75F);
  public static final EntityType<DisgustingWormEggEntity> DISGUSTING_WORM_EGG = registerEntity("disgusting_worm_egg", MobCategory.MISC, DisgustingWormEggEntity::new, 0.375F, 0.375F);
  public static final EntityType<MagicOrbEntity> MAGIC_ORB = registerEntity("magic_orb", MobCategory.MISC, MagicOrbEntity::new, 0.75F, 0.75F);
  public static final EntityType<ScorpionSpitEntity> SCORPION_SPIT = registerEntity("scorpion_spit", MobCategory.MISC, ScorpionSpitEntity::new, 0.5F, 0.5F);
  public static final EntityType<ConjunctiviusProjectileEntity> CONJUNCTIVIUS_PROJECTILE = registerEntity("conjunctivius_projectile", MobCategory.MISC, ConjunctiviusProjectileEntity::new, 0.5F, 0.5F);
  public static final EntityType<CustomArrowEntity> CUSTOM_ARROW = registerEntity("custom_arrow", MobCategory.MISC, CustomArrowEntity::new, 0.5F, 0.5F);
  public static final EntityType<ElevatorEntity> ELEVATOR = registerEntity("elevator", MobCategory.MISC, ElevatorEntity::new, 2.0F, 0.5F);
  public static final EntityType<TentacleWeaponEntity> TENTACLE_WEAPON = registerEntity("tentacle_weapon", MobCategory.MISC, TentacleWeaponEntity::new, 0.1F, 0.1F);

  public static final EntityType<SpawnerRuneEntity> SPAWNER_RUNE = registerEntity("spawner_rune", MobCategory.MISC, SpawnerRuneEntity::new, EntityDimensions.scalable(1.0F, 1.0F));

  public static final EntityType<ConjunctiviusObeliskEntity> CONJUNCTIVIUS_OBELISK = registerEntity("conjunctivius_obelisk", MobCategory.MISC, ConjunctiviusObeliskEntity::new, EntityDimensions.scalable(1.75F, 2.5F));
  public static final EntityType<ConciergeObeliskEntity> CONCIERGE_OBELISK = registerEntity("concierge_obelisk", MobCategory.MISC, ConciergeObeliskEntity::new, EntityDimensions.scalable(1.75F, 2.5F));
  public static final EntityType<EliteObeliskEntity> ELITE_OBELISK = registerEntity("elite_obelisk", MobCategory.MISC, EliteObeliskEntity::new, EntityDimensions.scalable(1.75F, 2.5F));

  public static final EntityType<ShockwavePlacer> SHOCKWAVE_PLACER = registerEntity("shockwave_placer", MobCategory.MISC, ShockwavePlacer::new, 0.1F, 0.1F);

  public static final SpawnEggItem LEAPING_ZOMBIE_SPAWN_EGG = registerSpawnEgg(LEAPING_ZOMBIE, 0x5B7B53, 0x8DBB4E);
  public static final SpawnEggItem SHOCKER_SPAWN_EGG = registerSpawnEgg(SHOCKER, 0x2B5369, 0x5FBED1);
  public static final SpawnEggItem GRENADIER_SPAWN_EGG = registerSpawnEgg(GRENADIER, 0x8B3D56, 0xDB7CDB);
  public static final SpawnEggItem DISGUSTING_WORM_SPAWN_EGG = registerSpawnEgg(DISGUSTING_WORM, 0x67DFCF, 0xFF44C6);
  public static final SpawnEggItem INQUISITOR_SPAWN_EGG = registerSpawnEgg(INQUISITOR, 0xFFFFFF, 0xE52806);
  public static final SpawnEggItem KAMIKAZE_SPAWN_EGG = registerSpawnEgg(KAMIKAZE, 0x0A6F47, 0x15FF4E);
  public static final SpawnEggItem PROTECTOR_SPAWN_EGG = registerSpawnEgg(PROTECTOR, 0xC0861D, 0x5FBED1);
  public static final SpawnEggItem UNDEAD_ARCHER_SPAWN_EGG = registerSpawnEgg(UNDEAD_ARCHER, 0x4C854A, 0x755240);
  public static final SpawnEggItem SHIELDBEARER_SPAWN_EGG = registerSpawnEgg(SHIELDBEARER, 0x8459AA, 0xA2A9B6);
  public static final SpawnEggItem MUTATED_BAT_SPAWN_EGG = registerSpawnEgg(MUTATED_BAT, 0xD279D2, 0xD33D3D);
  public static final SpawnEggItem SEWERS_TENTACLE_SPAWN_EGG = registerSpawnEgg(SEWERS_TENTACLE, 0x3983B9, 0xFFF0C6);
  public static final SpawnEggItem RANCID_RAT_SPAWN_EGG = registerSpawnEgg(RANCID_RAT, 0x68607C, 0xF17E5D);
  public static final SpawnEggItem RUNNER_SPAWN_EGG = registerSpawnEgg(RUNNER, 0xE43E2C, 0xF9F9F9);
  public static final SpawnEggItem SCORPION_SPAWN_EGG = registerSpawnEgg(SCORPION, 0x6DBCD5, 0x4B3A5B);
  public static final SpawnEggItem BUZZCUTTER_SPAWN_EGG = registerSpawnEgg(BUZZCUTTER, 0xEB1F51, 0xFFCC00);
  public static final SpawnEggItem SWEEPER_SPAWN_EGG = registerSpawnEgg(SWEEPER, 0x5C73BF, 0xFFCC00);

  public static void init() {
    // Entity types are registered by the static initializers above (called inside RegisterEvent).
  }

  /** Fabric: FabricDefaultAttributeRegistry.register(...) in init(). */
  public static void registerAttributes(EntityAttributeCreationEvent event) {
    event.put(LEAPING_ZOMBIE, LeapingZombieEntity.createLeapingZombieAttributes().build());
    event.put(SHOCKER, ShockerEntity.createShockerAttributes().build());
    event.put(GRENADIER, GrenadierEntity.createGrenadierAttributes().build());
    event.put(DISGUSTING_WORM, DisgustingWormEntity.createDisgustingWormAttributes().build());
    event.put(INQUISITOR, InquisitorEntity.createInquisitorAttributes().build());
    event.put(KAMIKAZE, KamikazeEntity.createKamikazeAttributes().build());
    event.put(PROTECTOR, ProtectorEntity.createProtectorAttributes().build());
    event.put(UNDEAD_ARCHER, UndeadArcherEntity.createUndeadArcherAttributes().build());
    event.put(SHIELDBEARER, ShieldbearerEntity.createShieldbearerAttributes().build());
    event.put(MUTATED_BAT, MutatedBatEntity.createMutatedBatAttributes().build());
    event.put(SEWERS_TENTACLE, SewersTentacleEntity.createSewersTentacleAttributes().build());
    event.put(RANCID_RAT, RancidRatEntity.createRancidRatAttributes().build());
    event.put(RUNNER, RunnerEntity.createRunnerAttributes().build());
    event.put(SCORPION, ScorpionEntity.createScorpionAttributes().build());
    event.put(BUZZCUTTER, FlyEntity.createFlyAttributes().build());
    event.put(SWEEPER, SweeperEntity.createSweeperAttributes().build());
    event.put(CONJUNCTIVIUS, ConjunctiviusEntity.createConjunctiviusAttributes().build());
    event.put(CONCIERGE, ConciergeEntity.createConciergeAttributes().build());
  }

  /**
   * Upstream registers no spawn restrictions, so vanilla falls back to NO_RESTRICTIONS /
   * MOTION_BLOCKING_NO_LEAVES / always-true predicate. NeoForge logs an error for natural spawns without an
   * explicit entry, so the same defaults are registered explicitly (no behaviour change).
   */
  public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
    for (var type : List.of(RUNNER, GRENADIER, MUTATED_BAT, LEAPING_ZOMBIE)) {
      event.register(
        type,
        SpawnPlacementTypes.NO_RESTRICTIONS,
        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        (entityType, level, spawnType, pos, random) -> true,
        RegisterSpawnPlacementsEvent.Operation.REPLACE
      );
    }
  }

  private static SpawnEggItem registerSpawnEgg(EntityType<? extends Mob> type, int primaryColor, int secondaryColor) {
    var egg = Registry.register(
      BuiltInRegistries.ITEM,
      MineCells.createId(EntityType.getKey(type).getPath() + "_spawn_egg"),
      new SpawnEggItem(type, 0xFFFFFF, 0xFFFFFF, new Item.Properties())
    );
    SPAWN_EGGS.add(egg);
    return egg;
  }

  private static <T extends Entity> EntityType<T> registerEntity(String name, MobCategory spawnGroup, EntityType.EntityFactory<T> factory, EntityDimensions dimensions) {
    return Registry.register(
      BuiltInRegistries.ENTITY_TYPE,
      MineCells.createId(name),
      // Same as Fabric's FabricEntityTypeBuilder#build(): sized(w, h), tracking range 5, update interval 3.
      // Fabric passes null to build(); vanilla on NeoForge looks the id up in the datafixer schema and needs it.
      EntityType.Builder.of(factory, spawnGroup)
        .clientTrackingRange(5)
        .updateInterval(3)
        .sized(dimensions.width(), dimensions.height())
        .build(MineCells.createId(name).toString())
    );
  }

  private static <T extends Entity> EntityType<T> registerEntity(String name, MobCategory spawnGroup, EntityType.EntityFactory<T> factory, float width, float height) {
    return registerEntity(name, spawnGroup, factory, EntityDimensions.fixed(width, height));
  }

  public static List<ItemStack> getSpawnEggStacks() {
    return SPAWN_EGGS.stream().map(Item::getDefaultInstance).toList();
  }
}

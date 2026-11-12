package com.github.mim1q.minecells.registry;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.portal.DoorwayPortalBlock;
import com.github.mim1q.minecells.item.CellHolderItem;
import com.github.mim1q.minecells.item.DoorwayItem;
import com.github.mim1q.minecells.item.HealthFlaskItem;
import com.github.mim1q.minecells.item.ResetRuneItem;
import com.github.mim1q.minecells.item.skill.PhaserItem;
import com.github.mim1q.minecells.item.weapon.*;
import com.github.mim1q.minecells.item.weapon.bow.*;
import com.github.mim1q.minecells.item.weapon.melee.CustomMeleeWeapon;
import com.github.mim1q.minecells.item.weapon.shield.CustomShieldItem;
import com.github.mim1q.minecells.item.weapon.shield.CustomShieldType;
import com.github.mim1q.minecells.util.LegacyUtil;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MineCellsItems {
  public static Map<DoorwayItem, Integer> DOORWAY_COLORS = new LinkedHashMap<>();
  public static List<CustomBowItem> BOWS = new ArrayList<>();
  public static List<CustomCrossbowItem> CROSSBOWS = new ArrayList<>();
  public static List<Item> OTHER_RANGED = new ArrayList<>();
  public static List<CustomShieldItem> SHIELDS = new ArrayList<>();

  public static final Item ELEVATOR_MECHANISM = register(
    new Item(new Item.Properties()),
    "elevator_mechanism"
  );

//  public static final Item BLANK_RUNE = register(
//    new Item(new Item.Settings().maxCount(1)),
//    "blank_rune"
//  );

  public static final Item CONJUNCTIVIUS_RESPAWN_RUNE = register(
    new Item(new Item.Properties().stacksTo(1)),
    "conjunctivius_respawn_rune"
  );

  public static final Item CONCIERGE_RESPAWN_RUNE = register(
    new Item(new Item.Properties().stacksTo(1)),
    "concierge_respawn_rune"
  );

  public static final Item VINE_RUNE = register(
    new Item(new Item.Properties().stacksTo(1).durability(8)),
    "vine_rune"
  );

  public static final Item RESET_RUNE = register(
    new ResetRuneItem(new Item.Properties().stacksTo(1)),
    "reset_rune"
  );

  public static final Item GUTS = register(
    new Item(new Item.Properties().food(Foods.BEEF)),
    "guts"
  );

  public static final Item MONSTERS_EYE = register(
    new Item(new Item.Properties().food(Foods.COOKED_BEEF)),
    "monsters_eye"
  );

  public static final Item SEWAGE_BUCKET = register(
    new BucketItem(MineCellsFluids.STILL_SEWAGE, new Item.Properties()
      .stacksTo(1)
      .craftRemainder(Items.BUCKET)
    ),
    "sewage_bucket"
  );

  public static final Item ANCIENT_SEWAGE_BUCKET = register(
    new BucketItem(MineCellsFluids.STILL_ANCIENT_SEWAGE, new Item.Properties()
      .stacksTo(1)
      .craftRemainder(Items.BUCKET)
    ),
    "ancient_sewage_bucket"
  );

  public static final Item CELL_HOLDER = register(
    new CellHolderItem(new Item.Properties().stacksTo(1)),
    "cell_holder"
  );

  // Weapons
  public static final Tier CELL_INFUSED_STEEL_MATERIAL = new Tier() {
    @Override
    public int getUses() {
      return 700;
    }

    @Override
    public float getSpeed() {
      return 6f;
    }

    @Override
    public float getAttackDamageBonus() {
      return 2f;
    }

    @Override
    public TagKey<Block> getIncorrectBlocksForDrops() {
      return BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
    }

    @Override
    public int getEnchantmentValue() {
      return 18;
    }

    @Override
    public Ingredient getRepairIngredient() {
      return Ingredient.of(CELL_INFUSED_STEEL);
    }
  };

  public static final Item ASSASSINS_DAGGER = register(new AssassinsDaggerItem(
      new Item.Properties()
        .stacksTo(1)
        .durability(1200)
    ), "assassins_dagger"
  );

  public static final Item BLOOD_SWORD = register(new BloodSwordItem(
      new Item.Properties()
        .stacksTo(1)
        .durability(1200)
    ), "blood_sword"
  );

  public static final Item CURSED_SWORD = register(new CursedSwordItem(
      new Item.Properties()
        .stacksTo(1)
        .durability(600)
    ), "cursed_sword"
  );

  public static final TentacleItem TENTACLE = register(
    new TentacleItem(new Item.Properties()
      .stacksTo(1)
      .durability(800)
      .rarity(Rarity.EPIC)
    ), "tentacle"
  );

  public static final Item HATTORIS_KATANA = register(
    new HattorisKatanaItem(new Item.Properties()
      .stacksTo(1)
      .durability(1200)
    ), "hattoris_katana"
  );

  public static final Item BROADSWORD = register(new CustomMeleeWeapon(
      "broadsword",
      new Item.Properties()
        .stacksTo(1)
        .durability(1000)
    ), "broadsword"
  );

  public static final Item BALANCED_BLADE = register(new BalancedBladeItem(
      new Item.Properties()
        .stacksTo(1)
        .durability(1200)
    ), "balanced_blade"
  );

  public static final Item CROWBAR = register(new CrowbarItem(
      new Item.Properties()
        .stacksTo(1)
        .durability(1100)
    ), "crowbar"
  );

  public static final Item NUTCRACKER = register(new NutcrackerItem(
      new Item.Properties()
        .stacksTo(1)
        .durability(1000)
    ), "nutcracker"
  );

  public static final Item FROST_BLAST = register(new FrostBlastItem(
      new Item.Properties()
        .stacksTo(1)
        .durability(32)
    ), "frost_blast"
  );

  public static final Item FLINT = register(new FlintItem(
      new Item.Properties()
        .stacksTo(1)
        .durability(1000)
        .rarity(Rarity.EPIC)
    ), "flint"
  );

  public static final Item SPITE_SWORD = register(new SpiteSwordItem(
      new Item.Properties()
        .stacksTo(1)
        .durability(1200)
    ), "spite_sword"
  );

  // Skills
  public static final PhaserItem PHASER = register(new PhaserItem(
      new Item.Properties()
        .stacksTo(1)
        .durability(32)
    ), "phaser"
  );

  public static final Item HEALTH_FLASK = register(
    new HealthFlaskItem(new Item.Properties()
      .stacksTo(16)
    ), "health_flask"
  );

  //#region Ranged weapons
  // Bows
  public static final CustomBowItem MULTIPLE_NOCKS_BOW = registerBowItem(
    "multiple_nocks_bow", new MultipleNocksBowItem(new Item.Properties().stacksTo(1).durability(500))
  );
  public static final CustomBowItem BOW_AND_ENDLESS_QUIVER = registerBowItem(
    "bow_and_endless_quiver", new CustomBowItem(new Item.Properties().stacksTo(1).durability(400), CustomArrowType.ENDLESS)
  );
  public static final CustomBowItem MARKSMANS_BOW = registerBowItem(
    "marksmans_bow", new CustomBowItem(new Item.Properties().stacksTo(1).durability(450), CustomArrowType.MARKSMAN)
  );
  public static final CustomBowItem INFANTRY_BOW = registerBowItem(
    "infantry_bow", new CustomBowItem(new Item.Properties().stacksTo(1).durability(450), CustomArrowType.INFANTRY)
  );
  public static final CustomBowItem QUICK_BOW = registerBowItem(
    "quick_bow", new QuickBowItem(new Item.Properties().stacksTo(1).durability(800))
  );
  public static final CustomBowItem ICE_BOW = registerBowItem(
    "ice_bow", new CustomBowItem(new Item.Properties().stacksTo(1).durability(400), CustomArrowType.ICE)
  );
  public static final CustomBowItem NERVES_OF_STEEL = registerBowItem(
    "nerves_of_steel", new NervesOfSteelItem(new Item.Properties().stacksTo(1).durability(450))
  );

  // Crossbows
  public static final CustomBowItem HEAVY_CROSSBOW = registerCrossbowItem(
    "heavy_crossbow", new HeavyCrossbowItem(new Item.Properties().stacksTo(1).durability(600).rarity(Rarity.EPIC))
  );
  public static final CustomBowItem EXPLOSIVE_CROSSBOW = registerCrossbowItem(
    "explosive_crossbow", new CustomCrossbowItem(new Item.Properties().stacksTo(1).durability(500), CustomArrowType.EXPLOSIVE_BOLT)
  );

  // Shields
  public static final CustomShieldItem CUDGEL = registerShield(
    "cudgel", new CustomShieldItem(new Item.Properties().stacksTo(1).durability(500), CustomShieldType.CUDGEL)
  );

  public static final CustomShieldItem RAMPART = registerShield(
    "rampart", new CustomShieldItem(new Item.Properties().stacksTo(1).durability(400), CustomShieldType.RAMPART)
  );

  public static final CustomShieldItem ASSAULT_SHIELD = registerShield(
    "assault_shield", new CustomShieldItem(new Item.Properties().stacksTo(1).durability(600), CustomShieldType.ASSAULT)
  );

  public static final CustomShieldItem BLOODTHIRSTY_SHIELD = registerShield(
    "bloodthirsty_shield", new CustomShieldItem(new Item.Properties().stacksTo(1).durability(500), CustomShieldType.BLOOD)
  );

  public static final CustomShieldItem GREED_SHIELD = registerShield(
    "greed_shield", new CustomShieldItem(new Item.Properties().stacksTo(1).durability(300), CustomShieldType.GREED)
  );

  public static final CustomShieldItem ICE_SHIELD = registerShield(
    "ice_shield", new CustomShieldItem(new Item.Properties().stacksTo(1).durability(360), CustomShieldType.ICE)
  );

  // Other
  public static final Item ELECTRIC_WHIP = registerOtherRanged(
    "electric_whip", new ElectricWhipItem(new Item.Properties().stacksTo(1).durability(450))
  );
  public static final Item LIGHTNING_BOLT = registerOtherRanged(
    "lightning_bolt", new LightningBoltItem(new Item.Properties().stacksTo(1).durability(600))
  );
  public static final Item THROWING_KNIFE = registerOtherRanged(
    "throwing_knife", new SingleUseProjectileItem(new Item.Properties(), CustomArrowType.THROWING_KNIFE)
  );
  public static final Item FIREBRANDS = registerOtherRanged(
    "firebrands", new SingleUseProjectileItem(new Item.Properties(), CustomArrowType.FIREBRANDS)
  );
  //#endregion

  //#region Simple crafting ingredients
  public static final Item MONSTER_CELL = registerSimpleItem("monster_cell");
  public static final Item BOSS_STEM_CELL = registerSimpleItem("boss_stem_cell");
  public static final Item EXPLOSIVE_BULB = registerSimpleItem("explosive_bulb");
  public static final Item INFECTED_FLESH = register(new Item(
    new Item.Properties().food(
      new FoodProperties.Builder()
        .nutrition(2)
        .saturationModifier(0.3F)
        .effect(new MobEffectInstance(MobEffects.POISON, 100, 0), 1)
        .build()
    )
  ), "infected_flesh");
  public static final Item CELL_INFUSED_STEEL = registerSimpleItem("cell_infused_steel");
  public static final Item METAL_SHARDS = registerSimpleItem("metal_shards");
  public static final Item BUZZCUTTER_FANG = registerSimpleItem("buzzcutter_fang");
  public static final Item MOLTEN_CHUNK = registerSimpleItem("molten_chunk");
  public static final Item SEWER_CALAMARI = register(new Item(
    new Item.Properties().food((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.3F).build())
  ), "sewer_calamari");
  public static final Item COOKED_SEWER_CALAMARI = register(new Item(
    new Item.Properties().food((new FoodProperties.Builder()).nutrition(8).saturationModifier(0.8F).build())
  ), "cooked_sewer_calamari");
  public static final Item TRANSPOSITION_CORE = registerSimpleItem("transposition_core");
  public static final Item BLOOD_BOTTLE = registerSimpleItem("blood_bottle");
  public static final Item ARCANE_GOO = registerSimpleItem("arcane_goo");

  public static final Item ICE_ARROW = registerSimpleItem("ice_arrow");
  public static final Item EXPLOSIVE_BOLT = registerSimpleItem("explosive_bolt");
  //#endregion

  static {
    registerDoorwayItem(MineCellsBlocks.PRISON_DOORWAY);
    registerDoorwayItem(MineCellsBlocks.PROMENADE_DOORWAY);
    registerDoorwayItem(MineCellsBlocks.RAMPARTS_DOORWAY);
    registerDoorwayItem(MineCellsBlocks.INSUFFERABLE_CRYPT_DOORWAY);
    registerDoorwayItem(MineCellsBlocks.BLACK_BRIDGE_DOORWAY);
  }

  public static void init() {
    // Fabric: AttackBlockCallback (fires on both logical sides when a player starts hitting a block)
    NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.LeftClickBlock.class, event -> {
      if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) return;
      var player = event.getEntity();
      var world = event.getLevel();
      var pos = event.getPos();
      ItemStack stack = player.getItemInHand(player.getUsedItemHand());
      if (stack.is(CROWBAR) && world.getBlockState(pos).is(BlockTags.WOODEN_DOORS)) {
        if (world.getBlockState(pos.below()).is(BlockTags.WOODEN_DOORS)) {
          world.destroyBlock(pos.below(), false, player);
        }
        world.destroyBlock(pos, false, player);
        LegacyUtil.getOrCreateNbt(stack).putLong("lastDoorBreakTime", world.getGameTime());
        event.setCanceled(true); // InteractionResult.SUCCESS
      }
    });
  }

  public static <E extends Item> E register(E item, String name) {
    Registry.register(BuiltInRegistries.ITEM, MineCells.createId(name), item);
    return item;
  }

  public static Item registerSimpleItem(String name) {
    return register(new Item(new Item.Properties()), name);
  }

  public static DoorwayItem registerDoorwayItem(DoorwayPortalBlock doorway) {
    var item = register(
      new DoorwayItem(new Item.Properties(), doorway),
      doorway.type.dimension.key.location().getPath() + "_doorway"
    );
    DOORWAY_COLORS.put(item, doorway.type.color);
    return item;
  }

  public static CustomBowItem registerBowItem(String name, CustomBowItem bow) {
    var item = register(bow, name);
    BOWS.add(item);
    return item;
  }

  public static CustomCrossbowItem registerCrossbowItem(String name, CustomCrossbowItem crossbow) {
    var item = register(crossbow, name);
    CROSSBOWS.add(item);
    return item;
  }

  public static Item registerOtherRanged(String name, Item item) {
    var registered = register(item, name);
    OTHER_RANGED.add(registered);
    return registered;
  }

  public static CustomShieldItem registerShield(String name, CustomShieldItem item) {
    var registered = register(item, name);
    SHIELDS.add(registered);
    return registered;
  }
}

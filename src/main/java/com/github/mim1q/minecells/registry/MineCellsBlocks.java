package com.github.mim1q.minecells.registry;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.*;
import com.github.mim1q.minecells.block.portal.DoorwayPortalBlock;
import com.github.mim1q.minecells.block.portal.DoorwayPortalBlock.DoorwayType;
import com.github.mim1q.minecells.block.portal.TeleporterBlock;
import com.github.mim1q.minecells.block.setupblocks.BeamPlacerBlock;
import com.github.mim1q.minecells.block.setupblocks.ElevatorAssemblerBlock;
import com.github.mim1q.minecells.block.setupblocks.MonsterBoxBlock;
import com.github.mim1q.minecells.registry.featureset.*;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class MineCellsBlocks {
  private static final List<DyeColor> ORDERED_COLORS = List.of(
    DyeColor.WHITE, DyeColor.LIGHT_GRAY, DyeColor.GRAY, DyeColor.BLACK,
    DyeColor.BROWN, DyeColor.RED, DyeColor.ORANGE, DyeColor.YELLOW,
    DyeColor.LIME, DyeColor.GREEN, DyeColor.CYAN, DyeColor.LIGHT_BLUE,
    DyeColor.BLUE, DyeColor.PURPLE, DyeColor.MAGENTA, DyeColor.PINK
  );

  public static final List<FlagBlock> FLAG_BLOCKS = new ArrayList<>();
  public static final HashMap<ResourceLocation, DoorwayPortalBlock> DOORWAY_PORTALS = new HashMap<>();

  public static final Block ELEVATOR_ASSEMBLER = registerBlockWithItem(new ElevatorAssemblerBlock(), "elevator_assembler");
  public static final Block CELL_CRAFTER = registerBlockWithItem(new CellCrafterBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD).noOcclusion()), "cell_crafter");
  public static final Block UNBREAKABLE_CELL_CRAFTER = registerBlockWithItem(new CellCrafterBlock(BlockBehaviour.Properties.ofFullCopy(CELL_CRAFTER).strength(-1.0F, 3600000.0F)), "unbreakable_cell_crafter");
  public static final Block BIG_CHAIN = registerBlockWithItem(new BigChainBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHAIN)), "big_chain");
  public static final Block HARDSTONE = registerBlockWithItem(new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK)), "hardstone");
  public static final Block WILTED_GRASS_BLOCK = registerBlockWithItem(new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.GRASS_BLOCK).mapColor(MapColor.WARPED_NYLIUM)), "wilted_grass_block");
  public static final Block BLOOMROCK_WILTED_GRASS_BLOCK = registerBlockWithItem(new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.GRASS_BLOCK).mapColor(MapColor.WARPED_NYLIUM)), "bloomrock_wilted_grass_block");
  public static final ChainBlock UNBREAKABLE_CHAIN = registerBlockWithItem(new ChainBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHAIN).strength(-1.0F, 3600000.0F)), "unbreakable_chain");

  // Block sets
  public static final WoodSet PUTRID_WOOD = new WoodSet(MineCells.createId("putrid"), MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS));
  public static final FullStoneSet PRISON_STONE = new FullStoneSet(MineCells.createId("prison_stone"), "", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));
  public static final StoneSet PRISON_COBBLESTONE = new StoneSet(MineCells.createId("prison_cobblestone"), "", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.COBBLESTONE));
  public static final StoneSet PRISON_BRICKS = new StoneSet(MineCells.createId("prison_brick"), "s", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS));
  public static final StoneSet SMALL_PRISON_BRICKS = new StoneSet(MineCells.createId("small_prison_brick"), "s", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS));
  public static final StoneSet CRACKED_PRISON_BRICKS = new StoneSet(MineCells.createId("cracked_prison_brick"), "s", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS));
  public static final StoneSet BLOOMROCK = new StoneSet(MineCells.createId("bloomrock"), "", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));
  public static final StoneSet BLOOMROCK_BRICKS = new StoneSet(MineCells.createId("bloomrock_brick"), "s", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS));
  public static final StoneSet CRACKED_BLOOMROCK_BRICKS = new StoneSet(MineCells.createId("cracked_bloomrock_brick"), "s", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS));
  public static final StoneSet BLOOMROCK_TILES = new StoneSet(MineCells.createId("bloomrock_tile"), "s", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS));
  public static final StoneSet SEPTITE = new StoneSet(MineCells.createId("septite"), "", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));
  public static final StoneSet SEPTITE_BRICKS = new StoneSet(MineCells.createId("septite_brick"), "s", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS));
  public static final StoneSet SMALL_SEPTITE_BRICKS = new StoneSet(MineCells.createId("small_septite_brick"), "s", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS));
  public static final StoneSet POLISHED_SEPTITE = new StoneSet(MineCells.createId("polished_septite"), "", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));
  public static final StoneSet COBBLED_SEPTITE = new StoneSet(MineCells.createId("cobbled_septite"), "", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));
  public static final StoneSet ANCIENT_SEPTITE = new StoneSet(MineCells.createId("ancient_septite"), "", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));
  public static final StoneSet ANCIENT_SEPTITE_BRICKS = new StoneSet(MineCells.createId("ancient_septite_brick"), "s", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS));
  public static final StoneSet SMALL_ANCIENT_SEPTITE_BRICKS = new StoneSet(MineCells.createId("small_ancient_septite_brick"), "s", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS));
  public static final StoneSet POLISHED_ANCIENT_SEPTITE = new StoneSet(MineCells.createId("polished_ancient_septite"), "", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));
  public static final StoneSet COBBLED_ANCIENT_SEPTITE = new StoneSet(MineCells.createId("cobbled_ancient_septite"), "", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));

  // Putrid boards
  public static final Block PUTRID_BOARDS = registerBlockWithItem(new WoodenBoardBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion()), "putrid_boards");
  public static final SimpleSet PUTRID_BOARD = new SimpleSet(MineCells.createId("putrid_board"), "_block", MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS));
  public static final ArrowSignBlock ARROW_SIGN = registerBlockWithItem(new ArrowSignBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion().noCollission()), "arrow_sign");

  // Leaves
  public static final LeavesSet WILTED_LEAVES = new LeavesSet(
    MineCells.createId("wilted"),
    MineCellsBlocks::defaultItemSettings,
    () -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).sound(SoundType.GRASS).noOcclusion().strength(0.2F)
  );
  public static final LeavesSet ORANGE_WILTED_LEAVES = new LeavesSet(MineCells.createId("orange_wilted"), MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(WILTED_LEAVES.leaves).mapColor(MapColor.COLOR_ORANGE));
  public static final LeavesSet RED_WILTED_LEAVES = new LeavesSet(MineCells.createId("red_wilted"), MineCellsBlocks::defaultItemSettings, () -> BlockBehaviour.Properties.ofFullCopy(WILTED_LEAVES.leaves).mapColor(MapColor.COLOR_RED));

  public static final SaplingBlock PUTRID_SAPLING = registerSapling("putrid_sapling", "promenade_tree_sapling");
  public static final SaplingBlock ORANGE_PUTRID_SAPLING = registerSapling("orange_putrid_sapling", "orange_promenade_tree_sapling");
  public static final SaplingBlock RED_PUTRID_SAPLING = registerSapling("red_putrid_sapling", "red_promenade_tree_sapling");

  // ----------------------------

  public static final Block RUNIC_VINE = registerBlock(new RunicVineBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)), "runic_vine");
  public static final Block RUNIC_VINE_PLANT = registerBlock(new RunicVinePlantBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK).sound(SoundType.WET_GRASS).lightLevel(s -> 8).noOcclusion().randomTicks().forceSolidOn()), "runic_vine_plant");
  public static final Block RUNIC_VINE_STONE = registerBlock(new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK)), "runic_vine_stone");

  // Shockwaves

  public static final Block SHOCKWAVE_FLAME = registerBlock(new ShockwaveBlock.ShockwaveFlame(
    BlockBehaviour.Properties
      .ofFullCopy(Blocks.FIRE)
      .lightLevel(s -> 0)
      .emissiveRendering((state, world, pos) -> true) // = private Blocks::always (opened by Fabric API's AW)
      .noTerrainParticles()
      .sound(SoundType.EMPTY),
    false
  ), "shockwave_flame");

  public static final Block SHOCKWAVE_FLAME_PLAYER = registerBlock(new ShockwaveBlock.ShockwaveFlame(
    BlockBehaviour.Properties.ofFullCopy(SHOCKWAVE_FLAME),
    true
  ), "shockwave_flame_player");

  // Decoration - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -

  public static final Block CRATE = registerBlockWithItem(new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(1.0F)), "crate");
  public static final Block CHAIN_PILE_BLOCK = registerBlockWithItem(new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CHAIN)), "chain_pile_block");
  public static final Block CHAIN_PILE = registerBlockWithItem(new GroundDecorationBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHAIN), GroundDecorationBlock.Shape.PILE), "chain_pile");
  public static final Block SMALL_CRATE = registerBlockWithItem(new SmallCrateBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(1.0F)), "small_crate");
  public static final Block BRITTLE_BARREL = registerBlockWithItem(new GroundDecorationBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(1.0F), GroundDecorationBlock.Shape.BARREL), "brittle_barrel");
  public static final Block CAGE = registerBlockWithItem(new CageBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS), false), "cage");
  public static final Block BROKEN_CAGE = registerBlockWithItem(new CageBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS), true), "broken_cage");
  public static final Block SPIKES = registerBlockWithItem(new SpikesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS).forceSolidOn()), "spikes");
  public static final SkeletonDecorationBlock HANGED_SKELETON = registerBlock(new SkeletonDecorationBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).noCollission().strength(0.5F).sound(SoundType.BONE_BLOCK)), "hanged_skeleton");
  public static final SkeletonDecorationBlock SKELETON = registerBlockWithItem(new SkeletonDecorationBlock(BlockBehaviour.Properties.ofFullCopy(HANGED_SKELETON).dropsLike(HANGED_SKELETON), HANGED_SKELETON), "skeleton");
  public static final SkeletonDecorationBlock HANGED_CORPSE = registerBlock(new SkeletonDecorationBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).noCollission().strength(0.5F).sound(SoundType.MUD).randomTicks()), "hanged_corpse");
  public static final SkeletonDecorationBlock CORPSE = registerBlockWithItem(new SkeletonDecorationBlock(BlockBehaviour.Properties.ofFullCopy(HANGED_CORPSE).dropsLike(HANGED_CORPSE).randomTicks(), HANGED_CORPSE), "corpse");
  public static final SkeletonDecorationBlock HANGED_ROTTING_CORPSE = registerBlock(new SkeletonDecorationBlock(BlockBehaviour.Properties.ofFullCopy(HANGED_CORPSE).randomTicks()), "hanged_rotting_corpse");
  public static final SkeletonDecorationBlock ROTTING_CORPSE = registerBlockWithItem(new SkeletonDecorationBlock(BlockBehaviour.Properties.ofFullCopy(HANGED_CORPSE).dropsLike(HANGED_ROTTING_CORPSE).randomTicks(), HANGED_ROTTING_CORPSE), "rotting_corpse");
  public static final Block KING_STATUE = registerBlockWithItem(new DecorativeStatueBlock(BlockBehaviour.Properties.of().forceSolidOn().noOcclusion().noCollission().destroyTime(5.0F)), "king_statue");
  public static final Block FLAG_POLE = registerBlockWithItem(new FlagPoleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)), "flag_pole");
  public static final Block ALCHEMY_EQUIPMENT_0 = registerBlockWithItem(new AlchemyEquipmentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).offsetType(BlockBehaviour.OffsetType.XZ)), "alchemy_equipment_0");
  public static final Block ALCHEMY_EQUIPMENT_1 = registerBlockWithItem(new AlchemyEquipmentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)), "alchemy_equipment_1");
  public static final Block ALCHEMY_EQUIPMENT_2 = registerBlockWithItem(new AlchemyEquipmentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).offsetType(BlockBehaviour.OffsetType.XZ)), "alchemy_equipment_2");
  public static final ColoredTorchBlock PRISON_TORCH = registerBlockWithItem(new ColoredTorchBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TORCH).instabreak().lightLevel(s -> 15).emissiveRendering((s, w, p) -> true).randomTicks().noCollission()), "prison_torch");
  public static final ColoredTorchBlock PROMENADE_TORCH = registerBlockWithItem(new ColoredTorchBlock(BlockBehaviour.Properties.ofFullCopy(PRISON_TORCH)), "promenade_torch");
  public static final ColoredTorchBlock RAMPARTS_TORCH = registerBlockWithItem(new ColoredTorchBlock(BlockBehaviour.Properties.ofFullCopy(PRISON_TORCH)), "ramparts_torch");
  public static final ColoredTorchBlock SEWERS_TORCH = registerBlockWithItem(new ColoredTorchBlock(BlockBehaviour.Properties.ofFullCopy(PRISON_TORCH)), "sewers_torch");
  public static final ColoredTorchBlock ANCIENT_SEWERS_TORCH = registerBlockWithItem(new ColoredTorchBlock(BlockBehaviour.Properties.ofFullCopy(PRISON_TORCH)), "ancient_sewers_torch");
  public static final ReturnStoneBlock RETURN_STONE = registerBlockWithItem(new ReturnStoneBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK).lightLevel(s -> 7)), "return_stone");
  public static final Block KINGDOM_PORTAL_CORE = registerBlock(new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT)), "kingdom_portal_core");
  public static final Block CONJUNCTIVIUS_BOX = registerBlock(new MonsterBoxBlock(MineCells.createId("boss/conjunctivius")), "conjunctivius_box");
  public static final Block CONCIERGE_BOX = registerBlock(new MonsterBoxBlock(MineCells.createId("boss/concierge")), "concierge_box");
  public static final Block BEAM_PLACER = registerBlock(new BeamPlacerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK)), "beam_placer");
  public static final LiquidBlock SEWAGE = new LiquidBlock(MineCellsFluids.STILL_SEWAGE, BlockBehaviour.Properties.ofFullCopy(Blocks.WATER));
  public static final LiquidBlock ANCIENT_SEWAGE = new LiquidBlock(MineCellsFluids.STILL_ANCIENT_SEWAGE, BlockBehaviour.Properties.ofFullCopy(Blocks.WATER));

  // Flags
  public static final FlagBlock KINGS_CREST_FLAG = registerFlag("kings_crest", false);
  public static final FlagBlock TORN_KINGS_CREST_FLAG = registerFlag("torn_kings_crest", false);
  public static final FlagBlock PROMENADE_OF_THE_CONDEMNED_FLAG = registerFlag("promenade_of_the_condemned", false);
  public static final FlagBlock RAMPARTS_FLAG = registerFlag("ramparts", false);
  public static final FlagBlock INSUFFERABLE_CRYPT_FLAG = registerFlag("insufferable_crypt", false);
  public static final FlagBlock BLACK_BRIDGE_FLAG = registerFlag("black_bridge", false);

  public static final Map<DyeColor, FlagBlock> RIBBON_FLAGS = ORDERED_COLORS.stream()
    .collect(Collectors.toMap(Function.identity(), it -> registerFlag(it.getName() + "_ribbon", false)));

  public static final Map<DyeColor, FlagBlock> LARGE_RIBBON_FLAGS = ORDERED_COLORS.stream()
    .collect(Collectors.toMap(Function.identity(), it -> registerFlag("large_" + it.getName() + "_ribbon", true)));

  public static final SpawnerRuneBlock SPAWNER_RUNE = registerBlock(new SpawnerRuneBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK).noCollission().noOcclusion()), "spawner_rune");

  // Barriers
  public static final Block BARRIER_RUNE = registerBlockWithItem(new BarrierRuneBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK).noCollission(), false), "barrier_rune");
  public static final Block SOLID_BARRIER = registerBlockWithItem(new BarrierRuneBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK), true), "solid_barrier_rune");
  public static final Block CONDITIONAL_BARRIER = registerBlock(new ConditionalBarrierBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK)), "conditional_barrier");
  public static final Block BOSS_BARRIER_CONTROLLER = registerBlock(new BarrierControllerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK).forceSolidOn().noCollission().noOcclusion(), BarrierControllerBlock::bossPredicate), "boss_barrier_controller");
  public static final Block BOSS_ENTRY_BARRIER_CONTROLLER = registerBlock(new BarrierControllerBlock(BlockBehaviour.Properties.ofFullCopy(BOSS_BARRIER_CONTROLLER), BarrierControllerBlock::bossEntryPredicate), "boss_entry_barrier_controller");
  public static final Block PLAYER_BARRIER_CONTROLLER = registerBlock(new BarrierControllerBlock(BlockBehaviour.Properties.ofFullCopy(BOSS_BARRIER_CONTROLLER), BarrierControllerBlock::playerPredicate), "player_barrier_controller");

  // Portals
  public static final TeleporterBlock TELEPORTER_CORE = registerBlock(new TeleporterBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK).noCollission()), "teleporter_core");
  public static final TeleporterBlock.Filler TELEPORTER_FRAME = registerBlock(new TeleporterBlock.Filler(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK)), "teleporter_frame");
  public static final DoorwayPortalBlock.Frame DOORWAY_FRAME = registerBlock(new DoorwayPortalBlock.Frame(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_PORTAL).noOcclusion().strength(10F, 1200F).pushReaction(PushReaction.BLOCK)), "doorway_frame");
  public static final DoorwayPortalBlock.Frame UNBREAKABLE_DOORWAY_FRAME = registerBlock(new DoorwayPortalBlock.Frame(BlockBehaviour.Properties.ofFullCopy(DOORWAY_FRAME).strength(-1.0F, 3600000.0F).forceSolidOn()), "unbreakable_doorway_frame");
  public static final RiftBlock RIFT = registerBlock(new RiftBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK).forceSolidOn()), "rift");

  public static final DoorwayPortalBlock OVERWORLD_DOORWAY = registerDoorway(DoorwayType.OVERWORLD, "overworld_doorway");
  public static final DoorwayPortalBlock PRISON_DOORWAY = registerDoorway(DoorwayType.PRISON, "prison_doorway");
  public static final DoorwayPortalBlock PROMENADE_DOORWAY = registerDoorway(DoorwayType.PROMENADE, "promenade_doorway");
  public static final DoorwayPortalBlock INSUFFERABLE_CRYPT_DOORWAY = registerDoorway(DoorwayType.INSUFFERABLE_CRYPT, "insufferable_crypt_doorway");
  public static final DoorwayPortalBlock RAMPARTS_DOORWAY = registerDoorway(DoorwayType.RAMPARTS, "ramparts_doorway");
  public static final DoorwayPortalBlock BLACK_BRIDGE_DOORWAY = registerDoorway(DoorwayType.BLACK_BRIDGE, "black_bridge_doorway");

  public static void init() {
    Registry.register(BuiltInRegistries.BLOCK, MineCells.createId("sewage"), SEWAGE);
    Registry.register(BuiltInRegistries.BLOCK, MineCells.createId("ancient_sewage"), ANCIENT_SEWAGE);
  }

  public static <T extends Block> T registerBlock(T block, String id) {
    Registry.register(BuiltInRegistries.BLOCK, MineCells.createId(id), block);
    return block;
  }

  public static <T extends Block> T registerBlockWithItem(T block, String id) {
    registerBlock(block, id);
    Registry.register(
      BuiltInRegistries.ITEM,
      MineCells.createId(id),
      new BlockItem(block, new Item.Properties())
    );
    return block;
  }

  private static SaplingBlock registerSapling(String id, String key) {
    var actualKey = "sapling/" + key;
    var registryKey = ResourceKey.create(Registries.CONFIGURED_FEATURE, MineCells.createId(actualKey));
    return registerBlockWithItem(new SaplingBlock(
      new TreeGrower(
        registryKey.location().toString(),
        Optional.empty(),
        Optional.of(registryKey),
        Optional.empty()
      ),
      BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)
    ), id);
  }

  private static FlagBlock registerFlag(String name, boolean large) {
    var flag = registerBlockWithItem(
      new FlagBlock((preventZFighting(BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_BANNER))), name, large),
      name + "_flag"
    );
    FLAG_BLOCKS.add(flag);
    return flag;
  }

  private static DoorwayPortalBlock registerDoorway(DoorwayType type, String name) {
    var doorway = registerBlock(new DoorwayPortalBlock(BlockBehaviour.Properties.ofFullCopy(UNBREAKABLE_DOORWAY_FRAME), type), name);
    DOORWAY_PORTALS.put(type.dimension.key.location(), doorway);
    return doorway;
  }

  @SuppressWarnings("UnstableApiUsage")
  private static BlockBehaviour.Properties preventZFighting(BlockBehaviour.Properties settings) {
    settings.offsetFunction = ((state, world, pos) -> {
      var x = pos.getX() % 3;
      var y = pos.getY() % 3;
      var z = pos.getZ() % 3;
      return (new Vec3(
        (z * 0.001) + (y * 0.0015),
        (x * 0.001) + (z * 0.0015),
        (y * 0.001) + (x * 0.0015)
      ));
    });

    return settings;
  }

  @SuppressWarnings({"UnstableApiUsage", "deprecation"})
  public static BlockBehaviour.Properties wallLeafOffset(BlockBehaviour.Properties settings) {
    settings.offsetFunction = ((state, world, pos) -> {
      long l = Mth.getSeed(pos.getX(), pos.getY(), pos.getZ());
      var offset = 0.3f;
      var localZScale = 0.2f;
      double x = Mth.clamp((((l & 15L) / 15.0F) - 0.5) * 0.5, -offset, offset);
      double y = Mth.clamp((((l >> 8 & 15L) / 15.0F) - 0.5) * 0.5, (-offset), offset);
      double z = Mth.clamp((((l >> 4 & 15L) / 15.0F) - 0.5) * 0.5, (-offset), offset);

      var direction = state.getValue(WallLeavesBlock.DIRECTION);

      if (direction.getStepX() != 0) x = localZScale * Math.abs(x) * -direction.getStepX();
      if (direction.getStepY() != 0) y = localZScale * Math.abs(y) * -direction.getStepY();
      if (direction.getStepZ() != 0) z = localZScale * Math.abs(z) * -direction.getStepZ();

      return new Vec3(x, y, z);
    });

    return settings;
  }

  private static Item.Properties defaultItemSettings() {
    return new Item.Properties();
  }
}

package com.github.mim1q.minecells.registry.featureset;

import com.github.mim1q.minecells.MineCells;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.fabricmc.fabric.api.registry.StrippableBlockRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class WoodSet extends FeatureSet {
  public final BlockSetType blockSetType = new BlockSetType(name);
  public final WoodType woodType = new WoodTypeBuilder().register(MineCells.createId(name), blockSetType);

  public final Block planks = registerBlockWithItem(name + "_planks", new Block(defaultBlockSettings()));
  public final RotatedPillarBlock log = registerBlockWithItem(name + "_log", new RotatedPillarBlock(defaultBlockSettings()));
  public final RotatedPillarBlock strippedLog = registerBlockWithItem("stripped_" + name + "_log", new RotatedPillarBlock(defaultBlockSettings()));
  public final RotatedPillarBlock wood = registerBlockWithItem(name + "_wood", new RotatedPillarBlock(defaultBlockSettings()));
  public final RotatedPillarBlock strippedWood = registerBlockWithItem("stripped_" + name + "_wood", new RotatedPillarBlock(defaultBlockSettings()));
  public final StairBlock stairs = registerBlockWithItem(name + "_stairs", new StairBlock(planks.defaultBlockState(), defaultBlockSettings()));
  public final SlabBlock slab = registerBlockWithItem(name + "_slab", new SlabBlock(defaultBlockSettings()));
  public final DoorBlock door = registerBlockWithItem(name + "_door", new DoorBlock(blockSetType, defaultBlockSettings().noOcclusion()));
  public final TrapDoorBlock trapdoor = registerBlockWithItem(name + "_trapdoor", new TrapDoorBlock(blockSetType, defaultBlockSettings().noOcclusion()));
  public final FenceBlock fence = registerBlockWithItem(name + "_fence", new FenceBlock(defaultBlockSettings()));
  public final FenceGateBlock fenceGate = registerBlockWithItem(name + "_fence_gate", new FenceGateBlock(woodType, defaultBlockSettings()));
  public final ButtonBlock button = registerBlockWithItem(name + "_button", new ButtonBlock(blockSetType, 20, defaultBlockSettings().noCollission()));
  public final PressurePlateBlock pressurePlate = registerBlockWithItem(name + "_pressure_plate", new PressurePlateBlock(blockSetType, defaultBlockSettings().noCollission()));
  public final StandingSignBlock sign = registerBlock(name + "_sign", new StandingSignBlock(woodType, defaultBlockSettings().noOcclusion().noCollission()));
  public final WallSignBlock wallSign = registerBlock(name + "_wall_sign", new WallSignBlock(woodType, defaultBlockSettings().noOcclusion().noCollission()));
  public final SignItem signItem = registerItem(name + "_sign", new SignItem(defaultItemSettings().stacksTo(16), sign, wallSign));

  private final List<ItemStack> stacks = Stream.of(
    planks, log, strippedLog, wood, strippedWood, stairs, slab, door, trapdoor, fence, fenceGate, button, pressurePlate, signItem
  ).map(b -> b.asItem().getDefaultInstance()).toList();

  public WoodSet(
    ResourceLocation identifier,
    Supplier<Item.Properties> defaultItemSettings,
    Supplier<BlockBehaviour.Properties> defaultBlockSettings
  ) {
    super(identifier, defaultItemSettings, defaultBlockSettings);
    StrippableBlockRegistry.register(log, strippedLog);
    StrippableBlockRegistry.register(wood, strippedWood);
  }

  public List<Block> getBlocks() {
    return List.of(planks, log, strippedLog, wood, strippedWood, stairs, slab, door, trapdoor, fence, fenceGate, button, pressurePlate, sign, wallSign);
  }

  @Override
  public List<ItemStack> getStacks() {
    return stacks;
  }
}

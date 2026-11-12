package com.github.mim1q.minecells.registry;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.fluid.AncientSewageFluid;
import com.github.mim1q.minecells.block.fluid.SewageFluid;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class MineCellsFluids {

  // NeoForge requires a FluidType for every modded fluid. Upstream the sewage fluids are tagged #minecraft:water,
  // so on Fabric entities treat them like water; the types below copy the properties of NeoForge's water type
  // (except source conversion, which the sewage fluids disable themselves).
  public static final FluidType SEWAGE_TYPE = Registry.register(
    NeoForgeRegistries.FLUID_TYPES, MineCells.createId("sewage"), new FluidType(waterLikeProperties("block.minecells.sewage"))
  );
  public static final FluidType ANCIENT_SEWAGE_TYPE = Registry.register(
    NeoForgeRegistries.FLUID_TYPES, MineCells.createId("ancient_sewage"), new FluidType(waterLikeProperties("block.minecells.ancient_sewage"))
  );

  public static FlowingFluid STILL_SEWAGE = Registry.register(BuiltInRegistries.FLUID, MineCells.createId("sewage"), new SewageFluid.Still());
  public static FlowingFluid FLOWING_SEWAGE = Registry.register(BuiltInRegistries.FLUID, MineCells.createId("flowing_sewage"), new SewageFluid.Flowing());

  public static FlowingFluid STILL_ANCIENT_SEWAGE = Registry.register(BuiltInRegistries.FLUID, MineCells.createId("ancient_sewage"), new AncientSewageFluid.Still());
  public static FlowingFluid FLOWING_ANCIENT_SEWAGE = Registry.register(BuiltInRegistries.FLUID, MineCells.createId("flowing_ancient_sewage"), new AncientSewageFluid.Flowing());

  private static FluidType.Properties waterLikeProperties(String descriptionId) {
    return FluidType.Properties.create()
      .descriptionId(descriptionId)
      .fallDistanceModifier(0F)
      .canExtinguish(true)
      .canConvertToSource(false)
      .supportsBoating(true)
      .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
      .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
      .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH)
      .canHydrate(true);
  }

  public static void init() { }
}

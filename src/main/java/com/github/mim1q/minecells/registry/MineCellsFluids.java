package com.github.mim1q.minecells.registry;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.fluid.AncientSewageFluid;
import com.github.mim1q.minecells.block.fluid.SewageFluid;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FlowingFluid;

public class MineCellsFluids {

  public static FlowingFluid STILL_SEWAGE = Registry.register(BuiltInRegistries.FLUID, MineCells.createId("sewage"), new SewageFluid.Still());
  public static FlowingFluid FLOWING_SEWAGE = Registry.register(BuiltInRegistries.FLUID, MineCells.createId("flowing_sewage"), new SewageFluid.Flowing());

  public static FlowingFluid STILL_ANCIENT_SEWAGE = Registry.register(BuiltInRegistries.FLUID, MineCells.createId("ancient_sewage"), new AncientSewageFluid.Still());
  public static FlowingFluid FLOWING_ANCIENT_SEWAGE = Registry.register(BuiltInRegistries.FLUID, MineCells.createId("flowing_ancient_sewage"), new AncientSewageFluid.Flowing());

  public static void init() { }
}

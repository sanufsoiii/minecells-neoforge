package com.github.mim1q.minecells.world.feature;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.world.placement.BetterRandomSpreadPlacement;
import com.github.mim1q.minecells.world.placement.InsideGridPlacement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

public class MineCellsStructurePlacementTypes {
  public static final StructurePlacementType<InsideGridPlacement> INSIDE_GRID = register("inside_grid", InsideGridPlacement.CODEC);
  public static final StructurePlacementType<BetterRandomSpreadPlacement> BETTER_RANDOM_SPREAD = register("better_random_spread", BetterRandomSpreadPlacement.CODEC);

  public static void init() { }

  private static <SP extends StructurePlacement> StructurePlacementType<SP> register(String name, MapCodec<SP> codec) {
    return Registry.register(BuiltInRegistries.STRUCTURE_PLACEMENT, MineCells.createId(name), () -> codec);
  }
}

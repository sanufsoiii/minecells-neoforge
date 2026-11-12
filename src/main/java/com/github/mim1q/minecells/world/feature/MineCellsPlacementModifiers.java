package com.github.mim1q.minecells.world.feature;

import com.github.mim1q.minecells.world.feature.placementmodifier.ExcludeChunkMultiplesPlacementModifier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

public class MineCellsPlacementModifiers {
  public static final PlacementModifierType<ExcludeChunkMultiplesPlacementModifier> EXCLUDE_CHUNK_MULTIPLES = register(
    "minecells:exclude_chunk_multiples",
    ExcludeChunkMultiplesPlacementModifier.CODEC
  );

  public static void init() { }

  private static <P extends PlacementModifier> PlacementModifierType<P> register(String id, MapCodec<P> codec) {
    return Registry.register(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, id, () -> codec);
  }
}

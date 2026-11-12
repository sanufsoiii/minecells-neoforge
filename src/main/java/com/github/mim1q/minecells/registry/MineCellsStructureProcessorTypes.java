package com.github.mim1q.minecells.registry;

import com.github.mim1q.minecells.world.processor.RandomizePropertyStructureProcessor;
import com.github.mim1q.minecells.world.processor.SwitchBlockStructureProcessor;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;

public class MineCellsStructureProcessorTypes {
  public static final StructureProcessorType<SwitchBlockStructureProcessor> SWITCH_BLOCK = register(
    "switch_block",
    SwitchBlockStructureProcessor.CODEC
  );

  public static final StructureProcessorType<RandomizePropertyStructureProcessor> RANDOMIZE_PROPERTY = register(
    "randomize_property",
    RandomizePropertyStructureProcessor.CODEC
  );

  public static void init() {
  }

  static <P extends StructureProcessor> StructureProcessorType<P> register(String id, MapCodec<P> codec) {
    return Registry.register(BuiltInRegistries.STRUCTURE_PROCESSOR, "minecells:" + id, () -> codec);
  }
}

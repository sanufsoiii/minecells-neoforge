package com.github.mim1q.minecells.world.processor;

import com.github.mim1q.minecells.registry.MineCellsStructureProcessorTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class RandomizePropertyStructureProcessor extends StructureProcessor {
  private final List<Block> blocks;
  private final String propertyName;

  public static final MapCodec<RandomizePropertyStructureProcessor> CODEC = RecordCodecBuilder.mapCodec(instance ->
    instance.group(
      BuiltInRegistries.BLOCK.byNameCodec().listOf().fieldOf("blocks").forGetter(it -> it.blocks),
      Codec.STRING.fieldOf("property_name").forGetter(it -> it.propertyName)
    ).apply(instance, RandomizePropertyStructureProcessor::new)
  );

  public RandomizePropertyStructureProcessor(List<Block> blocks, String propertyName) {
    this.blocks = blocks;
    this.propertyName = propertyName;
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  @Nullable
  @Override
  public StructureBlockInfo processBlock(LevelReader world, BlockPos pos, BlockPos pivot, StructureBlockInfo originalBlockInfo, StructureBlockInfo currentBlockInfo, StructurePlaceSettings data) {
    if (!blocks.contains(currentBlockInfo.state().getBlock())) {
      return currentBlockInfo;
    }

    var property = (Property) currentBlockInfo.state().getProperties().stream()
      .filter(it -> it.getName().equals(propertyName))
      .findFirst()
      .orElseThrow(() -> new IllegalStateException("Property " + propertyName + " not found in block: " + currentBlockInfo.state().getBlock()));

    var random = data.getRandom(currentBlockInfo.pos());
    var propertyValue = (Comparable) property.getPossibleValues().stream()
      .skip(random.nextInt(property.getPossibleValues().size()))
      .findFirst()
      .orElseThrow();

    var newState = currentBlockInfo.state().setValue(property, propertyValue);
    return new StructureBlockInfo(currentBlockInfo.pos(), newState, currentBlockInfo.nbt());
  }

  @Override protected StructureProcessorType<?> getType() {
    return MineCellsStructureProcessorTypes.RANDOMIZE_PROPERTY;
  }
}

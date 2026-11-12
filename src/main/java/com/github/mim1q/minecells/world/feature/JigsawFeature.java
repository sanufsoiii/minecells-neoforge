package com.github.mim1q.minecells.world.feature;

import com.github.mim1q.minecells.structure.grid.MineCellsStructurePoolBasedGenerator;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public class JigsawFeature extends Feature<JigsawFeature.JigsawFeatureConfig> {
  public JigsawFeature(Codec<JigsawFeatureConfig> codec) {
    super(codec);
  }

  public boolean place(FeaturePlaceContext<JigsawFeatureConfig> context) {
    var world = context.level();
    var registryManager = world.registryAccess();
    var noiseConfig = world.getChunkSource() instanceof ServerChunkCache ? ((ServerChunkCache) world.getChunkSource()).randomState() : null;
    var poolRegistry = registryManager.registryOrThrow(Registries.TEMPLATE_POOL);
    var optPoolEntry = poolRegistry.getHolder(ResourceKey.create(Registries.TEMPLATE_POOL, context.config().templatePool()));
    if (optPoolEntry.isEmpty()) {
      return false;
    }
    var pos = context.origin().offset(this.getOffset(context.origin()));
    var rotation = Rotation.getRandom(context.random());
    MineCellsStructurePoolBasedGenerator.generate(
      world,
      context.chunkGenerator(),
      registryManager,
      world.getLevel().getStructureManager(),
      world.getLevel().structureManager(),
      noiseConfig,
      context.random(),
      (int) world.getSeed(),
      optPoolEntry.get(),
      8,
      pos,
      rotation
    );
    return true;
  }

  public Vec3i getOffset(Vec3i start) {
    return Vec3i.ZERO;
  }

  public record JigsawFeatureConfig(
    ResourceLocation templatePool,
    ResourceLocation start
  ) implements FeatureConfiguration {
    public static final Codec<JigsawFeatureConfig> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
      ResourceLocation.CODEC.fieldOf("template_pool").forGetter((config) -> config.templatePool),
      ResourceLocation.CODEC.fieldOf("start").forGetter((config) -> config.start)
    ).apply(instance, JigsawFeatureConfig::new));
  }
}
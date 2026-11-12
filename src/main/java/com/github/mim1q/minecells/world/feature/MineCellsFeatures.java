package com.github.mim1q.minecells.world.feature;

import com.github.mim1q.minecells.MineCells;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public class MineCellsFeatures {
  public static final JigsawFeature JIGSAW_FEATURE = register(
    "jigsaw",
    new JigsawFeature(JigsawFeature.JigsawFeatureConfig.CODEC)
  );

  private static <C extends FeatureConfiguration, F extends Feature<C>> F register(String name, F feature) {
    return Registry.register(BuiltInRegistries.FEATURE, MineCells.createId(name), feature);
  }

  public static void init() { }
}

package com.github.mim1q.minecells.datagen.util;

import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;

public interface DatagenAdvancementUtils extends DatagenUtils {
  default void addAdvancement(ResourceLocation id, Advancement.Builder advancement) {
    getInitializers().advancements().add(advancement.build(id));
  }
}

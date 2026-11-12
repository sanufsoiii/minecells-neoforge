package com.github.mim1q.minecells.util;

import java.util.function.Function;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

// Utilities for porting to 1.21
// Methods will be deprecated once I'm ready to properly port to new system
public class LegacyUtil {
  public static CompoundTag getOrCreateNbt(ItemStack stack) {
    var nbt = stack.get(DataComponents.CUSTOM_DATA);
    if (nbt == null) return new CompoundTag();

    return nbt.copyTag();
  }

  public static CompoundTag getOrCreateSubNbt(ItemStack stack, String key) {
    var nbt = getOrCreateNbt(stack);
    if (nbt.contains(key)) return nbt.getCompound(key);
    var newNbt = new CompoundTag();
    nbt.put(key, newNbt);
    return newNbt;
  }

  public static void writeNbt(ItemStack stack, CompoundTag nbt) {
    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(nbt));
  }
}

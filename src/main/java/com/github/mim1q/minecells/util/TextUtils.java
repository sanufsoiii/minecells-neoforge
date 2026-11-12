package com.github.mim1q.minecells.util;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class TextUtils {
  public static void addDescription(List<Component> tooltip, String key, Object... params) {
    var parts = Component.translatable(key, params).getString().split("\n");
    for (var part : parts) {
      tooltip.add(Component.literal(part).withStyle(ChatFormatting.GRAY));
    }
  }
}

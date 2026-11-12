package com.github.mim1q.minecells.network.c2s;

import com.github.mim1q.minecells.MineCells;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public record CellCrafterCraftRequestC2SPacket(
  ResourceLocation recipeId,
  BlockPos pos
) {
}

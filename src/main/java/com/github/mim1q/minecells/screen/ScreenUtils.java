package com.github.mim1q.minecells.screen;

import com.github.mim1q.minecells.screen.doorway.DoorwaySelectionScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public class ScreenUtils {
  public static void openDoorwaySelectionScreen(BlockPos pos, BlockPos posOverride) {
    Minecraft.getInstance().setScreen(new DoorwaySelectionScreen(pos, posOverride));
  }
}

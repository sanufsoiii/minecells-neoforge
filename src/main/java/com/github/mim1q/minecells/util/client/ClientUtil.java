package com.github.mim1q.minecells.util.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class ClientUtil {
  public static Vec3 getClientCameraPos() {
    var camera = Minecraft.getInstance().getCameraEntity();
    if (camera == null) {
      return Vec3.ZERO;
    }
    return camera.position();
  }

  // Cheaty way to access the client player after ensuring clientside,
  // but without directly loading client classes
  public static LocalPlayer getClientPlayer() {
    return Minecraft.getInstance().player;
  }
}

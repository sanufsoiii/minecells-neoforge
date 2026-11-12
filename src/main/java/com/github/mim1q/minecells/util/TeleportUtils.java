package com.github.mim1q.minecells.util;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.config.CommonConfigModel.ForceServerThreadMode;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

import static com.github.mim1q.minecells.config.CommonConfigModel.ForceServerThreadMode;

public class TeleportUtils {
  private static boolean shouldRunOnMainThread() {
    var config = MineCells.COMMON_CONFIG.teleportForceMainThread();
    if (config == ForceServerThreadMode.DEFAULT) {
      return FabricLoader.getInstance().isModLoaded("c2me");
    }

    return config == ForceServerThreadMode.ALWAYS;
  }

  public static void teleportToDimension(Entity entity, ServerLevel targetWorld, Vec3 position, float yaw) {
    var target = new DimensionTransition(
      targetWorld,
      position,
      entity.getDeltaMovement(),
      yaw,
      0f,
      DimensionTransition.PLAY_PORTAL_SOUND
    );

    if (shouldRunOnMainThread()) {
      targetWorld.getServer().execute(() -> {
        entity.changeDimension(target);
        entity.setPos(position);
      });
      return;
    }

    entity.changeDimension(target);
    entity.setPos(position);
  }
}

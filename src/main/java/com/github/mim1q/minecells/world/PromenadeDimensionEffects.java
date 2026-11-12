package com.github.mim1q.minecells.world;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

public class PromenadeDimensionEffects extends DimensionSpecialEffects {
  public PromenadeDimensionEffects() {
    super(110.0F, true, SkyType.NORMAL, false, false);
  }

  @Override
  public Vec3 getBrightnessDependentFogColor(Vec3 color, float sunHeight) {
    return color;
  }

  @Override
  public float[] getSunriseColor(float skyAngle, float tickDelta) {
    return null;
  }

  @Override
  public boolean isFoggyAt(int camX, int camY) {
    return true;
  }
}

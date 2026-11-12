package com.github.mim1q.minecells.mixin.client;

import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class BackgroundRendererMixin {
  @Inject(
    method = "setupFog",
    at = @At("TAIL")
  )
  private static void minecells$applyFog(
    Camera camera,
    FogRenderer.FogMode fogType,
    float viewDistance,
    boolean thickFog,
    float tickDelta,
    CallbackInfo ci
  ) {
    var world = Minecraft.getInstance().level;
    if (world != null && MineCellsDimension.of(world) == MineCellsDimension.PROMENADE_OF_THE_CONDEMNED) {
      RenderSystem.setShaderFogStart(24F);
    }
  }
}

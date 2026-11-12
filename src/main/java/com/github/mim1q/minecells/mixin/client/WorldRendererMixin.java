package com.github.mim1q.minecells.mixin.client;

import com.github.mim1q.minecells.accessor.LivingEntityAccessor;
import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.effect.MineCellsEffectFlags;
import com.github.mim1q.minecells.util.MathUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.Vec3i;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.border.WorldBorder;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class WorldRendererMixin implements ResourceManagerReloadListener, AutoCloseable {
  @Shadow private @Nullable ClientLevel world;

  @Unique
  private final static WorldBorder renderedBorder = new WorldBorder();
  static {
    renderedBorder.setSize(1023);
    renderedBorder.setCenter(0, 0);
  }

  @ModifyVariable(method = "renderLevel", at = @At("HEAD"), ordinal = 0, argsOnly = true)
  private boolean modifyRenderBlockOutline(boolean original) {
    Player player = Minecraft.getInstance().player;
    if (player == null) {
      return true;
    }
    return original && !((LivingEntityAccessor) player).getMineCellsFlag(MineCellsEffectFlags.DISARMED);
  }

  @ModifyVariable(method = "renderWorldBorder", at = @At("STORE"))
  private WorldBorder minecells$modifyRenderWorldBorder(WorldBorder original) {
    if (MineCellsDimension.isMineCellsDimension(world)) {
      var player = Minecraft.getInstance().player;
      if (player == null) return original;
      var pos = MathUtils.getClosestMultiplePosition(player.blockPosition(), 1024);
      renderedBorder.setCenter(pos.getX() + 0.5D, pos.getZ() + 0.5D);
      return renderedBorder;
    }
    return original;
  }

  @SuppressWarnings({"UnresolvedMixinReference", "RedundantSuppression"}) // injects correctly but the compiler thinks otherwise
  @Inject(
    method = "renderWorldBorder",
    at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;disableCull()V")
  )
  private void minecells$changeWorldBorderAlpha(Camera camera, CallbackInfo ci) {
    if (MineCellsDimension.isMineCellsDimension(world)) {
      var player = Minecraft.getInstance().player;
      if (player == null) return;
      float alpha = Math.max(0.0F, (float)(8.0F - renderedBorder.getDistanceToBorder(player)) / 8.0F);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
    }
  }
}
package com.github.mim1q.minecells.mixin.client.hud;

import com.github.mim1q.minecells.MineCellsClient;
import com.github.mim1q.minecells.client.gui.CustomBossBarRenderer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Priority is 1001 to be applied before any boss bar changing mods
@Mixin(value = BossHealthOverlay.class, priority = 1001)
public class BossBarHudMixin {
  @Inject(
    method = "drawBar(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/world/BossEvent;)V",
    at = @At("HEAD"),
    cancellable = true
  )
  private void minecells$renderCustomBossBar(GuiGraphics context, int x, int y, BossEvent bossBar, CallbackInfo ci) {
    if (!MineCellsClient.CLIENT_CONFIG.customBossBars()) return;
    if (CustomBossBarRenderer.renderCustomBossBar(context, x - 12, y - 8, bossBar)) ci.cancel();
  }

  @ModifyExpressionValue(
    method = "render",
    at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/client/gui/components/LerpingBossEvent;getName()Lnet/minecraft/network/chat/Component;"
    )
  )
  private Component minecells$modifyGetBossBarName(Component original) {
    if (!MineCellsClient.CLIENT_CONFIG.customBossBars()) return original;
    return CustomBossBarRenderer.getCustomBossBarName(original);
  }
}

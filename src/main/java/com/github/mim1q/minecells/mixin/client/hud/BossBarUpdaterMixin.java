package com.github.mim1q.minecells.mixin.client.hud;

import com.github.mim1q.minecells.MineCellsClient;
import com.github.mim1q.minecells.client.gui.ConjunctiviusClientBossBar;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.BossEvent;

@Mixin(targets = "net.minecraft.client.gui.components.BossHealthOverlay$1")
public class BossBarUpdaterMixin {
  @WrapOperation(
    method = "add",
    at = @At(
      value = "NEW",
      target = "Lnet/minecraft/client/gui/components/LerpingBossEvent;"
    )
  )
  private LerpingBossEvent minecells$onAddBossBar(
    UUID uuid,
    Component name,
    float percent,
    BossEvent.BossBarColor color,
    BossEvent.BossBarOverlay style,
    boolean darkenSky,
    boolean dragonMusic,
    boolean thickenFog,
    Operation<LerpingBossEvent> original
  ) {
    if (MineCellsClient.CLIENT_CONFIG.customBossBars()
      && name.getContents() instanceof TranslatableContents content
      && content.getKey().equals("entity.minecells.conjunctivius")
    ) {
      return new ConjunctiviusClientBossBar(
        uuid,
        name,
        percent,
        color,
        style,
        darkenSky,
        dragonMusic,
        thickenFog
      );
    }

    return original.call(
      uuid,
      name,
      percent,
      color,
      style,
      darkenSky,
      dragonMusic,
      thickenFog
    );
  }
}

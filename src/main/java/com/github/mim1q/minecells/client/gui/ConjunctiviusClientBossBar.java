package com.github.mim1q.minecells.client.gui;

import java.util.UUID;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;

public class ConjunctiviusClientBossBar extends LerpingBossEvent {
  private int tentacleCount = 0;
  private int maxTentacleCount = 0;

  public ConjunctiviusClientBossBar(UUID uuid, Component name, float percent, BossBarColor color, BossBarOverlay style, boolean darkenSky, boolean dragonMusic, boolean thickenFog) {
    super(uuid, name, percent, color, style, darkenSky, dragonMusic, thickenFog);
  }

  public int getTentacleCount() {
    return tentacleCount;
  }

  public void setTentacleCount(int tentacleCount, int maxTentacleCount) {
    this.tentacleCount = tentacleCount;
    this.maxTentacleCount = maxTentacleCount;
  }

  public int getMaxTentacleCount() {
    return maxTentacleCount;
  }
}

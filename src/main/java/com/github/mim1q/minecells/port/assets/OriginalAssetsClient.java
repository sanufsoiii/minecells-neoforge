package com.github.mim1q.minecells.port.assets;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/** Client wiring for the original assets pack. */
public final class OriginalAssetsClient {
  private OriginalAssetsClient() {
  }

  public static void init(IEventBus modBus) {
    modBus.addListener(AddPackFindersEvent.class, OriginalAssetsPack::onAddPackFinders);
  }
}

package com.github.mim1q.minecells.registry;

import com.github.mim1q.minecells.command.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class MineCellsCommands {
  public static void init() {
    NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, event -> {
      var dispatcher = event.getDispatcher();
      var registryAccess = event.getBuildContext();
      var environment = event.getCommandSelection();
      CellsCommand.register(dispatcher, registryAccess, environment);
      SpawnerRuneCommand.register(dispatcher, registryAccess, environment);
      MineCellsDumpCommand.register(dispatcher, registryAccess, environment);
      MineCellsTeleportCommand.register(dispatcher, registryAccess, environment);
      SpecialPointCommand.register(dispatcher, registryAccess, environment);
    });
  }
}

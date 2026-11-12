package com.github.mim1q.minecells.command;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.cc.MineCellsLevelCC;
import com.github.mim1q.minecells.cc.MineCellsLevelCC.PortalsCC;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.serialization.JsonOps;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import java.nio.file.Files;
import java.nio.file.Path;

import static net.minecraft.commands.Commands.literal;

public class MineCellsDumpCommand {
  public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, Commands.CommandSelection environment) {
    dispatcher.register(literal("minecells:dump").requires(it -> it.hasPermission(2))
      .then(literal("portals").executes(MineCellsDumpCommand::dumpPortals))
    );
  }

  private static int dumpPortals(CommandContext<CommandSourceStack> context) {
    var world = context.getSource().getLevel();
    var component = MineCellsLevelCC.PORTALS.get(world.getScoreboard());
    var nbt = new CompoundTag();
    component.writeToNbt(nbt, world.registryAccess());

    var path = FabricLoader.getInstance().getGameDir().resolve("minecells_dumps/portals.json");
    try {
      var json = NbtOps.INSTANCE.convertTo(JsonOps.INSTANCE, nbt);
      if (!Files.exists(path.getParent())) {
        Files.createDirectories(path.getParent());
      }
      Files.write(path, new GsonBuilder().setPrettyPrinting().create().toJson(json).getBytes());
    } catch (Exception e) {
      MineCells.LOGGER.error("Failed to dump portals data", e);
    }

    return 0;
  }
}
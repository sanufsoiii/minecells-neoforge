package com.github.mim1q.minecells.command;

import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.structure.grid.SpecialPointIds;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Optional;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands.CommandSelection;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;


public class MineCellsTeleportCommand {
  public static void register(
    CommandDispatcher<CommandSourceStack> dispatcher,
    CommandBuildContext registryAccess,
    CommandSelection environment
  ) {
    dispatcher.register(
      literal("minecells:tp").requires(source -> source.hasPermission(2))
        .then(argument("dimension", StringArgumentType.string())
          .suggests(suggestDimension())
          .executes(teleport(false, false, false))
          .then(argument("to_exit", BoolArgumentType.bool())
            .executes(teleport(false, false, true))
            .then(argument("player", EntityArgument.player())
              .executes(teleport(true, false, true))
              .then(argument("position", BlockPosArgument.blockPos())
                .executes(teleport(true, true, true))
              )
            )
          )
        )
    );
  }

  private static Command<CommandSourceStack> teleport(boolean specifiedPlayer, boolean specifiedPosition, boolean specifiedToExit) {
    return (ctx) -> {
      var dimensionType = getDimensionFromString(ctx, "dimension");
      var player = specifiedPlayer ? EntityArgument.getPlayer(ctx, "player") : ctx.getSource().getPlayerOrException();
      var position = specifiedPosition ? BlockPosArgument.getBlockPos(ctx, "position") : null;
      var toExit = specifiedToExit && BoolArgumentType.getBool(ctx, "to_exit");

      if (dimensionType.isEmpty()) {
        ctx.getSource().sendFailure(Component.nullToEmpty("Invalid dimension"));
        return 0;
      }

      dimensionType.get().teleportPlayer(
        player,
        ctx.getSource().getLevel(),
        position,
        toExit ? SpecialPointIds.EXIT : SpecialPointIds.ENTRANCE
      );

      return 0;
    };
  }

  public static Optional<MineCellsDimension> getDimensionFromString(CommandContext<CommandSourceStack> ctx, String key) {
    var dimension = StringArgumentType.getString(ctx, key);
    MineCellsDimension dimensionType = null;
    for (var type : MineCellsDimension.values()) {
      if (type.key.location().getPath().equals(dimension)) {
        dimensionType = type;
        break;
      }
    }
    if (dimensionType == null) {
      return Optional.empty();
    }
    return Optional.of(dimensionType);
  }

  public static SuggestionProvider<CommandSourceStack> suggestDimension() {
    return (ctx, builder) -> {
      for (var type : MineCellsDimension.values()) {
        builder.suggest(type.key.location().getPath());
      }
      return builder.buildFuture();
    };
  }
}

package com.github.mim1q.minecells.command;

import com.github.mim1q.minecells.accessor.PlayerEntityAccessor;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands.CommandSelection;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class CellsCommand {
  @SuppressWarnings("unused")
  public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, CommandSelection environment) {
    dispatcher.register(literal("cells").requires(source -> source.hasPermission(2))
      .then(literal("set")
        .then(argument("player", EntityArgument.player())
          .then(argument("amount", IntegerArgumentType.integer(0))
            .executes(CellsCommand::setCells)
          )
        )
      )
      .then(literal("give")
        .then(argument("player", EntityArgument.player())
          .then(argument("amount", IntegerArgumentType.integer(0))
            .executes(CellsCommand::giveCells)
          )
        )
      )
      .then(literal("take")
        .then(argument("player", EntityArgument.player())
          .then(argument("amount", IntegerArgumentType.integer(0))
            .executes(CellsCommand::takeCells)
          )
        )
      )
      .then(literal("get")
        .then(argument("player", EntityArgument.player())
          .executes(CellsCommand::getCells)
        )
      )
    );
  }

  public static int setCells(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
    int cells = IntegerArgumentType.getInteger(ctx, "amount");
    ((PlayerEntityAccessor) player).setCells(cells);
    ctx.getSource().sendSuccess(() -> Component.nullToEmpty("Set " + player.getName().getString() + "'s cells to " + cells), false);
    return 1;
  }

  public static int giveCells(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
    PlayerEntityAccessor accessor = (PlayerEntityAccessor) player;
    int cells = IntegerArgumentType.getInteger(ctx, "amount");
    accessor.setCells(accessor.getCells() + cells);
    ctx.getSource().sendSuccess(() -> Component.nullToEmpty("Gave " + cells + " cells to " + player.getName().getString()), false);
    return 1;
  }

  public static int takeCells(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
    PlayerEntityAccessor accessor = (PlayerEntityAccessor) player;
    int cells = IntegerArgumentType.getInteger(ctx, "amount");
    int currentCells = accessor.getCells();
    if (currentCells < cells) {
      ctx.getSource().sendFailure(Component.nullToEmpty(player.getName().getString() + " doesn't have enough cells"));
      return 0;
    }
    accessor.setCells(currentCells - cells);
    ctx.getSource().sendSuccess(() -> Component.nullToEmpty("Took " + cells + " cells from " + player.getName().getString()), false);
    return 1;
  }

  public static int getCells(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
    int cells = ((PlayerEntityAccessor) player).getCells();
    ctx.getSource().sendSuccess(() -> Component.nullToEmpty(player.getName().getString() + " has " + cells + " cells"), false);
    return 1;
  }
}

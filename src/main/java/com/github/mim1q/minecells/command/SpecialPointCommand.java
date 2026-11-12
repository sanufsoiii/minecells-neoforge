package com.github.mim1q.minecells.command;


import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.structure.grid.GridBasedStructureUtils;
import com.github.mim1q.minecells.util.MathUtils;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.util.Optional;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import static com.github.mim1q.minecells.command.MineCellsTeleportCommand.getDimensionFromString;
import static com.github.mim1q.minecells.command.MineCellsTeleportCommand.suggestDimension;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class SpecialPointCommand {
  public static void register(
    CommandDispatcher<CommandSourceStack> dispatcher,
    CommandBuildContext registryAccess,
    Commands.CommandSelection environment
  ) {
    dispatcher.register(literal("minecells:special_point")
      .requires(source -> source.hasPermission(2))
      .then(
        argument("id", ResourceLocationArgument.id())
          .executes(specialPointAllArgs(false, false, false)).then(
            argument("dimension", StringArgumentType.string()).suggests(suggestDimension())
              .executes(specialPointAllArgs(true, false, false)).then(
                argument("pos", BlockPosArgument.blockPos())
                  .executes(specialPointAllArgs(true, true, false)).then(
                    argument("clear", BoolArgumentType.bool())
                      .executes(specialPointAllArgs(true, true, true))
                  )
              )
          )
      ));

    dispatcher.register(literal("minecells:clear_special_point_cache")
      .requires(source -> source.hasPermission(2))
      .executes(ctx -> {
        GridBasedStructureUtils.clearSpecialPointsCache();
        ctx.getSource().sendSuccess(() -> Component.literal("Cleared special point cache"), true);
        return 0;
      }));
  }

  private static Command<CommandSourceStack> specialPointAllArgs(boolean hasDimension, boolean hasPos, boolean hasClear) {
    return (ctx) -> {
      var id = ResourceLocationArgument.getId(ctx, "id");

      var dimension = hasDimension
        ? getDimensionFromString(ctx, "dimension")
        : Optional.ofNullable(MineCellsDimension.of(ctx.getSource().getLevel()));

      if (dimension.isEmpty()) {
        ctx.getSource().sendFailure(Component.literal("Invalid dimension"));
        return 1;
      }

      var searchPos = hasPos
        ? BlockPosArgument.getBlockPos(ctx, "pos")
        : BlockPos.containing(ctx.getSource().getPosition());

      if (!hasClear || BoolArgumentType.getBool(ctx, "clear")) {
        GridBasedStructureUtils.clearSpecialPointsCache();
        ctx.getSource().sendSuccess(() -> Component.literal("Cleared special point cache"), true);
      }

      return findSpecialPoint(ctx, dimension.get(), id, searchPos);
    };
  }

  private static int findSpecialPoint(
    CommandContext<CommandSourceStack> ctx,
    MineCellsDimension dimension,
    ResourceLocation id,
    Vec3i searchPos
  ) {
    var posOpt = GridBasedStructureUtils.getSpecialPoint(ctx.getSource().getLevel(), searchPos, id);
    if (posOpt.isEmpty()) {
      ctx.getSource().sendFailure(Component.literal("Not found"));
      return 1;
    }
    var pos = posOpt.get().offset().offset(MathUtils.getClosestMultiplePosition(searchPos, 1024));
    var dimensionKey = dimension.key.location().toString();
    var command = "/execute in " + dimensionKey + " run tp @s " + pos.getX() + " " + pos.getY() + " " + pos.getZ();
    ctx.getSource().sendSystemMessage(
      Component.literal("Found " + id + " at " + pos + ", rotation: " + posOpt.get().facing() + " in " + dimensionKey)
        .withStyle(it -> it.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command)))
    );
    return 0;
  }
}

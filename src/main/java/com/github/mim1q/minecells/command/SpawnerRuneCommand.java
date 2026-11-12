package com.github.mim1q.minecells.command;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.entity.nonliving.SpawnerRuneEntity;
import com.github.mim1q.minecells.registry.MineCellsEntities;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import java.util.List;
import java.util.Objects;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands.CommandSelection;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.arguments.coordinates.WorldCoordinates;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class SpawnerRuneCommand {
  public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, CommandSelection environment) {
    dispatcher.register(literal("minecells:spawnerrune").requires(source -> source.hasPermission(2))
      .then(literal("spawn")
        .then(argument("id", ResourceLocationArgument.id())
          .suggests((ctx, builder) -> {
            MineCells.SPAWNER_RUNE_DATA.getIds().forEach(it -> builder.suggest(it.toString()));
            return builder.buildFuture();
          })
          .executes(SpawnerRuneCommand::spawn)
          .then(argument("pos", Vec3Argument.vec3())
            .executes(SpawnerRuneCommand::spawnAtPos)
          )
        )
      )
      .then(literal("remove")
        .executes(SpawnerRuneCommand::remove)
      )
    );
  }

  private static int spawn(ServerLevel world, Vec3 pos, ResourceLocation id) {
    if (world == null || pos == null || id == null) return 1;
    SpawnerRuneEntity spawnerRune = null;
    try {
      spawnerRune = MineCellsEntities.SPAWNER_RUNE.create(world);
    } catch (Exception e) {
      MineCells.LOGGER.error(e);
    }
    if (spawnerRune == null) return 1;
    spawnerRune.setPos(pos);
    spawnerRune.controller.setDataId(world, BlockPos.containing(pos), id);
    world.addFreshEntity(spawnerRune);
    return 0;
  }

  private static int spawn(CommandContext<CommandSourceStack> ctx) {
    var world = ctx.getSource().getLevel();
    var pos = ctx.getSource().getPosition();
    var id = ResourceLocationArgument.getId(ctx, "id");
    return spawn(world, pos, id);
  }

  private static int spawnAtPos(CommandContext<CommandSourceStack> ctx) {
    var world = ctx.getSource().getLevel();
    var pos = ctx.getArgument("pos", WorldCoordinates.class).getPosition(ctx.getSource());
    var id = ResourceLocationArgument.getId(ctx, "id");
    return spawn(world, pos, id);
  }

  private static int remove(CommandContext<CommandSourceStack> ctx) {
    var world = ctx.getSource().getLevel();
    var pos = ctx.getSource().getPosition();
    if (world == null || pos == null) return 1;
    var entities = world.getEntitiesOfClass(
      SpawnerRuneEntity.class,
      AABB.ofSize(pos, 3.0D, 3.0D, 3.0D),
      Objects::nonNull
    );
    for (var entity : entities) {
      entity.kill();
    }
    return 0;
  }
}

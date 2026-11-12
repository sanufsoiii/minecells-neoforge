package com.github.mim1q.minecells.network;

import com.github.mim1q.minecells.block.ShockwaveBlock;
import com.github.mim1q.minecells.block.blockentity.SpawnerRuneBlockEntity;
import com.github.mim1q.minecells.client.gui.ConjunctiviusClientBossBar;
import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.entity.nonliving.SpawnerRuneEntity;
import com.github.mim1q.minecells.entity.nonliving.obelisk.ObeliskEntity;
import com.github.mim1q.minecells.network.s2c.*;
import com.github.mim1q.minecells.recipe.CellForgeRecipe;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.screen.ScreenUtils;
import com.github.mim1q.minecells.screen.cellcrafter.CellCrafterRecipeList;
import com.github.mim1q.minecells.screen.cellcrafter.CellCrafterScreen;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.ParticleUtils;
import io.wispforest.owo.network.ClientAccess;
import io.wispforest.owo.network.OwoNetChannel;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ClientPacketHandler {
  public static final OwoNetChannel CHANNEL = ServerPacketHandler.CHANNEL;

  public static void init() {
    CHANNEL.registerClientbound(
      SpawnerRuneUpdateS2CPacket.class,
      ClientPacketHandler::handleSpawnerRuneUpdate
    );

    CHANNEL.registerClientbound(
      OpenDoorwayScreenS2CPacket.class,
      (msg, handler) -> {
        ScreenUtils.openDoorwaySelectionScreen(msg.pos(), msg.posOverride());
      }
    );

    CHANNEL.registerClientbound(
      SpawnRuneParticlesS2CPacket.class,
      ClientPacketHandler::applySpawnRuneParticles
    );

    CHANNEL.registerClientbound(
      ObeliskActivationS2CPacket.class,
      ClientPacketHandler::applyObeliskActivation
    );

    CHANNEL.registerClientbound(
      ShockwaveClientEventS2CPacket.class,
      ClientPacketHandler::applyShockwaveClientEvent
    );

    CHANNEL.registerClientbound(
      SendUnlockedCellCrafterRecipesS2CPacket.class,
      ClientPacketHandler::applySendUnlockedCellCrafterRecipes
    );

    CHANNEL.registerClientbound(
      UpdateConjunctiviusBossBarS2CPacket.class,
      ClientPacketHandler::handleUpdateConjunctiviusBossBar
    );

    CHANNEL.registerClientbound(
      CritS2CPacket.class,
      ClientPacketHandler::handleCrit
    );

    CHANNEL.registerClientbound(
      ExplosionS2CPacket.class,
      ClientPacketHandler::handleExplosion
    );
  }

  private static void handleCrit(CritS2CPacket msg, ClientAccess handler) {
    Vec3 pos = msg.pos();
    handler.runtime().execute(() -> {
      if (handler.runtime().player != null) {
        ParticleUtils.addAura(handler.runtime().level, pos, ParticleTypes.CRIT, 8, 0.0D, 1.0D);
      }
    });
  }

  private static void handleExplosion(ExplosionS2CPacket msg, ClientAccess handler) {
    Vec3 pos = msg.pos();
    double radius = msg.radius();
    var client = handler.runtime();
    client.execute(() -> {
      if (client.player != null && client.level != null) {
        client.level.addParticle(MineCellsParticles.EXPLOSION, true, pos.x, pos.y, pos.z, 0, 0, 0);
        client.level.addParticle(ParticleTypes.EXPLOSION, true, pos.x + 0.01, pos.y + 0.01, pos.z + 0.01, 0, 0, 0);
        var random = client.level.random;
        for (int i = 0; i < 20; ++i) {
          double vx = (random.nextDouble() - 0.5) * radius;
          double vy = (random.nextDouble() - 0.5) * radius;
          double vz = (random.nextDouble() - 0.5) * radius;
          client.level.addParticle(ParticleTypes.CRIT, true, pos.x, pos.y, pos.z, vx, vy, vz);
        }
      }
    });
  }

  private static void handleConnect(ConnectS2CPacket msg, ClientAccess handler) {
    Vec3 pos0 = msg.pos0();
    Vec3 pos1 = msg.pos1();
    var client = handler.runtime();
    client.execute(() -> {
      if (client.player != null && client.level != null) {
        double amount = pos0.distanceTo(pos1);
        Vec3 vel = pos1.subtract(pos0).normalize();
        for (int i = 0; i < amount; i++) {
          Vec3 pos = MathUtils.lerp(pos0, pos1, i / (float) amount);
          ParticleUtils.addParticle(client.level, ParticleTypes.ENCHANTED_HIT, pos, vel);
        }
      }
    });
  }

  private static void handleElevatorDestroyed(ElevatorDestroyedS2CPacket msg, ClientAccess handler) {
    Vec3 pos = msg.pos();
    var client = handler.runtime();
    client.execute(() -> {
      if (client.level != null) {
        ParticleOptions particle = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_PLANKS.defaultBlockState());
        AABB box = new AABB(pos.add(-1.0D, 0.0D, -1.0D), pos.add(1.0D, 0.5D, 1.0D));
        ParticleUtils.addInBox(client.level, particle, box, 25, new Vec3(0.1D, 0.1D, 0.1D));
      }
    });
  }

  private static void handleUpdateConjunctiviusBossBar(UpdateConjunctiviusBossBarS2CPacket msg, ClientAccess handler) {
    var barUuid = msg.uuid();
    var tentacleCount = msg.tentacleCount();
    var maxTentacleCount = msg.maxTentacleCount();

    handler.runtime().execute(() -> {
      var bar = handler.runtime().gui.getBossOverlay().events.get(barUuid);
      if (bar instanceof ConjunctiviusClientBossBar conjunctiviusBar) {
        conjunctiviusBar.setTentacleCount(tentacleCount, maxTentacleCount);
      }
    });
  }

  public static void applySpawnRuneParticles(SpawnRuneParticlesS2CPacket msg, ClientAccess handler) {
    double minX = msg.minX();
    double minY = msg.minY();
    double minZ = msg.minZ();
    double maxX = msg.maxX();
    double maxY = msg.maxY();
    double maxZ = msg.maxZ();

    AABB box = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    handler.runtime().execute(() -> {
      ClientLevel world = handler.player().clientLevel;
      var color = 0xFF6A00;
      var dimension = MineCellsDimension.of(world);
      if (dimension != null) {
        color = dimension.getColor();
      }
      ParticleUtils.addInBox(
        world,
        MineCellsParticles.SPECKLE.get(color),
        box,
        10,
        new Vec3(-0.1D, -0.1D, -0.1D).scale(world.random.nextDouble() * 0.5D + 0.5D)
      );
      ParticleUtils.addInBox(
        world,
        ParticleTypes.CLOUD,
        box.contract(0.1D, 0.1D, 0.1D),
        10,
        new Vec3(-0.02D, -0.02D, -0.02D).scale(world.random.nextDouble() * 0.5D + 0.5D)
      );
    });
  }

  public static void applyObeliskActivation(ObeliskActivationS2CPacket msg, ClientAccess handler) {
    int entityId = msg.entityId();
    handler.runtime().execute(() -> {
      Entity entity = handler.player().clientLevel.getEntity(entityId);
      if (entity instanceof ObeliskEntity obelisk) {
        obelisk.resetActivatedTicks();
      }
    });
  }

  public static void applyShockwaveClientEvent(ShockwaveClientEventS2CPacket msg, ClientAccess handler) {
    var blockId = msg.blockId();
    var blockPos = msg.pos();
    var end = msg.end();
    handler.runtime().execute(() -> {
      var world = handler.runtime().level;
      if (world == null) {
        return;
      }
      var block = BuiltInRegistries.BLOCK.getHolder(blockId);
      if (
        block.isPresent() &&
          block.get().value() instanceof ShockwaveBlock shockwaveBlock
      ) {
        if (end) {
          shockwaveBlock.onClientEndShockwave(world, blockPos);
        } else {
          shockwaveBlock.onClientStartShockwave(world, blockPos);
        }
      }
    });
  }

  public static void applySendUnlockedCellCrafterRecipes(SendUnlockedCellCrafterRecipesS2CPacket msg, ClientAccess handler) {
    var recipes = msg.requiredAdvancements();
    var recipeManager = handler.netHandler().getRecipeManager();

    handler.runtime().execute(() -> {
      var screen = handler.runtime().screen;
      if (screen instanceof CellCrafterScreen cellCrafterScreen) {
        cellCrafterScreen.updateRecipes(recipes.entrySet().stream().map(entry -> {
            var recipe = (CellForgeRecipe) recipeManager.byKey(entry.getKey()).get().value();
            recipe = recipe.withId(entry.getKey());
            return new CellCrafterRecipeList.DisplayedRecipe(recipe, entry.getValue());
          }
        ).toList());
      }
    });
  }

  private static void handleSpawnerRuneUpdate(SpawnerRuneUpdateS2CPacket msg, ClientAccess handler) {
    var world = handler.netHandler().getLevel();
    var blockEntity = world.getBlockEntity(msg.pos());
    if (blockEntity instanceof SpawnerRuneBlockEntity spawner) {
      spawner.controller.setLastActivationTime(msg.lastActivationTime());
      spawner.controller.setDummyData(msg.cooldown());
      return;
    }
    var box = AABB.ofSize(Vec3.atCenterOf(msg.pos()), 1.5, 1.5, 1.5);
    var entity = world.getEntitiesOfClass(
      SpawnerRuneEntity.class,
      box,
      it -> it.blockPosition().equals(msg.pos())
    ).stream().findFirst();

    entity.ifPresent(it -> {
      it.controller.setLastActivationTime(msg.lastActivationTime());
      it.controller.setDummyData(msg.cooldown());
    });
  }
}

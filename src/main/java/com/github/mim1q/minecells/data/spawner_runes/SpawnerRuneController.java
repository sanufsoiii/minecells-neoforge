package com.github.mim1q.minecells.data.spawner_runes;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.data.spawner_runes.SpawnerRuneData.EntitySpawnData;
import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.entity.MineCellsEntity;
import com.github.mim1q.minecells.entity.boss.MineCellsBossEntity;
import com.github.mim1q.minecells.network.ServerPacketHandler;
import com.github.mim1q.minecells.network.s2c.SpawnRuneParticlesS2CPacket;
import com.github.mim1q.minecells.network.s2c.SpawnerRuneUpdateS2CPacket;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.util.ParticleUtils;
import com.github.mim1q.minecells.util.PlayerLookupUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class SpawnerRuneController {

  private ResourceLocation dataId = null;
  private SpawnerRuneData data = null;
  private boolean isVisible = false;
  private long lastActivationTime = -100000000L;

  public void tick(BlockPos pos, Level world) {
    if (!world.isClientSide && data != null) {
      var d = data.playerDistance();
      for (var player : world.getEntitiesOfClass(ServerPlayer.class, AABB.ofSize(Vec3.atCenterOf(pos), d, d, d), EntitySelector.NO_CREATIVE_OR_SPECTATOR)) {
        if (canPlayerActivate(player, world, pos)) {
          spawnEntities(data, pos, player);
          break;
        }
      }
      sendUpdatePacket(world, pos);
    }
    if (world.isClientSide) {
      // The client only has a dummy copy of the data (cooldown + player distance); the rune must not
      // glow in every loaded chunk, only when the local player is actually within its activation range.
      var activationDistance = data == null || data.playerDistance() <= 0 ? 24.0 : data.playerDistance();
      var nearestPlayer = world.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, activationDistance, false);
      if (nearestPlayer == null) {
        isVisible = false;
        return;
      }
      var visible = canClientPlayerActivate(world, pos);
      var particleAmount = 2;
      var particleSpeed = 0.1f;
      if (isVisible != visible) {
        particleAmount = 15;
        isVisible = visible;
      } else if (!isVisible) {
        particleAmount = 1;
      }
      var color = MineCellsDimension.getColor(world, 0xFF6A00);
      ParticleUtils.addInBox(
        world,
        MineCellsParticles.SPECKLE.get(color),
        AABB.ofSize(Vec3.atCenterOf(pos), 0.5, 0.5, 0.5),
        particleAmount,
        Vec3.ZERO.offsetRandom(world.random, particleSpeed)
      );
    }
  }

  public boolean isVisible() {
    return isVisible;
  }

  public void setVisible(boolean visible) {
    isVisible = visible;
  }

  public long getLastActivationTime() {
    return lastActivationTime;
  }

  public void setLastActivationTime(long lastActivationTime) {
    this.lastActivationTime = lastActivationTime;
  }

  private void spawnEntities(SpawnerRuneData data, BlockPos pos, Player spawningPlayer) {
    var world = spawningPlayer.level();
    var entities = data.getSelectedEntities(world.getRandom());
    for (var entityData : entities) {
      var entity = spawnEntity(
        (ServerLevel) world,
        entityData,
        findPos(world, pos, data.spawnDistance()),
        pos,
        e -> {
          if (
            e instanceof MineCellsEntity mineCellsEntity
              && !(e instanceof MineCellsBossEntity)
              && !mineCellsEntity.isElite()
          ) {
            mineCellsEntity.setDisappearTime(world.getGameTime() + (long) (data.cooldown() * 20));
          }
        }
      );
      if (entity instanceof Monster hostile && hostile.hasLineOfSight(spawningPlayer)) {
        hostile.setTarget(spawningPlayer);
      }
    }
    lastActivationTime = world.getGameTime();
    sendUpdatePacket(world, pos);
  }

  public static List<Entity> spawnEntities(ServerLevel world, ResourceLocation dataId, BlockPos pos, Consumer<Entity> entityConsumer) {
    var data = MineCells.SPAWNER_RUNE_DATA.get(dataId);
    if (data == null) return List.of();
    var entities = data.getSelectedEntities(world.random);
    var result = new ArrayList<Entity>();
    for (var entityData : entities) {
      var entity = spawnEntity(world, entityData, findPos(world, pos, data.spawnDistance()), pos, entityConsumer);
      result.add(entity);
    }
    return result;
  }

  private boolean canPlayerActivate(Player player, Level world, BlockPos pos) {
    if (data == null) return false;
    return world.getGameTime() - lastActivationTime > data.cooldown() * 20;
  }

  private boolean canClientPlayerActivate(Level world, BlockPos pos) {
    return canPlayerActivate(null, world, pos);
  }

  private static Entity spawnEntity(ServerLevel world, EntitySpawnData entityData, BlockPos pos, BlockPos runePos, Consumer<Entity> entityConsumer) {
    Entity spawnedEntity = entityData.entityType().create(world);
    if (spawnedEntity == null) return null;
    // setPos (not setPosRaw) also updates the bounding box, which is sent in SpawnRuneParticlesS2CPacket.
    spawnedEntity.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    if (spawnedEntity instanceof LivingEntity livingEntity) {
      for (ServerPlayer player : PlayerLookupUtil.tracking(world, runePos)) {
        ServerPacketHandler.CHANNEL.serverHandle(player).send(new SpawnRuneParticlesS2CPacket(livingEntity.getBoundingBox().inflate(0.5D)));
      }
      entityData.attributeOverrides().forEach((attribute, value) -> {
        var entry = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute);
        var instance = livingEntity.getAttribute(entry);
        if (instance != null) {
          instance.setBaseValue(value);
        }
      });
      final var currentEntityNbt = new CompoundTag();
      livingEntity.addAdditionalSaveData(currentEntityNbt);
      for (var entry : entityData.nbt().getAllKeys()) {
        currentEntityNbt.put(entry, entityData.nbt().get(entry));
      }
      livingEntity.readAdditionalSaveData(currentEntityNbt);
      entityConsumer.accept(livingEntity);
      livingEntity.heal(livingEntity.getMaxHealth());
      var random = world.getRandom();
      livingEntity.push(
        (random.nextDouble() - 0.5) * 0.1,
        0.05 + random.nextDouble() * 0.05,
        (random.nextDouble() - 0.5) * 0.1
      );
      if (livingEntity instanceof Mob mob) {
        mob.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), MobSpawnType.SPAWNER, null);
      }
    }
    world.addFreshEntity(spawnedEntity);
    return spawnedEntity;
  }

  private static BlockPos findPos(Level world, BlockPos pos, float radius) {
    int x = pos.getX() + (int) (radius * (world.random.nextFloat() - 0.5));
    int z = pos.getZ() + (int) (radius * (world.random.nextFloat() - 0.5));
    int y = pos.getY();
    for (int i = 0; i < 4; i++) {
      BlockState state = world.getBlockState(new BlockPos(x, y, z));
      BlockState stateBelow = world.getBlockState(new BlockPos(x, y - 1, z));
      BlockState stateAbove = world.getBlockState(new BlockPos(x, y + 1, z));
      boolean solidBelow = stateBelow.isFaceSturdy(world, new BlockPos(x, y - 1, z), Direction.UP);
      boolean empty = state.getCollisionShape(world, new BlockPos(x, y, z)).isEmpty();
      boolean emptyAbove = stateAbove.getCollisionShape(world, new BlockPos(x, y + 1, z)).isEmpty();

      if (solidBelow && empty && emptyAbove) {
        return new BlockPos(x, y, z);
      }
      y++;
    }
    return pos;
  }

  public void setDummyData(float cooldown) {
    // Keep the ranges loaded from the block entity NBT: the client uses playerDistance to decide
    // whether this rune should glow and emit particles at all.
    var spawnDistance = this.data == null ? 0 : this.data.spawnDistance();
    var playerDistance = this.data == null ? 24.0F : this.data.playerDistance();
    this.data = new SpawnerRuneData(
      cooldown,
      spawnDistance,
      playerDistance,
      List.of()
    );
  }

  public void setDataId(Level world, BlockPos pos, ResourceLocation id) {
    var newData = MineCells.SPAWNER_RUNE_DATA.get(id);
    this.dataId = id;

    if (newData == null) {
      MineCells.LOGGER.warn(
        "Tried to load unknown spawner rune data with id: {} at pos {} in dimension {}",
        id,
        pos.toShortString(),
        world.dimension().location().toString()
      );
    }
    this.data = newData;
    if (world == null || world.isClientSide) return;

    sendUpdatePacket(world, pos);
  }

  private void sendUpdatePacket(Level world, BlockPos pos) {
    if (world instanceof ServerLevel serverWorld) {
      var packet = new SpawnerRuneUpdateS2CPacket(
        pos,
        lastActivationTime,
        data.cooldown()
      );
      ServerPacketHandler.CHANNEL.serverHandle(serverWorld.players())
        .send(packet);
    }
  }

  public ResourceLocation getDataId() {
    return dataId;
  }
}

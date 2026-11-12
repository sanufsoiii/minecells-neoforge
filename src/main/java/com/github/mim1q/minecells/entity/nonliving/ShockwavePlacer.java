package com.github.mim1q.minecells.entity.nonliving;

import com.github.mim1q.minecells.network.ServerPacketHandler;
import com.github.mim1q.minecells.network.s2c.ShockwaveClientEventS2CPacket;
import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.registry.MineCellsEntities;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class ShockwavePlacer extends Entity {
  private static final double STEPS_PER_POS = 2;

  private final Map<Integer, Set<BlockPos>> positions; // age mapped to positions
  private int maxAge;
  private BlockState block;
  @Nullable
  private UUID ownerUuid;
  private float damage;
  private int blockAge;

  private ShockwavePlacer(
    EntityType<?> type,
    Level world,
    Map<Integer, Set<BlockPos>> positions,
    BlockState block,
    @Nullable UUID ownerUuid,
    float damage,
    int blockAge
  ) {
    super(type, world);
    this.positions = positions;
    this.maxAge = positions.keySet().stream().max(Integer::compareTo).orElse(5);
    this.block = block;
    this.ownerUuid = ownerUuid;
    this.damage = damage;
    this.blockAge = blockAge;
  }

  public ShockwavePlacer(EntityType<?> type, Level world) {
    this(type, world, new HashMap<>(), Blocks.FIRE.defaultBlockState(), null, 0, 20);
  }

  @Override
  public void tick() {
    super.tick();
    if (level().isClientSide()) return;

    var posList = positions.get(tickCount);
    if (posList != null) {
      for (var pos : posList) {
        var placedPos = tryPlace(pos);
        if (placedPos != null) {
          level().scheduleTick(placedPos, block.getBlock(), blockAge);
          ServerPacketHandler.CHANNEL.serverHandle((ServerLevel) level(), placedPos)
            .send(new ShockwaveClientEventS2CPacket(block.getBlock(), placedPos, true));
          damageEntities(placedPos);
        }
      }
    }

    if (tickCount > maxAge) {
      this.remove(RemovalReason.DISCARDED);
    }
  }

  private BlockPos tryPlace(BlockPos position) {
    var positions = new BlockPos[]{position, position.above(), position.below()};
    for (var pos : positions) {
      if (block.canSurvive(level(), pos)) {
        level().setBlockAndUpdate(pos, block);
        return pos;
      }
    }
    return null;
  }

  private AABB getDamageBox(BlockPos position) {
    return new AABB(position)
      .inflate(0.1, 0.0, 0.1)
      .move(0, -0.25, 0);
  }

  private void damageEntities(BlockPos position) {
    var isPlayer = level().getPlayerByUUID(ownerUuid) != null;
    Predicate<LivingEntity> predicate = isPlayer ? e -> e.getUUID() != ownerUuid : e -> !(e instanceof Monster);
    var entities = level().getEntitiesOfClass(LivingEntity.class, getDamageBox(position), predicate);
    for (var entity : entities) {
      entity.hurt(level().damageSources().onFire(), damage);
    }
  }

  @Override
  public boolean shouldRenderAtSqrDistance(double distance) {
    return false;
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {

  }

  @Override
  protected void readAdditionalSaveData(CompoundTag nbt) {
    var nbtPositions = nbt.getCompound("positions");
    positions.clear();
    for (var k : nbtPositions.getAllKeys()) {
      var v = nbtPositions.getLongArray(k);
      positions.put(Integer.parseInt(k), Arrays.stream(v).mapToObj(BlockPos::of).collect(Collectors.toSet()));
    }
    maxAge = nbt.getInt("maxAge");
    if (nbt.contains("block")) {
      var blockNbt = nbt.getCompound("block");
      block = BlockState.CODEC
        .decode(NbtOps.INSTANCE, blockNbt)
        .result()
        .orElse(new Pair<>(MineCellsBlocks.SHOCKWAVE_FLAME.defaultBlockState(), null))
        .getFirst();
    }
    if (nbt.hasUUID("ownerUuid")) {
      ownerUuid = nbt.getUUID("ownerUuid");
    }
    damage = nbt.getFloat("damage");
    blockAge = nbt.getInt("blockAge");
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag nbt) {
    var nbtPositions = new CompoundTag();
    positions.forEach((k, v) -> {
      nbtPositions.putLongArray(k.toString(), v.stream().map(BlockPos::asLong).toList());
    });
    nbt.put("positions", nbtPositions);
    nbt.putInt("maxAge", maxAge);
    BlockState.CODEC
      .encodeStart(NbtOps.INSTANCE, block)
      .result()
      .ifPresent(blockNbt -> nbt.put("block", blockNbt));
    if (ownerUuid != null) {
      nbt.putUUID("ownerUuid", ownerUuid);
    }
    nbt.putFloat("damage", damage);
    nbt.putFloat("blockAge", blockAge);
  }

  public static ShockwavePlacer createLine(
    Level world,
    Vec3 startPos,
    Vec3 endPos,
    float interval,
    BlockState block,
    @Nullable UUID ownerUuid,
    float damage
  ) {
    var map = new HashMap<Integer, Set<BlockPos>>();
    var diff = endPos.subtract(startPos);
    var stepLength = 1 / STEPS_PER_POS;
    var step = diff.normalize().scale(stepLength);
    var pos = startPos;

    var accumulatedLength = 0;
    for (var i = 1; accumulatedLength <= diff.length() + 2; i++) {
      var set = new HashSet<BlockPos>();
      for (var j = 0; j < STEPS_PER_POS; j++) {
        set.add(BlockPos.containing(pos));
        pos = pos.add(step);
      }
      var index = (int) (i * interval);
      if (map.containsKey(index)) {
        map.get(index).addAll(set);
      } else {
        map.put((int) (i * interval), set);
      }
      accumulatedLength += 1;
    }

    var placer = new ShockwavePlacer(MineCellsEntities.SHOCKWAVE_PLACER, world, map, block, ownerUuid, damage, (int) interval + 10);
    placer.setPos(startPos);
    return placer;
  }

  public static ShockwavePlacer createCircle(
    Level world,
    Vec3 origin,
    int radius,
    float interval,
    BlockState block,
    @Nullable UUID ownerUuid,
    float damage
  ) {
    var map = new HashMap<Integer, Set<BlockPos>>();
    for (var i = 1; i < radius; i++) {
      var set = new HashSet<BlockPos>();
      for (var angle = 0; angle < i * 8; angle++) {
        var x = (float) Math.cos(angle * Math.PI / (i * 4)) * i;
        var z = (float) Math.sin(angle * Math.PI / (i * 4)) * i;
        set.add(BlockPos.containing(origin).offset(new BlockPos(Math.round(x), 0, Math.round(z))));
      }
      var index = (int) (i * interval);
      if (map.containsKey(index)) {
        map.get(index).addAll(set);
      } else {
        map.put((int) (i * interval), set);
      }
    }
    var placer = new ShockwavePlacer(MineCellsEntities.SHOCKWAVE_PLACER, world, map, block, ownerUuid, damage, (int) interval + 2);
    placer.setPos(origin);
    return placer;
  }
}

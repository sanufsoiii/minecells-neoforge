package com.github.mim1q.minecells.block.blockentity;

import com.github.mim1q.minecells.block.MineCellsBlockTags;
import com.github.mim1q.minecells.block.ReturnStoneBlock;
import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ReturnStoneBlockEntity extends MineCellsBlockEntity {
  private ResourceLocation structure = null;
  private int windup = 0;
  private ServerPlayer player = null;

  public ReturnStoneBlockEntity(BlockPos pos, BlockState state) {
    super(MineCellsBlockEntities.RETURN_STONE, pos, state);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
    return saveWithoutMetadata(lookup);
  }

  @Nullable
  @Override
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  @Override
  public void loadAdditional(CompoundTag nbt, HolderLookup.Provider lookup) {
    super.loadAdditional(nbt, lookup);
    var structureKey = nbt.getString("structure");
    if (!structureKey.isBlank()) {
      structure = ResourceLocation.parse(structureKey);
    }
  }

  @Override
  protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider lookup) {
    super.saveAdditional(nbt, lookup);
    if (structure != null) {
      nbt.putString("structure", structure.toString());
    }
  }

  public void teleportPlayer(ServerLevel world, BlockPos pos, Player player) {
    if (structure != null && !structure.getPath().isBlank()) {
      var key = ResourceKey.create(Registries.STRUCTURE, structure);
      var structureRegistry = world.registryAccess().registryOrThrow(Registries.STRUCTURE);
      var found = world.getChunkSource().getGenerator().findNearestMapStructure(
        world,
        HolderSet.direct(structureRegistry.getHolderOrThrow(key)),
        pos,
        128,
        false
      );
      if (found != null) {
        var structurePos = found.getFirst();
        world.getChunk(structurePos);
        var y = world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, structurePos.getX(), structurePos.getZ());
        player.randomTeleport(structurePos.getX() + 0.5, y, structurePos.getZ() + 0.5, true);
        world.playSound(null, player.blockPosition(), MineCellsSounds.TELEPORT_RELEASE, SoundSource.BLOCKS, 1F, 1F);
        world.sendParticles(ReturnStoneBlock.PARTICLE, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.5, 1.0, 0.5, 0.025);
      }
      return;
    }

    BlockPos targetPos = world.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, pos);
    for (var offset : BlockPos.withinManhattan(pos, 30, 0, 30)) {
      var topPos = world.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, offset);
      if (world.getBlockState(topPos.below()).is(MineCellsBlockTags.RETURN_STONE_TARGETS)) {
        targetPos = topPos;
        break;
      }
    }
    if (targetPos == null) {
      return;
    }
    Vec3 tpPos = Vec3.atBottomCenterOf(targetPos);
    player.randomTeleport(tpPos.x, tpPos.y, tpPos.z, true);
    world.playSound(null, player.blockPosition(), MineCellsSounds.TELEPORT_RELEASE, SoundSource.BLOCKS, 1F, 1F);
    world.sendParticles(ReturnStoneBlock.PARTICLE, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.5, 1.0, 0.5, 0.025);
  }

  public InteractionResult setPlayer(ServerPlayer player) {
    if (this.player != null || this.windup > 0 || level == null) {
      return InteractionResult.FAIL;
    }
    this.player = player;
    this.windup = 25;
    level.playSound(null, worldPosition, MineCellsSounds.TELEPORT_CHARGE, SoundSource.BLOCKS, 1F, 1F);
    return InteractionResult.SUCCESS;
  }

  public void tick(Level world, BlockPos pos, BlockState state) {
    if (world.isClientSide) {
      return;
    }
    if (windup > 0) {
      windup--;
      ((ServerLevel) world).sendParticles(
        ReturnStoneBlock.PARTICLE,
        pos.getX() + 0.5, pos.getY() + 1.25, pos.getZ() + 0.5,
        5,
        0.25, 0.25, 0.25,
        0.01
      );
      ((ServerLevel) world).sendParticles(
        ReturnStoneBlock.PARTICLE,
        player.getX(),
        player.getY() + 1.0,
        player.getZ(), 5,
        0.5, 1.0, 0.5,
        0.01
      );
    }
    if (windup == 0 && player != null) {
      teleportPlayer((ServerLevel) world, pos, player);
      player = null;
    }
  }
}

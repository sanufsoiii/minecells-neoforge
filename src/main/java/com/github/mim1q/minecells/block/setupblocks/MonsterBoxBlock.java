package com.github.mim1q.minecells.block.setupblocks;

import com.github.mim1q.minecells.data.spawner_runes.SpawnerRuneController;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class MonsterBoxBlock extends SetupBlock {
  private final ResourceLocation spawnerRuneDataId;

  public static final MapCodec<MonsterBoxBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
    ResourceLocation.CODEC.fieldOf("spawner_rune_data").forGetter(it -> it.spawnerRuneDataId)
  ).apply(instance, MonsterBoxBlock::new));

  public MonsterBoxBlock(ResourceLocation spawnerRuneDataId) {
    super(Properties.ofFullCopy(Blocks.BEDROCK));
    this.spawnerRuneDataId = spawnerRuneDataId;

  }

  @Override
  public boolean setup(Level world, BlockPos pos, BlockState state) {
    world.removeBlock(pos, false);
    if (world.isClientSide) return false;
    SpawnerRuneController.spawnEntities((ServerLevel) world, spawnerRuneDataId, pos, e -> {
      if (e instanceof Mob entity) {
        entity.setPersistenceRequired();
        entity.setPosRaw(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        entity.finalizeSpawn((ServerLevelAccessor) world, world.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        entity.setOldPosAndRot();
      }
    });
    return false;
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }
}

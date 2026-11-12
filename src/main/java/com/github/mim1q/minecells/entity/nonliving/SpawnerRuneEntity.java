package com.github.mim1q.minecells.entity.nonliving;

import com.github.mim1q.minecells.data.spawner_runes.SpawnerRuneController;
import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import com.github.mim1q.minecells.registry.MineCellsBlocks;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class SpawnerRuneEntity extends Entity {
  public final SpawnerRuneController controller = new SpawnerRuneController();

  public SpawnerRuneEntity(EntityType<?> type, Level world) {
    super(type, world);
  }

  @Override
  public void tick() {
    if (tickCount % 10 == 0) {
      controller.tick(blockPosition(), level());
      if (level().isClientSide()) return;

      if (level().getBlockState(blockPosition()).isAir()) {
        level().setBlockAndUpdate(blockPosition(), MineCellsBlocks.SPAWNER_RUNE.defaultBlockState());
        this.discard();
        var blockEntity = level().getBlockEntity(blockPosition(), MineCellsBlockEntities.SPAWNER_RUNE);
        blockEntity.ifPresent(
          it -> {
            it.controller.setDataId(level(), blockPosition(), controller.getDataId());
            it.controller.setVisible(this.controller.isVisible());
            it.controller.setLastActivationTime(this.controller.getLastActivationTime());
            it.setChanged();
          }
        );
      } else if (level().getBlockState(blockPosition()).is(MineCellsBlocks.SPAWNER_RUNE)) {
        discard();
      }
    }
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
  }

  @Override
  protected void readAdditionalSaveData(CompoundTag nbt) {
    controller.setDataId(level(), blockPosition(), ResourceLocation.tryParse(nbt.getString("dataId")));
    controller.setLastActivationTime(nbt.getLong("last_activation_time"));
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag nbt) {
    if (controller.getDataId() != null) {
      nbt.putString("dataId", controller.getDataId().toString());
    }
    nbt.putLong("last_activation_time", controller.getLastActivationTime());
  }
}

package com.github.mim1q.minecells.block.blockentity;

import com.github.mim1q.minecells.data.spawner_runes.SpawnerRuneController;
import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class SpawnerRuneBlockEntity extends MineCellsBlockEntity {
  public final SpawnerRuneController controller = new SpawnerRuneController();

  public SpawnerRuneBlockEntity(BlockPos pos, BlockState state) {
    super(MineCellsBlockEntities.SPAWNER_RUNE, pos, state);
  }

  public void tick(Level world, BlockPos pos, BlockState state) {
    if (world.getGameTime() % 10 == 0) {
      controller.tick(pos, world);
      setChanged();
    }
  }

  @Override
  public void loadAdditional(CompoundTag nbt, HolderLookup.Provider lookup) {
    super.loadAdditional(nbt, lookup);
    controller.setDataId(getLevel(), getBlockPos(), ResourceLocation.tryParse(nbt.getString("dataId")));
    if (nbt.contains("last_activation_time"))
      controller.setLastActivationTime(nbt.getLong("last_activation_time"));
  }



  @Override
  protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider lookup) {
    super.saveAdditional(nbt, lookup);
    if (controller.getDataId() != null) {
      nbt.putString("dataId", controller.getDataId().toString());
    }
    nbt.putLong("last_activation_time", controller.getLastActivationTime());
  }
}

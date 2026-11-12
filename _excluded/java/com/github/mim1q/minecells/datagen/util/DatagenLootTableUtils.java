package com.github.mim1q.minecells.datagen.util;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;

public interface DatagenLootTableUtils extends DatagenUtils {
  default void addSimpleDrop(Block block) {
    getInitializers().blockLootTable().add(it -> it.dropSelf(block));
  }

  default void addSimpleDrop(Block... blocks) {
    getInitializers().blockLootTable().add(it -> {
      for (var block : blocks) it.dropSelf(block);
    });
  }

  default void addSilkTouchDrop(Block drop, Block dropWithoutSilkTouch) {
    getInitializers().blockLootTable().add(it -> it.add(drop, LootTable.lootTable()
      .pool(LootPool.lootPool().add(
          LootItem.lootTableItem(drop).when(it.hasSilkTouch())
            .otherwise(LootItem.lootTableItem(dropWithoutSilkTouch))
        ).build()
      )
    ));
  }
}

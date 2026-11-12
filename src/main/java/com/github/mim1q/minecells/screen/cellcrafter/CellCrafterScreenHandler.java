package com.github.mim1q.minecells.screen.cellcrafter;

import com.github.mim1q.minecells.block.blockentity.CellCrafterBlockEntity;
import com.github.mim1q.minecells.registry.MineCellsScreenHandlerTypes;
import io.wispforest.owo.client.screens.SyncedProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CellCrafterScreenHandler extends AbstractContainerMenu {
  public final CellCrafterBlockEntity entity;
  public final SyncedProperty<BlockPos> blockPos = createProperty(BlockPos.class, null);

  public CellCrafterScreenHandler(int syncId, Inventory playerInventory) {
    this(syncId, playerInventory, null);
  }

  public CellCrafterScreenHandler(int syncId, Inventory playerInventory, CellCrafterBlockEntity entity) {
    super(MineCellsScreenHandlerTypes.CELL_FORGE_SCREEN_HANDLER, syncId);
    this.entity = entity;

    var xOffset = 8;
    var yOffset = 81;

    for (var i = 0; i < 27; ++i) {
      this.addSlot(new Slot(playerInventory, 9 + i, (i % 9) * 18 + xOffset, (i / 9) * 18 + yOffset));
    }

    for (var i = 0; i < 9; ++i) {
      this.addSlot(new Slot(playerInventory, i, i * 18 + xOffset, yOffset + 58));
    }

    if (entity != null) {
      this.blockPos.set(entity.getBlockPos());
    }
  }

  @Override
  public ItemStack quickMoveStack(Player player, int slot) {
    return ItemStack.EMPTY;
  }

  @Override
  public boolean stillValid(Player player) {
    return true;
  }
}

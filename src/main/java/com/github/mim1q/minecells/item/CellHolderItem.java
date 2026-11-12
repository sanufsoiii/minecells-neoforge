package com.github.mim1q.minecells.item;

import com.github.mim1q.minecells.registry.MineCellsItems;
import com.github.mim1q.minecells.util.LegacyUtil;
import com.github.mim1q.minecells.util.TextUtils;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import static java.lang.Math.min;


public class CellHolderItem extends Item {
  private static final String EMPTY_KEY = "item.minecells.cell_holder.empty";
  private static final String CELL_COUNT_KEY = "item.minecells.cell_holder.cell_count";
  private static final String FULL_KEY = "item.minecells.cell_holder.full";

  public CellHolderItem(Properties settings) {
    super(settings);

  }

  @Override
  public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack otherStack, Slot slot, ClickAction clickType, Player player, SlotAccess cursorStackReference) {
    var maxToDeposit = clickType == ClickAction.PRIMARY ? 64 : 1;

    if (otherStack.is(MineCellsItems.MONSTER_CELL)) {
      var count = min(maxToDeposit, otherStack.getCount());
      otherStack.shrink(count);
      setCellCount(stack, getCellCount(stack) + count);
      return true;
    } else if (otherStack.isEmpty() && clickType == ClickAction.SECONDARY) {
      var maxToWithdraw = min(64, getCellCount(stack));
      if (maxToWithdraw == 0) return false;

      var newStack = new ItemStack(MineCellsItems.MONSTER_CELL, maxToWithdraw);
      setCellCount(stack, getCellCount(stack) - maxToWithdraw);
      cursorStackReference.set(newStack);

      return true;
    }

    return super.overrideOtherStackedOnMe(stack, otherStack, slot, clickType, player, cursorStackReference);
  }

  @Override
  public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction clickType, Player player) {
    return super.overrideStackedOnOther(stack, slot, clickType, player);
  }

  @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
    super.appendHoverText(stack, context, tooltip, type);

    var count = getCellCount(stack);
    if (count == 0) {
      TextUtils.addDescription(tooltip, EMPTY_KEY);
    } else {
      tooltip.add(Component.translatable(CELL_COUNT_KEY, count));
      tooltip.add(Component.translatable(FULL_KEY));
    }
  }

  public static int getCellCount(ItemStack stack) {
    var nbt = LegacyUtil.getOrCreateNbt(stack);
    if (nbt == null) return 0;
    return nbt.getInt("Cells");
  }

  public static void setCellCount(ItemStack stack, int count) {
    var nbt = LegacyUtil.getOrCreateNbt(stack);
    nbt.putInt("Cells", count);
    LegacyUtil.writeNbt(stack, nbt);
  }
}

package com.github.mim1q.minecells.mixin.inventory;

import com.github.mim1q.minecells.item.CellHolderItem;
import com.github.mim1q.minecells.registry.MineCellsItems;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
public abstract class PlayerInventoryMixin implements Container, Nameable {
  @Shadow @Final public NonNullList<ItemStack> items;

  @Inject(
    method = "add(Lnet/minecraft/world/item/ItemStack;)Z",
    at = @At("HEAD"),
    cancellable = true
  )
  private void minecells$onInsertStack(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
    if (stack.is(MineCellsItems.MONSTER_CELL)) {
      for (ItemStack slotStack : items) {
        if (slotStack.is(MineCellsItems.CELL_HOLDER)) {
          CellHolderItem.setCellCount(slotStack, CellHolderItem.getCellCount(slotStack) + stack.getCount());
          slotStack.setPopTime(5);
          stack.setCount(0);
          cir.setReturnValue(false);
          return;
        }
      }
    }
  }
}

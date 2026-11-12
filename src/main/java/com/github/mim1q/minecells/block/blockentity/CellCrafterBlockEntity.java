package com.github.mim1q.minecells.block.blockentity;

import com.github.mim1q.minecells.block.CellCrafterBlock;
import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.screen.cellcrafter.CellCrafterScreenHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedList;
import java.util.Queue;

import static net.minecraft.world.level.block.Block.popResourceFromFace;

public class CellCrafterBlockEntity extends MineCellsBlockEntity implements MenuProvider {
  private final Queue<ItemStack> craftedItems = new LinkedList<>();
  private int cooldown = 0;

  public CellCrafterBlockEntity(BlockPos pos, BlockState state) {
    super(MineCellsBlockEntities.CELL_CRAFTER, pos, state);
  }

  @Override
  public Component getDisplayName() {
    return Component.translatable(CellCrafterBlock.CELL_FORGE_TITLE_KEY);
  }

  @Nullable
  @Override
  public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
    return new CellCrafterScreenHandler(syncId, playerInventory, this);
  }

  public void setCooldown(int cooldown) {
    this.cooldown = cooldown;
    setChanged();
  }

  public void addStack(ItemStack itemStack) {
    craftedItems.add(itemStack.copy());
    setChanged();
  }

  public void tick(Level world, BlockPos pos, BlockState state) {
    if (world.isClientSide()) return;
    if (cooldown > 0) {
      if (cooldown % 10 == 0) {
        world.playSound(null, pos, MineCellsSounds.BUZZ, SoundSource.BLOCKS, 0.2f, 0.8f + world.random.nextFloat() * 0.4f);
      }
      ((ServerLevel) world).sendParticles(
        MineCellsParticles.ELECTRICITY.get(Vec3.ZERO.offsetRandom(world.getRandom(), 1f), 1, 0xFFFFFF, 0.5f),
        pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 1,
        0, 0, 0, 0
      );
      ((ServerLevel) world).sendParticles(
        MineCellsParticles.SPECKLE.get(0x00FFFF),
        pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 1,
        0.5, 0, 0.5, 0.01
      );
      setCooldown(cooldown - 1);
    } else if (!craftedItems.isEmpty()) {
      var itemStack = craftedItems.poll();
      net.minecraft.world.level.block.Block.popResource(world, pos.above(), itemStack);
      setCooldown(10);
      world.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5f, 0.8f + world.random.nextFloat() * 0.4f);

      ((ServerLevel) world).sendParticles(
        MineCellsParticles.SPECKLE.get(0xEE4460),
        pos.getX() + 0.5, pos.getY() + 1.75, pos.getZ() + 0.5, 15,
        0.2, 0.2, 0.2, 0.02
      );

    } else if (state.getValue(CellCrafterBlock.STATUS) == CellCrafterBlock.Status.CRAFTING) {
      world.setBlockAndUpdate(pos, state.setValue(CellCrafterBlock.STATUS, CellCrafterBlock.Status.IDLE));
    }
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registryLookup) {
    return saveWithoutMetadata(registryLookup);
  }
  @Override
  public void loadAdditional(CompoundTag nbt, HolderLookup.Provider lookup) {
    super.loadAdditional(nbt, lookup);
    for (var itemStackNbt : nbt.getList("CraftedItems", Tag.TAG_COMPOUND)) {
      craftedItems.add(ItemStack.parse(lookup, itemStackNbt).orElse(ItemStack.EMPTY));
    }
    cooldown = nbt.getInt("Cooldown");
  }

  @Override
  protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider lookup) {
    super.saveAdditional(nbt, lookup);
    var craftedItems = new ListTag();
    for (var itemStack : this.craftedItems) {
      if (itemStack.isEmpty()) continue;

      var itemStackNbt = ItemStack.OPTIONAL_CODEC.encode(itemStack, NbtOps.INSTANCE, new CompoundTag())
        .result().orElse(new CompoundTag());

      craftedItems.add(itemStackNbt);
    }
    nbt.put("CraftedItems", craftedItems);
    nbt.putInt("Cooldown", cooldown);
  }
}

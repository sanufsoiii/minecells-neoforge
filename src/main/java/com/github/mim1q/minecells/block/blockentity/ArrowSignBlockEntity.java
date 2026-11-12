package com.github.mim1q.minecells.block.blockentity;

import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class ArrowSignBlockEntity extends MineCellsBlockEntity {
  private ItemStack itemStack = ItemStack.EMPTY;
  private int verticalRotation = 8;
  private BlockState chainState = Blocks.AIR.defaultBlockState();

  public ArrowSignBlockEntity(BlockPos pos, BlockState state) {
    super(MineCellsBlockEntities.ARROW_SIGN, pos, state);
  }

  public ItemStack getItemStack() {
    return itemStack;
  }

  public void setItemStack(ItemStack itemStack) {
    this.itemStack = itemStack;
    setChanged();
    sync();
  }

  public int getVerticalRotation() {
    return verticalRotation;
  }

  public void cycleVerticalRotation(int amount) {
    this.verticalRotation += amount;
    if (this.verticalRotation > 15) {
      this.verticalRotation = 0;
    }
    if (this.verticalRotation < 0) {
      this.verticalRotation = 15;
    }
    setChanged();
    sync();
  }

  public BlockState getChainState() {
    return chainState;
  }

  public void setChainState(BlockState chainState) {
    this.chainState = chainState;
    setChanged();
    sync();
  }

  @Override
  public void loadAdditional(CompoundTag nbt, HolderLookup.Provider lookup) {
    super.loadAdditional(nbt, lookup);
    var itemStackNbt = nbt.getCompound("itemStack");
    if (!itemStackNbt.isEmpty()) {
      itemStack = ItemStack.OPTIONAL_CODEC.parse(NbtOps.INSTANCE, nbt.getCompound("itemStack")).result().orElse(ItemStack.EMPTY);
    }
    verticalRotation = nbt.getInt("verticalRotation");
    chainState = BlockState.CODEC.parse(NbtOps.INSTANCE, nbt.get("chainState")).result().orElse(Blocks.AIR.defaultBlockState());
  }

  @Override
  protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider lookup) {
    super.saveAdditional(nbt, lookup);
    var itemStackNbt = ItemStack.OPTIONAL_CODEC.encode(itemStack, NbtOps.INSTANCE, new CompoundTag())
      .result().orElse(new CompoundTag());

    if (!((CompoundTag)itemStackNbt).isEmpty()) {
      nbt.put("itemStack", itemStackNbt);
    }
    nbt.putInt("verticalRotation", verticalRotation);
    nbt.put("chainState", BlockState.CODEC.encodeStart(NbtOps.INSTANCE, chainState).result().orElse(new CompoundTag()));
  }

  @Nullable
  @Override
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registryLookup) {
    return saveWithoutMetadata(registryLookup);
  }
}

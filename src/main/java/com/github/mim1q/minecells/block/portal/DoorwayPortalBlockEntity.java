package com.github.mim1q.minecells.block.portal;

import com.github.mim1q.minecells.cc.MineCellsLevelCC;
import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import com.github.mim1q.minecells.structure.grid.SpecialPointIds;
import com.github.mim1q.minecells.util.MathUtils;
import dev.mim1q.gimm1q.interpolation.AnimatedProperty;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import static com.github.mim1q.minecells.block.portal.DoorwayPortalBlock.CLOSED;
import static com.github.mim1q.minecells.block.portal.DoorwayPortalBlock.FACING;
import static com.github.mim1q.minecells.cc.MineCellsLevelCC.PortalsCC.findDataOfPosition;
import static dev.mim1q.gimm1q.client.tooltip.TooltipResolverRegistry.TooltipHelper.splitTextIfExceeds;
import static net.minecraft.world.level.Level.OVERWORLD;

public class DoorwayPortalBlockEntity extends BlockEntity {
  public final AnimatedProperty closedBarsAnimation = new AnimatedProperty(getBlockState().getValue(CLOSED) ? 1f : 0f);

  private ResourceLocation specialPointTarget = SpecialPointIds.ENTRANCE;
  private @Nullable BlockPos posOverride = null;
  private @Nullable UUID ownerId = null;
  private @Nullable String ownerName = null;
  private boolean onlyOwnerCanEnter = false;

  public DoorwayPortalBlockEntity(BlockPos pos, BlockState state) {
    this(MineCellsBlockEntities.DOORWAY, pos, state);
  }

  protected DoorwayPortalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
    super(type, pos, state);
  }

  public ResourceLocation getTexture() {
    return ((DoorwayPortalBlock) getBlockState().getBlock()).type.texture;
  }

  private DoorwayPortalBlock.DoorwayType getDoorwayType() {
    return ((DoorwayPortalBlock) getBlockState().getBlock()).type;
  }

  public ResourceLocation getBackgroundTexture() {
    return ((DoorwayPortalBlock) getBlockState().getBlock()).type.backgroundTexture;
  }

  public BlockPos getOverridePos() {
    return posOverride == null ? worldPosition : posOverride;
  }

  public List<MutableComponent> getLabel() {
    var dimension = getDoorwayType().dimension;
    var list = new ArrayList<MutableComponent>();
    if (ownerName != null)
      list.add(Component.literal(ownerName).withStyle(it -> it.withColor(ChatFormatting.GRAY)));
    var dimensionName = Component.translatable(
      dimension.translationKey).withStyle(it -> it.withColor(dimension.getColor())
    );
    var dimensionTooltip = splitTextIfExceeds(dimensionName, 20);
    for (var text : dimensionTooltip) {
      list.add(text.copy());
    }
    return list;
  }

  public boolean canPlayerEnter(Player player) {
    if (ownerId == null || !onlyOwnerCanEnter) return true;

    return player.getUUID().equals(ownerId);
  }

  public void teleportPlayer(ServerPlayer player, ServerLevel world, MineCellsDimension targetDimension) {
    if (!canPlayerEnter(player)) return;

    var data = findDataOfPosition(world, getTargetPos());
    if (data.isPresent() && data.get().owner().equals(player.getUUID())) {
      MineCellsLevelCC.PortalsCC.visitDimension(world, getTargetPos(), targetDimension);
    }

    if (world.dimension().equals(OVERWORLD)) {
      MineCellsLevelCC.OverworldEntriesCC.setPlayerEntrancePoint(
        player,
        getBlockPos(),
        getTargetPos(),
        getBlockState().getValue(FACING).toYRot(),
        world
      );
    }

    targetDimension.teleportPlayer(player, world, getTargetPos(), this.specialPointTarget);
  }

  private BlockPos getTargetPos() {
    return posOverride == null
      ? new BlockPos(MathUtils.getClosestMultiplePosition(getBlockPos(), 1024))
      : posOverride;
  }

  public float getRotation() {
    return getBlockState().getValue(FACING).toYRot();
  }

  public void update(Player owner, BlockPos posOverride, boolean onlyOwnerCanEnter) {
    this.ownerId = owner.getUUID();
    this.ownerName = owner.getName().getString();
    this.posOverride = posOverride;
    this.onlyOwnerCanEnter = onlyOwnerCanEnter;
    this.setChanged();
    owner.level().sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 0);
  }

  public boolean canEdit(Player player) {
    return player.level().dimension().equals(MineCellsDimension.OVERWORLD.key)
      && (ownerId == null || ownerId.equals(player.getUUID()));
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

    if (nbt.contains("special_point_target"))
      specialPointTarget = ResourceLocation.tryParse(nbt.getString("special_point_target"));
    else if (nbt.contains("upstream"))
      specialPointTarget = nbt.getBoolean("upstream") ? SpecialPointIds.EXIT : SpecialPointIds.ENTRANCE;
    if (nbt.contains("pos_override")) posOverride = BlockPos.of(nbt.getLong("pos_override"));
    if (nbt.contains("owner_id")) ownerId = UUID.fromString(nbt.getString("owner_id"));
    if (nbt.contains("owner_name")) ownerName = nbt.getString("owner_name");
    if (nbt.contains("only_owner_can_enter")) onlyOwnerCanEnter = nbt.getBoolean("only_owner_can_enter");
  }

  @Override
  protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider lookup) {
    super.saveAdditional(nbt, lookup);

    nbt.putString("special_point_target", specialPointTarget.toString());
    if (posOverride != null) nbt.putLong("pos_override", posOverride.asLong());
    if (ownerId != null) nbt.putString("owner_id", ownerId.toString());
    if (ownerName != null) nbt.putString("owner_name", ownerName);
    nbt.putBoolean("only_owner_can_enter", onlyOwnerCanEnter);
  }
}

package com.github.mim1q.minecells.item;

import com.github.mim1q.minecells.block.portal.DoorwayPortalBlock;
import com.github.mim1q.minecells.block.portal.DoorwayPortalBlock.Frame;
import com.github.mim1q.minecells.block.portal.DoorwayPortalBlockEntity;
import com.github.mim1q.minecells.cc.MineCellsLevelCC;
import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.network.ServerPacketHandler;
import com.github.mim1q.minecells.network.s2c.OpenDoorwayScreenS2CPacket;
import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.util.LegacyUtil;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class DoorwayItem extends ItemNameBlockItem {
  private static final String TOOLTIP_VISITED = "item.minecells.prison_doorway.visited";
  private static final String TOOLTIP_NOT_VISITED = "item.minecells.prison_doorway.not_visited";
  private static final String TOOLTIP_BOUND = "item.minecells.prison_doorway.bound";
  private static final String TOOLTIP_NOT_BOUND = "item.minecells.prison_doorway.not_bound";
  private static final String DESCRIPTION = "item.minecells.prison_doorway.description";

  private final DoorwayPortalBlock doorwayBlock;

  public DoorwayItem(Properties settings, DoorwayPortalBlock doorwayBlock) {
    super(doorwayBlock, settings);
    this.doorwayBlock = doorwayBlock;
  }

  @Override
  protected boolean canPlace(BlockPlaceContext context, BlockState state) {
    var world = context.getLevel();
    if (MineCellsDimension.of(world) != MineCellsDimension.OVERWORLD) {
      return false;
    }
    var pos = context.getClickedPos();
    if (
      world.getBlockState(pos.below()).isSolidRender(world, pos)
        || world.getBlockState(pos.below(2)).isSolidRender(world, pos)
    ) {
      var side = context.getClickedFace().getAxis().isVertical()
        ? context.getHorizontalDirection().getOpposite()
        : context.getClickedFace();
      var dy = world.getBlockState(pos.below()).isSolidRender(world, pos) ? 1 : 0;
      var x = side.getAxis() == Direction.Axis.X ? 0 : 1;
      var z = side.getAxis() == Direction.Axis.Z ? 0 : 1;
      for (var y = -1; y <= 1; y++) {
        for (var xz = -1; xz <= 1; xz++) {
          var newPos = pos
            .subtract(side.getNormal())
            .offset(xz * x, y + dy, xz * z);
          var blockState = world.getBlockState(newPos);
          if (!blockState.isSolidRender(world, pos)) {
            return false;
          }
          if (!world.getBlockState(newPos.offset(side.getNormal())).canBeReplaced(context)) {
            return false;
          }
        }
      }
      return super.canPlace(context, state);
    }
    return false;
  }

  @Override
  protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
    if (context.getLevel().isClientSide) {
      return true;
    }

    var frameBlock = (context.getPlayer() != null && context.getPlayer().isCreative())
      ? MineCellsBlocks.UNBREAKABLE_DOORWAY_FRAME
      : MineCellsBlocks.DOORWAY_FRAME;
    var direction = context.getClickedFace().getAxis().isVertical()
      ? context.getHorizontalDirection().getOpposite()
      : context.getClickedFace();
    var world = context.getLevel();
    var pos = context.getClickedPos();
    var dy = world.getBlockState(pos.below()).isSolidRender(world, pos) ? 0 : -1;
    var rightVec = direction.getCounterClockWise().getNormal();
    var leftVec = direction.getClockWise().getNormal();

    // Place and configure doorway block entity
    world.setBlockAndUpdate(pos.offset(0, dy + 1, 0), doorwayBlock.defaultBlockState().setValue(DoorwayPortalBlock.FACING, direction));
    updateCustomBlockEntityTag(world, context.getPlayer(), pos.offset(0, dy + 1, 0), context.getItemInHand());
    var blockEntity = world.getBlockEntity(pos.offset(0, dy + 1, 0));
    if (blockEntity instanceof DoorwayPortalBlockEntity doorway && context.getPlayer() != null) {
      var posOverride = MineCellsLevelCC.PortalsCC.getOrCreatePortal((ServerPlayer) context.getPlayer()).runCenter();
      doorway.update(context.getPlayer(), posOverride, true);
      ServerPacketHandler.CHANNEL.serverHandle(context.getPlayer())
        .send(new OpenDoorwayScreenS2CPacket(pos.offset(0, dy + 1, 0), posOverride));
    }

    // Place frames
    world.setBlockAndUpdate(pos.offset(0, dy, 0), frameBlock.getState(DoorwayPortalBlock.Frame.FillerType.MIDDLE, direction));
    world.setBlockAndUpdate(pos.offset(0, dy + 2, 0), frameBlock.getState(DoorwayPortalBlock.Frame.FillerType.TOP, direction));
    world.setBlockAndUpdate(pos.offset(leftVec).offset(0, dy, 0), frameBlock.getState(DoorwayPortalBlock.Frame.FillerType.LEFT, direction));
    world.setBlockAndUpdate(pos.offset(leftVec).offset(0, dy + 1, 0), frameBlock.getState(DoorwayPortalBlock.Frame.FillerType.LEFT, direction));
    world.setBlockAndUpdate(pos.offset(leftVec).offset(0, dy + 2, 0), frameBlock.getState(DoorwayPortalBlock.Frame.FillerType.TOP_LEFT, direction));
    world.setBlockAndUpdate(pos.offset(rightVec).offset(0, dy, 0), frameBlock.getState(DoorwayPortalBlock.Frame.FillerType.RIGHT, direction));
    world.setBlockAndUpdate(pos.offset(rightVec).offset(0, dy + 1, 0), frameBlock.getState(DoorwayPortalBlock.Frame.FillerType.RIGHT, direction));
    world.setBlockAndUpdate(pos.offset(rightVec).offset(0, dy + 2, 0), frameBlock.getState(DoorwayPortalBlock.Frame.FillerType.TOP_RIGHT, direction));

    return true;
  }

  @Override
  public boolean isFoil(ItemStack stack) {
    return super.isFoil(stack) || LegacyUtil.getOrCreateSubNbt(stack, "BlockEntityTag").contains("posOverride");
  }

  @Override
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
    super.appendHoverText(stack, context, tooltip, type);
    tooltip.add(Component.translatable(DESCRIPTION).withStyle(ChatFormatting.DARK_GRAY));
    if (LegacyUtil.getOrCreateSubNbt(stack, "BlockEntityTag").contains("posOverride")) {
      var posOverride = BlockPos.of(LegacyUtil.getOrCreateSubNbt(stack, "BlockEntityTag").getLong("posOverride"));
      var x = posOverride.getX();
      var z = posOverride.getZ();
      var area = "[x: " + x + ", z: " + z + "]";
      tooltip.add(Component.translatable(TOOLTIP_BOUND, area).withStyle(ChatFormatting.GREEN));
    } else {
      tooltip.add(Component.translatable(TOOLTIP_NOT_BOUND).withStyle(ChatFormatting.DARK_GRAY));
    }
  }
}
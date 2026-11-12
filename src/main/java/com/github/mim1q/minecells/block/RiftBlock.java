package com.github.mim1q.minecells.block;

import com.github.mim1q.minecells.block.blockentity.RiftBlockEntity;
import com.github.mim1q.minecells.cc.MineCellsLevelCC;
import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import com.github.mim1q.minecells.util.TeleportUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class RiftBlock extends BaseEntityBlock {
  public static final MapCodec<RiftBlock> CODEC = simpleCodec(RiftBlock::new);

  public RiftBlock(Properties settings) {
    super(settings);
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new RiftBlockEntity(pos, state);
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return context instanceof EntityCollisionContext entityCtx
      && entityCtx.getEntity() instanceof Player player
      && player.isCreative() ? Shapes.block() : Shapes.empty();
  }

  @Override
  @SuppressWarnings("deprecation")
  public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
    if (
      entity instanceof ServerPlayer player
        && world instanceof ServerLevel serverWorld
        && player.distanceToSqr(Vec3.atBottomCenterOf(pos)) < 1.1
    ) {
      var teleportPos = MineCellsLevelCC.OverworldEntriesCC.getPlayerEntrancePos(player);
      TeleportUtils.teleportToDimension(
        player,
        serverWorld.getServer().overworld(),
        Vec3.atCenterOf(teleportPos.getA()),
        teleportPos.getB()
      );
    }
  }

  @Nullable
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
    return createTickerHelper(type, MineCellsBlockEntities.RIFT, RiftBlockEntity::tick);
  }
}

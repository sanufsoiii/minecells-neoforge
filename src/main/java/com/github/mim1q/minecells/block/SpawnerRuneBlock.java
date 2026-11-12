package com.github.mim1q.minecells.block;

import com.github.mim1q.minecells.block.blockentity.SpawnerRuneBlockEntity;
import com.github.mim1q.minecells.entity.nonliving.SpawnerRuneEntity;
import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import com.github.mim1q.minecells.registry.MineCellsEntities;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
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

public class SpawnerRuneBlock extends BaseEntityBlock {
  public static final MapCodec<SpawnerRuneBlock> CODEC = simpleCodec(SpawnerRuneBlock::new);

  public SpawnerRuneBlock(Properties settings) {
    super(settings);
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  @SuppressWarnings("deprecation")
  @Override
  public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
    if (!newState.isAir() && !world.isClientSide() && state.hasBlockEntity()) {
      var blockEntity = world.getBlockEntity(pos, MineCellsBlockEntities.SPAWNER_RUNE);
      var entity = MineCellsEntities.SPAWNER_RUNE.create(world);
      if (entity != null && blockEntity.isPresent()) {
        entity.setPos(Vec3.atBottomCenterOf(pos));
        world.addFreshEntity(entity);
        entity.controller.setDataId(world, pos, blockEntity.get().controller.getDataId());
        entity.controller.setVisible(blockEntity.get().controller.isVisible());
        entity.controller.setLastActivationTime(blockEntity.get().controller.getLastActivationTime());
      }
    }
    super.onRemove(state, world, pos, newState, moved);
  }

  @Override
  @SuppressWarnings("deprecation")
  public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
    return true;
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new SpawnerRuneBlockEntity(pos, state);
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
    return createTickerHelper(
      type,
      MineCellsBlockEntities.SPAWNER_RUNE,
      (entityWorld, pos, entityState, entity) -> entity.tick(entityWorld, pos, entityState)
    );
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    if (
      context instanceof EntityCollisionContext entityCtx
      && entityCtx.getEntity() instanceof Player player
      && !player.isCreative()
    ) {
      return Shapes.empty();
    }
    return super.getShape(state, world, pos, context);
  }

  @Override
  public RenderShape getRenderShape(BlockState state) {
    return RenderShape.INVISIBLE;
  }
}

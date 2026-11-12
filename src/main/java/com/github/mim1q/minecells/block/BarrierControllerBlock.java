package com.github.mim1q.minecells.block;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.blockentity.BarrierControllerBlockEntity;
import com.github.mim1q.minecells.entity.boss.MineCellsBossEntity;
import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class BarrierControllerBlock extends ConditionalBarrierBlock implements EntityBlock {
  private final BarrierPredicate predicate;

  public BarrierControllerBlock(Properties settings, BarrierPredicate predicate) {
    super(settings);
    this.predicate = predicate;
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return MineCellsBlockEntities.BARRIER_CONTROLLER.create(pos, state);
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
    return type == MineCellsBlockEntities.BARRIER_CONTROLLER
      ? (entityWorld, entityPos, entityState, entity) ->
        ((BarrierControllerBlockEntity)entity).tick(entityWorld, entityPos, entityState)
      : null;
  }

  public boolean shouldBeOpen(Level world, BlockPos pos, BlockState state) {
    return predicate.test(world, pos, state);
  }

  @FunctionalInterface
  public interface BarrierPredicate {
    boolean test(Level world, BlockPos pos, BlockState state);
  }

  public static boolean bossPredicate(Level world, BlockPos pos, BlockState state) {
    var nearestPlayer = world.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 4, false);
    if (nearestPlayer == null) return false;
    var noBossAround = world.getEntitiesOfClass(
      MineCellsBossEntity.class,
      AABB.ofSize(Vec3.atLowerCornerOf(pos), 128, 64, 128),
      EntitySelector.ENTITY_STILL_ALIVE
    ).isEmpty();
    var behindDoorPos = nearestPlayer.position()
      .subtract(Vec3.atLowerCornerOf(pos))
      .multiply(Vec3.atLowerCornerOf(state.getValue(FACING).getNormal()));
    return noBossAround || behindDoorPos.x < 0 || behindDoorPos.z < 0;
  }

  public static boolean bossEntryPredicate(Level world, BlockPos pos, BlockState state) {
    return
      (MineCells.COMMON_CONFIG.unlockedBossEntry() && playerPredicate(world, pos, state))
      || bossPredicate(world, pos, state);
  }

  public static boolean playerPredicate(Level world, BlockPos pos, BlockState state) {
    return world.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 4, false) != null;
  }
}

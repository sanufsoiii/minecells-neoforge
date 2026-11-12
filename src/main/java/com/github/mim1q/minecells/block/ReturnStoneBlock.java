package com.github.mim1q.minecells.block;

import com.github.mim1q.minecells.block.blockentity.ReturnStoneBlockEntity;
import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ReturnStoneBlock extends Block implements EntityBlock {
  public static final ParticleOptions PARTICLE = MineCellsParticles.SPECKLE.get(0xFFC410);
  public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
  public static final VoxelShape SHAPE = box(3.0F, 0.0F, 3.0F, 13.0F, 16.0F, 13.0F);

  public ReturnStoneBlock(Properties settings) {
    super(settings);
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(FACING);
  }

  @Override
  @SuppressWarnings("deprecation")
  public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
    if (world.isClientSide()) {
      return InteractionResult.SUCCESS;
    }
    var blockEntity = world.getBlockEntity(pos);
    if (blockEntity instanceof ReturnStoneBlockEntity returnStone) {
      return returnStone.setPlayer((ServerPlayer) player);
    }
    return InteractionResult.FAIL;
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext ctx) {
    return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
  }

  @Override
  @SuppressWarnings("deprecation")
  public BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  @Override
  public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
    ParticleUtils.addParticle(
      world,
      PARTICLE,
      Vec3.atCenterOf(pos).add(0.0D, 0.75D, 0.0D),
      Vec3.directionFromRotation(random.nextFloat() * 360.0F, random.nextFloat() * 360.0F).scale(0.03D)
    );
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
    return type == MineCellsBlockEntities.RETURN_STONE
      ? (entityWorld, entityPos, entityState, entity) ->
      ((ReturnStoneBlockEntity) entity).tick(entityWorld, entityPos, entityState)
      : null;
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new ReturnStoneBlockEntity(pos, state);
  }
}

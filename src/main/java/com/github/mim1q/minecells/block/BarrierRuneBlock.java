package com.github.mim1q.minecells.block;

import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrierBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BarrierRuneBlock extends BarrierBlock {
  public static final BooleanProperty BOTTOM = BooleanProperty.create("bottom");

  private final boolean solid;

  public BarrierRuneBlock(Properties settings, boolean solid) {
    super(settings);
    this.solid = solid;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(BOTTOM);
    super.createBlockStateDefinition(builder);
  }

  @Override
  protected boolean isPathfindable(BlockState state, PathComputationType type) {
    return false;
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    if (solid) return Shapes.block();
    if (
      context instanceof EntityCollisionContext entityCtx
        && (entityCtx.getEntity() instanceof Monster || entityCtx.getEntity() instanceof Projectile)
    ) {
      return Shapes.block();
    }
    return Shapes.empty();
  }

  @SuppressWarnings("deprecation")
  @Override
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    var item = this.asItem();
    if (item == Blocks.AIR.asItem()) return Shapes.empty();
    return (context.isHoldingItem(item) || context.isHoldingItem(Items.DEBUG_STICK)) ? Shapes.block() : Shapes.empty();
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext ctx) {
    return defaultBlockState().setValue(BOTTOM, !ctx.getLevel().getBlockState(ctx.getClickedPos().below()).is(this));
  }

  @Override
  public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
    if (!state.getValue(BOTTOM)) {
      return;
    }
    ParticleUtils.addParticle(
      world,
      MineCellsParticles.SPECKLE.get(0x00AAEE),
      Vec3.atBottomCenterOf(pos).add(random.nextDouble() - 0.5F, 0.05F, random.nextFloat() - 0.5F),
      new Vec3(0.0F, 0.01F + random.nextDouble() * 0.05F, 0.0F)
    );
  }
}

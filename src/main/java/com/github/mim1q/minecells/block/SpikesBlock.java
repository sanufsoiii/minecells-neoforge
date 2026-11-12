package com.github.mim1q.minecells.block;

import com.github.mim1q.minecells.entity.damage.MineCellsDamageSource;
import com.github.mim1q.minecells.registry.MineCellsItems;
import com.github.mim1q.minecells.registry.MineCellsStatusEffects;
import com.github.mim1q.minecells.util.ModelUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SpikesBlock extends Block {
  private static final VoxelShape SHAPE_BOTTOM = Block.box(0, 0, 0, 16, 2, 16);
  private static final VoxelShape SHAPE_TOP = Block.box(0, 14, 0, 16, 16, 16);
  private static final VoxelShape SHAPE_NORTH = Block.box(0, 0, 14, 16, 16, 16);

  public static final DirectionProperty FACING = DirectionProperty.create("facing");
  public static final BooleanProperty BLOODY = BooleanProperty.create("bloody");

  public SpikesBlock(Properties settings) {
    super(settings);
    this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(BLOODY, false));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING, BLOODY);
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext ctx) {
    return this.defaultBlockState().setValue(FACING, ctx.getClickedFace());
  }

  @Override
  @SuppressWarnings("deprecation")
  public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
    if (entity instanceof LivingEntity livingEntity) {
      livingEntity.addEffect(new MobEffectInstance(MineCellsStatusEffects.BLEEDING, 20 * 10 + 1, 0, false, false, true));
      livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1, false, false, true));
      livingEntity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0, false, false, true));
      if (livingEntity.tickCount % 10 == 0) {
        livingEntity.hurt(MineCellsDamageSource.BLEEDING.get(world, null), 1.0F);
      }
      if (world.getRandom().nextFloat() < 0.01) {
        world.setBlockAndUpdate(pos, state.setValue(BLOODY, true));
      }
    }
  }

  @Override
  public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
    return true;
  }

  @Override
  @SuppressWarnings("deprecation")
  public BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  @Override
  @SuppressWarnings("deprecation")
  public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
    var stack = player.getItemInHand(player.getUsedItemHand());
    if (stack.is(Items.GLASS_BOTTLE) && state.getValue(BLOODY)) {
      if (!world.isClientSide) {
        if (!player.isCreative()) {
          stack.shrink(1);
        }
        player.addItem(MineCellsItems.BLOOD_BOTTLE.getDefaultInstance());
        world.setBlockAndUpdate(pos, state.setValue(BLOODY, false));
      }
      return InteractionResult.SUCCESS;
    }
    return InteractionResult.PASS;
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    Direction dir = state.getValue(FACING);
    return switch (dir) {
      case DOWN -> SHAPE_TOP;
      case UP -> SHAPE_BOTTOM;
      default -> ModelUtils.rotateShape(Direction.NORTH, dir, SHAPE_NORTH);
    };
  }
}

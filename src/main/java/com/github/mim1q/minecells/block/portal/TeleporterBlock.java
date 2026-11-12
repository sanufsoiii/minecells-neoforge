package com.github.mim1q.minecells.block.portal;

import com.github.mim1q.minecells.block.FillerBlock;
import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.util.ModelUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class TeleporterBlock extends BaseEntityBlock {
  public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
  private static final VoxelShape SHAPE = box(0, 0, 6, 16, 16, 10);

  public static final MapCodec<TeleporterBlock> CODEC = simpleCodec(TeleporterBlock::new);

  public TeleporterBlock(Properties settings) {
    super(settings.noOcclusion().lightLevel(state -> 8));
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return null;
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new TeleporterBlockEntity(pos, state);
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(FACING);
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return ModelUtils.rotateShape(Direction.SOUTH, state.getValue(FACING), SHAPE);
  }

  public static class Filler extends FillerBlock {
    public static final EnumProperty<Type> TYPE = EnumProperty.create("type", Type.class);

    public Filler(Properties settings) {
      super(settings.noOcclusion().lightLevel(state -> 8), MineCellsBlocks.TELEPORTER_CORE, true);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(TYPE, FACING);
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return state.getValue(TYPE) == Type.MIDDLE ? Shapes.empty() : super.getCollisionShape(state, world, pos, context);
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return ModelUtils.rotateShape(Direction.SOUTH, state.getValue(FACING), state.getValue(TYPE).shape);
    }

    public enum Type implements StringRepresentable {
      BOTTOM("bottom", Shapes.or(
        Block.box(0, 4, 3, 6, 14, 13),
        Block.box(4, 0, 3, 16, 10, 13)
      )),

      TOP("top", Shapes.or(
        Block.box(0, 2, 3, 6, 12, 13),
        Block.box(4, 6, 3, 16, 16, 13)
      )),

      SIDE_LOWER("side_lower", Shapes.or(
        Block.box(0, 4, 3, 10, 16, 13),
        Block.box(4, 0, 3, 14, 6, 13)
      )),

      SIDE_UPPER("side_upper", Shapes.or(
        Block.box(0, 0, 3, 10, 12, 13),
        Block.box(4, 10, 3, 14, 16, 13)
      )),

      CORNER_LOWER("corner_lower", Shapes.or(
        Block.box(4, 10, 3, 14, 16, 13),
        Block.box(10, 4, 3, 16, 14, 13)
      )),

      CORNER_UPPER("corner_upper", Shapes.or(
        Block.box(4, 0, 3, 14, 6, 13),
        Block.box(10, 2, 3, 16, 12, 13)
      )),

      MIDDLE("middle", SHAPE);

      private final String name;
      public final VoxelShape shape;

      Type(String name, VoxelShape shape) {
        this.name = name;
        this.shape = shape;
      }

      @Override
      public String getSerializedName() {
        return name;
      }
    }
  }
}

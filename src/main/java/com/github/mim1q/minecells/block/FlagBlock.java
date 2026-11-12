package com.github.mim1q.minecells.block;

import net.minecraft.util.StringRepresentable;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.blockentity.FlagBlockEntity;
import com.github.mim1q.minecells.util.ModelUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class FlagBlock extends BaseEntityBlock {

  public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
  public static final BooleanProperty WAVING = BooleanProperty.create("waving");
  public static final EnumProperty<Placement> PLACEMENT = EnumProperty.create("placement", Placement.class);

  public static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 14.0D, 16.0D, 16.0D, 16.0D);
  public static final VoxelShape CENTERED_SHAPE = Block.box(0.0D, 0.0D, 7.0D, 16.0D, 16.0D, 9.0D);
  public static final VoxelShape HORIZONTAL_SHAPE = box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0);

  public static final MapCodec<FlagBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
    propertiesCodec(),
    ExtraCodecs.NON_EMPTY_STRING.fieldOf("texture").forGetter(it -> it.name),
    Codec.BOOL.fieldOf("large").forGetter(it -> it.large)
  ).apply(instance, FlagBlock::new));

  public final ResourceLocation texture;
  private final String name;
  public final boolean large;

  public FlagBlock(Properties settings, String name, boolean large) {
    super(settings);
    this.name = name;
    this.texture = MineCells.createId("textures/blockentity/banner/" + name + ".png");
    this.large = large;
    this.registerDefaultState(defaultBlockState()
      .setValue(FACING, Direction.NORTH)
      .setValue(WAVING, true)
      .setValue(PLACEMENT, Placement.SIDE)
    );
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new FlagBlockEntity(pos, state);
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING, WAVING, PLACEMENT);
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext ctx) {
    if (ctx.getClickedFace() == Direction.UP) {
      return null;
    }
    if (ctx.getClickedFace() == Direction.DOWN) {
      return defaultBlockState()
        .setValue(FACING, ctx.getHorizontalDirection().getOpposite())
        .setValue(PLACEMENT, Placement.CENTERED);
    }
    if (ctx.getLevel().getBlockState(BlockPos.containing(ctx.getClickLocation())).is(BlockTags.FENCES)) {
      return defaultBlockState()
        .setValue(FACING, ctx.getClickedFace())
        .setValue(WAVING, true)
        .setValue(PLACEMENT, Placement.HORIZONTAL);
    }
    var offset = ctx.getClickedFace().getOpposite().getNormal();
    var state0 = ctx.getLevel().getBlockState(ctx.getClickedPos().offset(offset).below());
    var state1 = ctx.getLevel().getBlockState(ctx.getClickedPos().offset(offset).below(2));
    return defaultBlockState()
      .setValue(FACING, ctx.getClickedFace())
      .setValue(WAVING, state0.isAir() && state1.isAir());
  }

  @Override
  @SuppressWarnings("deprecation")
  public BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  @Override
  @SuppressWarnings("deprecation")
  public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
    world.setBlockAndUpdate(pos, state.setValue(WAVING, !state.getValue(WAVING)));
    return InteractionResult.SUCCESS;
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    var shape = switch (state.getValue(PLACEMENT)) {
      case SIDE -> SHAPE;
      case CENTERED -> CENTERED_SHAPE;
      case HORIZONTAL -> HORIZONTAL_SHAPE;
    };
    return ModelUtils.rotateShape(Direction.NORTH, state.getValue(FACING), shape);
  }

  @Override
  public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
    return true;
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  public enum Placement implements StringRepresentable {
    SIDE("side"),
    CENTERED("centered"),
    HORIZONTAL("horizontal");

    private final String name;

    Placement(String name) {
      this.name = name;
    }

    @Override
    public String getSerializedName() {
      return this.name;
    }
  }
}

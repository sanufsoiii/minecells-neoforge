package com.github.mim1q.minecells.block.portal;

import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.screen.ScreenUtils;
import com.github.mim1q.minecells.util.ModelUtils;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.mim1q.gimm1q.interpolation.Easing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DoorwayPortalBlock extends BaseEntityBlock {
  public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
  public static final BooleanProperty CLOSED = BooleanProperty.create("closed");

  public static final MapCodec<DoorwayPortalBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
    propertiesCodec(),
    StringRepresentable.fromValues(DoorwayType::values).fieldOf("type").forGetter(it -> it.type)
  ).apply(instance, DoorwayPortalBlock::new));

  private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 8.0, 16.0, 16.0, 16.0);
  private static final VoxelShape COLLISION_SHAPE = Block.box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0);
  public final DoorwayType type;

  public DoorwayPortalBlock(Properties settings, DoorwayType type) {
    super(settings);
    this.type = type;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(FACING);
    builder.add(CLOSED);
  }

  @Override
  @SuppressWarnings("deprecation")
  public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
    if (world.isClientSide()) {
      var entity = world.getBlockEntity(pos);
      if (entity instanceof DoorwayPortalBlockEntity doorway && doorway.canEdit(player)) {
        ScreenUtils.openDoorwaySelectionScreen(pos, doorway.getOverridePos());
      }
      return InteractionResult.SUCCESS;
    }
    return InteractionResult.SUCCESS;
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return ModelUtils.rotateShape(Direction.NORTH, state.getValue(FACING), SHAPE);
  }

  @Override
  @SuppressWarnings("deprecation")
  public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    if (context instanceof EntityCollisionContext entityShapeContext) {
      var entity = entityShapeContext.getEntity();
      var blockEntity = world.getBlockEntity(pos, MineCellsBlockEntities.DOORWAY).orElse(null);
      if (entity instanceof Player player && blockEntity != null) {
        if (!blockEntity.canPlayerEnter(player) || state.getValue(CLOSED)) {
          return getShape(state, world, pos, context);
        }
      }
    }
    return ModelUtils.rotateShape(Direction.NORTH, state.getValue(FACING), COLLISION_SHAPE);
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new DoorwayPortalBlockEntity(pos, state);
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  @Override
  public RenderShape getRenderShape(BlockState state) {
    return RenderShape.MODEL;
  }

  @Override
  @SuppressWarnings("deprecation")
  public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
    if (world instanceof ServerLevel serverWorld && !state.getValue(CLOSED)) {
      var box = ModelUtils.rotateShape(Direction.NORTH, state.getValue(FACING), COLLISION_SHAPE).bounds()
        .move(pos)
        .inflate(0.01);
      if (entity.getBoundingBox().intersects(box) && entity instanceof ServerPlayer player) {
        var blockentity = world.getBlockEntity(pos);
        if (blockentity instanceof DoorwayPortalBlockEntity doorway) {
          doorway.teleportPlayer(player, serverWorld, type.dimension);
        }
      }
    }
  }

  @Override
  public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
    var direction = state.getValue(FACING);
    var rotatedVector = Vec3.atLowerCornerOf(direction.getClockWise().getNormal());
    for (int i = 0; i < 3; i++) {
      var dx = rotatedVector.x() * (random.nextDouble() * 1.4 - 0.7);
      var dy = random.nextDouble() * 2.4 - 1.5;
      var dz = rotatedVector.z() * (random.nextDouble() * 1.4 - 0.7);
      var particlePos = Vec3.atCenterOf(pos)
        .add(Vec3.atLowerCornerOf(direction.getOpposite().getNormal()).scale(0.48))
        .add(dx, dy, dz);
      world.addParticle(
        MineCellsParticles.SPECKLE.get(type.color),
        particlePos.x, particlePos.y, particlePos.z,
        (random.nextDouble() * 0.02 + 0.03) * direction.getStepX(),
        random.nextDouble() * 0.02 - 0.01,
        (random.nextDouble() * 0.02 + 0.03) * direction.getStepZ()
      );
    }
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
    return (entityWorld, entityPos, entityState, entity) -> {
      if (entityWorld.getGameTime() % 5 == 0 && entity instanceof DoorwayPortalBlockEntity doorway) {
        if (entityWorld.isClientSide()) {
          var closed = doorway.getBlockState().getValue(CLOSED);
          doorway.closedBarsAnimation.transitionTo(closed ? 1f : 0f, 10f, closed ? Easing::easeOutBounce : Easing::easeOutCubic);
          return;
        }

        var dir = Vec3.atLowerCornerOf(entityState.getValue(FACING).getNormal().multiply(2));
        var players = entityWorld.getEntitiesOfClass(Player.class, AABB.ofSize(entityPos.getCenter(), 3.0, 2.0, 3.0).move(dir.scale(0.5)), it -> true);
        var closed = players.isEmpty() || players.stream().anyMatch(it -> !doorway.canPlayerEnter(it));
        entityWorld.setBlockAndUpdate(entityPos, entityState.setValue(CLOSED, closed));
      }
    };
  }

  @Override
  @SuppressWarnings("deprecation")
  public BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  @Override
  @SuppressWarnings("deprecation")
  public BlockState mirror(BlockState state, Mirror mirror) {
    return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
  }

  @Override
  @SuppressWarnings("deprecation")
  public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
    super.onRemove(state, world, pos, newState, moved);
    if (world.isClientSide()) return;
    if (newState.getBlock() instanceof DoorwayPortalBlock) return;
    var facing = state.getValue(FACING);
    var x = facing.getClockWise().getStepX();
    var z = facing.getClockWise().getStepZ();
    for (int xz = -1; xz <= 1; xz++) {
      for (int y = -1; y <= 1; y++) {
        world.destroyBlock(pos.offset(x * xz, y, z * xz), true);
      }
    }
  }

  @Override
  @SuppressWarnings("deprecation")
  public void neighborChanged(BlockState state, Level world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
    MineCellsBlocks.DOORWAY_FRAME.neighborChanged(state, world, pos, sourceBlock, sourcePos, notify);
  }

  @Override
  @SuppressWarnings("deprecation")
  public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
    var stacks = super.getDrops(state, builder);
    return stacks;
  }

  public enum DoorwayType implements StringRepresentable {
    OVERWORLD(MineCellsDimension.OVERWORLD, 0x8EF96D),
    PRISON(MineCellsDimension.PRISONERS_QUARTERS, 0x54EF88),
    PROMENADE(MineCellsDimension.PROMENADE_OF_THE_CONDEMNED, 0x93FFF7),
    INSUFFERABLE_CRYPT(MineCellsDimension.INSUFFERABLE_CRYPT, 0xFF4CF4),
    RAMPARTS(MineCellsDimension.RAMPARTS, 0xFFC540),
    BLACK_BRIDGE(MineCellsDimension.BLACK_BRIDGE, 0x623cc9);

    public final MineCellsDimension dimension;
    public final ResourceLocation texture;
    public final ResourceLocation backgroundTexture;
    public final int color;

    DoorwayType(MineCellsDimension dimension, int color) {
      this.dimension = dimension;
      this.texture = MineCells.createId("textures/block/doorway/" + dimension.key.location().getPath() + ".png");
      this.backgroundTexture = MineCells.createId("textures/block/doorway/" + dimension.key.location().getPath() + "_background.png");
      this.color = color;
    }

    @Override
    public String getSerializedName() {
      return dimension.key.location().getPath();
    }
  }

  public static class Frame extends Block {
    private static final EnumProperty<FillerType> TYPE = EnumProperty.create("type", FillerType.class);

    public Frame(Properties settings) {
      super(settings);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(FACING, TYPE);
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return ModelUtils.rotateShape(Direction.NORTH, state.getValue(FACING), state.getValue(TYPE).outlineShape);
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return ModelUtils.rotateShape(Direction.NORTH, state.getValue(FACING), state.getValue(TYPE).collisionShape);
    }

    public BlockState getState(FillerType type, Direction direction) {
      return defaultBlockState().setValue(FACING, direction).setValue(TYPE, type);
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState rotate(BlockState state, Rotation rotation) {
      return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(BlockState state, Mirror mirror) {
      return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    @SuppressWarnings("deprecation")
    public void neighborChanged(BlockState state, Level world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
      if (
        MineCellsDimension.of(world) == MineCellsDimension.OVERWORLD
          && sourcePos.equals(pos.subtract(state.getValue(FACING).getNormal()))
          && !world.getBlockState(sourcePos).isFaceSturdy(world, sourcePos, state.getValue(FACING))
      ) {
        destroy(world, pos, state);
        world.destroyBlock(pos, true);
      }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
      super.onRemove(state, world, pos, newState, moved);
      if (world.isClientSide()) return;
      var breakPos = getBreakPos(state, pos);
      world.getBlockState(breakPos).getBlock().destroy(world, breakPos, world.getBlockState(breakPos));
      world.destroyBlock(breakPos, true);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
      var portalPos = getBreakPos(state, pos);
      var portal = world.getBlockState(portalPos);

      if (portalPos.equals(pos)) return InteractionResult.PASS;

      if (portal.getBlock() instanceof DoorwayPortalBlock || portal.getBlock() instanceof Frame) {
        return portal.useWithoutItem(
          world,
          player,
          new BlockHitResult(
            portalPos.getCenter(),
            hit.getDirection(),
            portalPos,
            hit.isInside()
        ));
      }

      return InteractionResult.PASS;
    }

    private BlockPos getBreakPos(BlockState state, BlockPos pos) {
      var direction = state.getValue(FACING);
      var offset = state.getValue(TYPE).breakOffset;
      var x = direction.getCounterClockWise().getStepX();
      var z = direction.getCounterClockWise().getStepZ();
      return pos.offset(offset.getX() * x, offset.getY(), offset.getX() * z);
    }

    public enum FillerType implements StringRepresentable {
      MIDDLE(SHAPE, COLLISION_SHAPE, "middle", new Vec3i(0, 1, 0)),
      RIGHT(
        box(4.0, 0.0, 8.0, 16.0, 16.0, 16.0),
        box(4.0, 0.0, 8.0, 12.0, 16.0, 16.0),
        "right",
        new Vec3i(-1, 0, 0)
      ),
      LEFT(
        box(0.0, 0.0, 8.0, 12.0, 16.0, 16.0),
        box(4.0, 0.0, 8.0, 12.0, 16.0, 16.0),
        "left",
        new Vec3i(1, 0, 0)
      ),
      TOP_RIGHT(
        box(4.0, 0.0, 8.0, 16.0, 16.0, 16.0),
        Shapes.or(
          box(4.0, 0.0, 8.0, 12.0, 16.0, 16.0),
          box(12.0, 8.0, 8.0, 16.0, 16.0, 16.0)
        ),
        "top_right",
        new Vec3i(-1, 0, 0)
      ),
      TOP_LEFT(
        box(0.0, 0.0, 8.0, 12.0, 16.0, 16.0),
        Shapes.or(
          box(4.0, 0.0, 8.0, 12.0, 16.0, 16.0),
          box(0.0, 8.0, 8.0, 4.0, 16.0, 16.0)
        ),
        "top_left",
        new Vec3i(1, 0, 0)
      ),
      TOP(
        SHAPE,
        box(0.0, 8.0, 8.0, 16.0, 16.0, 16.0),
        "top",
        new Vec3i(0, -1, 0)
      );

      public final VoxelShape outlineShape;
      public final VoxelShape collisionShape;
      private final String name;
      private final Vec3i breakOffset;

      FillerType(VoxelShape outlineShape, VoxelShape collisionShape, String name, Vec3i breakOffset) {
        this.outlineShape = outlineShape;
        this.collisionShape = collisionShape;
        this.name = name;
        this.breakOffset = breakOffset;
      }

      @Override
      public String getSerializedName() {
        return name;
      }
    }
  }
}

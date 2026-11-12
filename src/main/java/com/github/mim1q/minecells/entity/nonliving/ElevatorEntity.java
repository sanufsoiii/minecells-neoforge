package com.github.mim1q.minecells.entity.nonliving;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.MineCellsBlockTags;
import com.github.mim1q.minecells.entity.SewersTentacleEntity;
import com.github.mim1q.minecells.entity.damage.MineCellsDamageSource;
import com.github.mim1q.minecells.network.ServerPacketHandler;
import com.github.mim1q.minecells.network.s2c.ElevatorDestroyedS2CPacket;
import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.registry.MineCellsEntities;
import com.github.mim1q.minecells.registry.MineCellsItems;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.ParticleUtils;
import com.github.mim1q.minecells.util.PlayerLookupUtil;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ElevatorEntity extends Entity {

  private static final EntityDataAccessor<Boolean> MOVING = SynchedEntityData.defineId(ElevatorEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> GOING_UP = SynchedEntityData.defineId(ElevatorEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> ROTATED = SynchedEntityData.defineId(ElevatorEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Float> VELOCITY_MODIFIER = SynchedEntityData.defineId(ElevatorEntity.class, EntityDataSerializers.FLOAT);
  private static final EntityDataAccessor<Integer> MIN_Y = SynchedEntityData.defineId(ElevatorEntity.class, EntityDataSerializers.INT);
  private static final EntityDataAccessor<Integer> MAX_Y = SynchedEntityData.defineId(ElevatorEntity.class, EntityDataSerializers.INT);

  private boolean unbreakable = false;
  protected double serverY;
  protected int interpolationSteps = 0;
  protected int stoppedTicks = 0;
  protected boolean setup = false;
  boolean wasMoving = false;

  boolean poweredTop = true;
  boolean poweredBottom = true;

  float maxSpeed = MineCells.COMMON_CONFIG.elevator().speed;
  float acceleration = MineCells.COMMON_CONFIG.elevator().acceleration;
  float damage = MineCells.COMMON_CONFIG.elevator().damage;

  protected ArrayList<LivingEntity> hitEntities = new ArrayList<>();

  public ElevatorEntity(EntityType<ElevatorEntity> type, Level world) {
    super(type, world);
    this.blocksBuilding = true;
    this.noCulling = true;
    this.noPhysics = true;
    this.serverY = this.getY();
  }

  public static ElevatorEntity spawn(Level world, int x, int z, int minY, int maxY, boolean isRotated, boolean isGoingUp) {
    ElevatorEntity elevator = new ElevatorEntity(MineCellsEntities.ELEVATOR, world);
    elevator.setPos(x + 0.5D, isGoingUp ? maxY : minY, z + 0.5D);
    elevator.setMaxY(maxY);
    elevator.setMinY(minY);
    elevator.setRotated(isRotated);
    elevator.setGoingUp(isGoingUp);
    world.addFreshEntity(elevator);
    return elevator;
  }

  public void setUnbreakable(boolean unbreakable) {
    this.unbreakable = unbreakable;
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    builder.define(MOVING, false);
    builder.define(GOING_UP, false);
    builder.define(ROTATED, false);
    builder.define(VELOCITY_MODIFIER, 0.0F);
    builder.define(MIN_Y, (int) this.getY());
    builder.define(MAX_Y, (int) this.getY());
  }

  @Override
  public void tick() {
    super.tick();
    double nextY = this.getY() + this.getDeltaMovement().y;

    if (!level().isClientSide()) {
      float modifiedAcceleration = this.isGoingUp() ? this.acceleration : -this.acceleration;
      this.setVelocityModifier(Mth.clamp(modifiedAcceleration + this.getVelocityModifier(), -1.0F, 1.0F));
      this.setDeltaMovement(0.0D, this.maxSpeed * this.getVelocityModifier(), 0.0D);
      this.hasImpulse = true;
      this.hurtMarked = true;

      boolean isMoving = !(nextY < this.getMinY() || nextY > this.getMaxY());

      if (isMoving()) {
        this.stoppedTicks = 0;
      } else {
        if (this.stoppedTicks == 1) {
          this.playSound(MineCellsSounds.ELEVATOR_STOP, 1.0F, 1.0F);
        }
        this.stoppedTicks++;
      }

      if (!isMoving) {
        if (this.isGoingUp()) {
          this.setVelocityModifier(Math.max(this.getVelocityModifier(), 0.0F));
        } else {
          this.setVelocityModifier(Math.min(this.getVelocityModifier(), 0.0F));
        }
      }

      this.setMoving(isMoving);

      this.interpolationSteps = 0;
      this.syncPacketPositionCodec(this.getX(), this.getY(), this.getZ());
      this.handlePassengers();
      this.handleRedstone();
    } else {
      if (wasMoving && !isMoving() && !this.isGoingUp()) {
        BlockPos pos = new BlockPos(this.getBlockX(), this.getMinY() - 1, this.getBlockZ());
        BlockState state = this.getCommandSenderWorld().getBlockState(pos);
        ParticleOptions particle = new BlockParticleOption(ParticleTypes.BLOCK, state);
        if (!state.isAir() && nextY < this.getMinY()) {
          for (int i = 0; i < 20; i++) {
            double rx = this.random.nextDouble() - 0.5D;
            double rz = this.random.nextDouble() - 0.5D;
            Vec3 vel = new Vec3(rx, 0.1D, rz).normalize();
            ParticleUtils.addParticle(level(), particle, this.position().add(vel), vel.scale(10.0D));
            ParticleUtils.addParticle(level(), ParticleTypes.CAMPFIRE_COSY_SMOKE, this.position().add(vel), vel.scale(0.01D));
          }
        }
      }
      this.wasMoving = this.isMoving();
    }

    if (this.interpolationSteps > 0) {
      double d = this.getX();
      double e = this.getY() + (this.serverY - this.getY()) / (double) this.interpolationSteps;
      double f = this.getZ();
      this.interpolationSteps--;
      this.setPos(d, e, f);
    }

    double clampedY = Mth.clamp(this.getY() + this.getDeltaMovement().y, this.getMinY(), this.getMaxY());
    this.setPos(this.getX(), clampedY, this.getZ());

    if (this.isMoving()) {
      if (level().isClientSide()) {
        double z = this.isRotated() ? 1.0D : 0.0D;
        double x = 1.0D - z;
        this.spawnMovementParticles(new Vec3(-x, 0.0D, -z));
        this.spawnMovementParticles(new Vec3(x, 0.0D, z));
      } else if (!this.isGoingUp()) {
        this.handleEntitiesBelow();
      }
    }

    if (this.shouldBeRemoved()) {
      this.kill();
    }
  }

  private boolean shouldBeRemoved() {
    BlockPos pos0 = this.blockPosition().west();
    BlockPos pos1 = this.blockPosition().east();
    if (this.isRotated()) {
      pos0 = this.blockPosition().south();
      pos1 = this.blockPosition().north();
    }
    BlockState state0 = level().getBlockState(pos0);
    BlockState state1 = level().getBlockState(pos1);

    if (state0.getBlock() instanceof ChainBlock && state1.getBlock() instanceof ChainBlock) {
      return state0.getValue(ChainBlock.AXIS) != Direction.Axis.Y && state1.getValue(ChainBlock.AXIS) != Direction.Axis.Y;
    }
    return true;
  }

  @Override
  public boolean skipAttackInteraction(Entity attacker) {
    if (attacker instanceof Player player && !this.unbreakable) {
      if (player.swingingArm != null && player.getItemInHand(player.swingingArm).getItem() instanceof AxeItem) {
        this.kill();
      }
    }
    return super.skipAttackInteraction(attacker);
  }

  @Override
  public void kill() {
    if (!level().isClientSide()) {
      ItemStack[] items = {
        new ItemStack(Blocks.CHAIN, this.random.nextInt(3) + 2),
        new ItemStack(MineCellsBlocks.PUTRID_WOOD.planks, 1),
        new ItemStack(MineCellsItems.ELEVATOR_MECHANISM, this.random.nextInt(3))
      };

      for (ItemStack itemStack : items) {
        ItemEntity entity = new ItemEntity(level(), this.getX(), this.getY(), this.getZ(), itemStack);
        level().addFreshEntity(entity);
      }
      this.playSound(SoundEvents.WOOD_BREAK, 1.0F, 1.0F);
      for (ServerPlayer player : PlayerLookupUtil.tracking(this)) {
        ServerPacketHandler.CHANNEL.serverHandle(player).send(new ElevatorDestroyedS2CPacket(position()));
      }
      super.kill();
    }
  }

  @Override
  public void lerpTo(double x, double y, double z, float yaw, float pitch, int interpolationSteps) {
    this.setPos(x, this.getY(), z);
    this.serverY = y;
    this.interpolationSteps = interpolationSteps;
  }

  protected void spawnMovementParticles(Vec3 offset) {
    for (int i = 0; i < 5; i++) {
      double rx = (this.random.nextDouble() - 0.5D) * 0.5D;
      double rz = (this.random.nextDouble() - 0.5D) * 0.5D;
      ParticleUtils.addParticle(level(),
        ParticleTypes.ELECTRIC_SPARK,
        this.position().add(offset),
        new Vec3(rx, this.isGoingUp() ? -1.0D : 1.0D, rz));
    }
  }

  public void handlePassengers() {
    if (this.isMoving()) {
      this.addPassengers();
    } else if (this.stoppedTicks > 1) {
      this.ejectPassengers();
      this.hitEntities.clear();
    }
  }

  public void addPassengers() {
    List<LivingEntity> entities = level().getEntitiesOfClass(
      LivingEntity.class,
      this.getBoundingBox().inflate(0.0D, 0.5D, 0.0D),
      this::canBePassenger
    );

    for (LivingEntity e : entities) {
      if (e instanceof PathfinderMob pathAwareEntity) {
        pathAwareEntity.getNavigation().stop();
      }
      e.startRiding(this);
    }
  }

  protected boolean canBePassenger(LivingEntity entity) {
    return !this.hitEntities.contains(entity)
      && entity.getY() >= this.getY()
      && !entity.isShiftKeyDown()
      && !(entity instanceof SewersTentacleEntity);
  }

  public void handleEntitiesBelow() {
    List<LivingEntity> entities = level().getEntitiesOfClass(
      LivingEntity.class,
      this.getBoundingBox().move(0.0D, -1.0D, 0.0D),
      e -> !this.hitEntities.contains(e));

    for (LivingEntity e : entities) {
      if (!this.hitEntities.contains(e)) {
        e.setDeltaMovement(e.position()
          .subtract(this.position())
          .normalize()
          .multiply(3.0D, 0.0D, 3.0D)
          .add(0.0D, 0.5D, 0.0D));
        e.hurt(MineCellsDamageSource.ELEVATOR.get(level(), null), this.damage);
        this.hitEntities.add(e);
      }
    }

    if (
      !entities.isEmpty()
        && !level().isClientSide
        && this.getFirstPassenger() instanceof ServerPlayer player
        && level().getServer() != null
    ) {
      var advancement = level().getServer().getAdvancements().get(MineCells.createId("elevator"));
      player.getAdvancements().award(advancement, "entity_squashed");
    }
  }

  public void handleRedstone() {
    boolean top = this.checkSignal(this.getMaxY());
    boolean bottom = this.checkSignal(this.getMinY());

    if (top && !this.poweredTop && !this.isGoingUp()) {
      startMoving(true, true);
    } else if (bottom & !this.poweredBottom && this.isGoingUp()) {
      startMoving(false, true);
    }

    this.poweredTop = top;
    this.poweredBottom = bottom;
  }

  protected boolean checkSignal(int y) {
    final Vec3i[] offsets = {
      new Vec3i(-2, 0, 0),
      new Vec3i(0, 0, -2),
      new Vec3i(0, 0, 2),
      new Vec3i(2, 0, 0)
    };

    BlockPos pos = new BlockPos(this.getBlockX(), y, this.getBlockZ());
    for (Vec3i offset : offsets) {
      if (level().getBestNeighborSignal(pos.offset(offset)) > 0) {
        return true;
      }
    }
    return false;
  }

  public static boolean validateShaft(Level world, int x, int z, int minY, int maxY, boolean rotated) {
    // Box box = new Box(x - 2.0D, minY - 1.0D, z - 2.0D, x + 3.0D, maxY + 1.0D, x + 3.0D);

    final Vec3i[] offsets = {
      new Vec3i(-1, 0, -1),
      new Vec3i(-1, 0, 0), // [1] West
      new Vec3i(-1, 0, 1),
      new Vec3i(0, 0, -1), // [3] North
      new Vec3i(0, 0, 0),
      new Vec3i(0, 0, 1), // [5] South
      new Vec3i(1, 0, -1),
      new Vec3i(1, 0, 0), // [7] East
      new Vec3i(1, 0, 1),
    };
    int chain0 = 1;
    int chain1 = 7;
    if (rotated) {
      chain0 = 3;
      chain1 = 5;
    }
    // Check if certain blocks are air and chains
    for (int i = 0; i < 9; i++) {
      boolean chain = i == chain0 || i == chain1;
      for (int y = minY; y <= maxY + 1; y++) {
        // Skip assembler positions
        if (i == 4 && (y == minY || y == maxY)) {
          continue;
        }
        BlockPos pos = new BlockPos(x, y, z);
        BlockPos offsetPos = pos.offset(offsets[i]);
        BlockState state = world.getBlockState(offsetPos);
        if (chain) {
          if (
            !(state.is(MineCellsBlockTags.ELEVATOR_CHAINS) && state.getProperties().contains(ChainBlock.AXIS))
              || state.getValue(ChainBlock.AXIS) != Direction.Axis.Y
          ) {
            return false;
          }
        } else if (state.isRedstoneConductor(world, offsetPos)) {
          return false;
        }
      }
    }

    return true;
  }

  public boolean startMoving(boolean isGoingUp, boolean fromRedstone) {
    if ((!this.isMoving() || fromRedstone)
      && validateShaft(level(), this.getBlockX(), this.getBlockZ(), this.getMinY(), this.getMaxY(), this.isRotated())) {
      if (!level().isClientSide() && (this.stoppedTicks > 5 || fromRedstone)) {
        this.setGoingUp(isGoingUp);
        if (!this.isMoving() && this.stoppedTicks > 5) {
          this.setVelocityModifier(0.0F);
          this.playSound(MineCellsSounds.ELEVATOR_START, 1.0F, 1.0F);
        }
        this.setMoving(true);
      }
      return true;
    }
    return false;
  }

  @Override
  public InteractionResult interactAt(Player player, Vec3 hitPos, InteractionHand hand) {
    return interact(player, hand);
  }

  @Override
  public InteractionResult interact(Player player, InteractionHand hand) {
    boolean result = startMoving(!this.isGoingUp(), false);
    if (result && !level().isClientSide()) {
      this.addPassengers();
    }
    return result ? InteractionResult.SUCCESS : InteractionResult.FAIL;
  }

  @Nullable
  @Override
  public ItemStack getPickResult() {
    return new ItemStack(MineCellsBlocks.ELEVATOR_ASSEMBLER.asItem());
  }

  @Override
  public void positionRider(Entity passenger, Entity.MoveFunction positionUpdater) {
    positionUpdater.accept(passenger, passenger.xo, this.getY() + 0.5D, passenger.zo);
  }

  @Override
  public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
    if (this.isMoving()) {
      return new Vec3(passenger.xo, this.getY(), passenger.zo);
    }
    return new Vec3(passenger.xo, this.getY() + 0.5D, passenger.zo);
  }

  @Override
  protected boolean canAddPassenger(Entity passenger) {
    return true;
  }

  @Override
  public void move(MoverType movementType, Vec3 movement) {
    if (movementType != MoverType.SELF) {
      return;
    }
    super.move(movementType, movement);
  }

  @Override
  public boolean canBeCollidedWith() {
    return !this.isMoving();
  }

  @Override
  public boolean canCollideWith(Entity other) {
    return true;
  }

  @Override
  public boolean isPickable() {
    return true;
  }

  public boolean isMoving() {
    return this.entityData.get(MOVING);
  }

  public void setMoving(boolean moving) {
    this.entityData.set(MOVING, moving);
  }

  public boolean isGoingUp() {
    return this.entityData.get(GOING_UP);
  }

  public void setGoingUp(boolean goingUp) {
    this.entityData.set(GOING_UP, goingUp);
  }

  public boolean isRotated() {
    return this.entityData.get(ROTATED);
  }

  public void setRotated(boolean rotated) {
    this.entityData.set(ROTATED, rotated);
  }

  public float getVelocityModifier() {
    return this.entityData.get(VELOCITY_MODIFIER);
  }

  public void setVelocityModifier(float velocityModifier) {
    this.entityData.set(VELOCITY_MODIFIER, velocityModifier);
  }

  public int getMaxY() {
    return this.entityData.get(MAX_Y);
  }

  public void setMaxY(int maxY) {
    this.entityData.set(MAX_Y, maxY);
  }

  public int getMinY() {
    return this.entityData.get(MIN_Y);
  }

  public void setMinY(int minY) {
    this.entityData.set(MIN_Y, minY);
  }

  @Override
  protected void readAdditionalSaveData(CompoundTag nbt) {
    this.setGoingUp(nbt.getBoolean("up"));
    this.setMinY(nbt.getInt("minY"));
    this.setMaxY(nbt.getInt("maxY"));
    this.setRotated(nbt.getBoolean("rotated"));
    this.setup = nbt.getBoolean("setup");
    this.poweredTop = nbt.getBoolean("poweredTop");
    this.poweredBottom = nbt.getBoolean("poweredBottom");
    this.unbreakable = nbt.getBoolean("unbreakable");
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag nbt) {
    nbt.putBoolean("up", this.isGoingUp());
    nbt.putInt("minY", this.getMinY());
    nbt.putInt("maxY", this.getMaxY());
    nbt.putBoolean("rotated", this.isRotated());
    nbt.putBoolean("setup", this.setup);
    nbt.putBoolean("poweredTop", this.poweredTop);
    nbt.putBoolean("poweredBottom", this.poweredBottom);
    nbt.putBoolean("unbreakable", this.unbreakable);
  }
}

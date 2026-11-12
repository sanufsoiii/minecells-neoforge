package com.github.mim1q.minecells.structure.grid.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Rotation;

public class Vec3iCursor extends BlockPos.MutableBlockPos {
  private Direction direction = Direction.SOUTH;

  public Vec3iCursor(Vec3i pos, Direction direction) {
    super(pos.getX(), pos.getY(), pos.getZ());
    this.direction = direction;
  }

  public Vec3iCursor(Vec3i pos) {
    super(pos.getX(), pos.getY(), pos.getZ());
  }

  public Vec3iCursor split() {
    return new Vec3iCursor(this, direction);
  }

  public Vec3iCursor turnLeft() {
    direction = direction.getCounterClockWise();
    return this;
  }

  public Vec3iCursor turnRight() {
    direction = direction.getClockWise();
    return this;
  }

  public Vec3iCursor turn(Rotation rotation) {
    direction = rotation.rotate(direction);
    return this;
  }

  public Vec3iCursor stepLeft() {
    this.move(direction.getCounterClockWise());
    return this;
  }

  public Vec3iCursor stepRight() {
    this.move(direction.getClockWise());
    return this;
  }

  public Vec3iCursor forward() {
    this.move(direction);
    return this;
  }

  public Vec3iCursor back() {
    this.move(direction.getOpposite());
    return this;
  }

  public Vec3iCursor above() {
    this.move(0, 1, 0);
    return this;
  }

  public Vec3iCursor below() {
    this.move(0, -1, 0);
    return this;
  }

  public Rotation getRotation() {
    return switch (direction) {
      case SOUTH -> Rotation.CLOCKWISE_180;
      case WEST -> Rotation.COUNTERCLOCKWISE_90;
      case EAST -> Rotation.CLOCKWISE_90;
      default -> Rotation.NONE;
    };
  }
}

package com.github.mim1q.minecells.structure.grid.generator;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.structure.grid.GridPiecesGenerator;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;

public class PromenadeWallGenerator extends GridPiecesGenerator.RoomGridGenerator {
  public static final ResourceLocation TOP = MineCells.createId("promenade/border_wall/top");
  public static final ResourceLocation MIDDLE = MineCells.createId("promenade/border_wall/middle");
  public static final ResourceLocation BOTTOM = MineCells.createId("promenade/border_wall/bottom");
  public static final ResourceLocation UNDERGROUND = MineCells.createId("promenade/border_wall/underground");

  private final boolean zAxis;

  public PromenadeWallGenerator(boolean zAxis) {
    this.zAxis = zAxis;
  }

  @Override
  public int getVersion() {
    return 1;
  }

  @Override
  protected void addRooms(RandomSource random) {
    var rotation = zAxis ? Rotation.CLOCKWISE_90 : Rotation.NONE;
    var offset = zAxis ? new Vec3i(-7, -4, 0) : new Vec3i(0, -4, -7);
    for (int i = -7; i <= 8; i++) {
      var x = zAxis ? 0 : i;
      var z = zAxis ? i : 0;
      var pos = new Vec3i(x, (zAxis ? 3 : 8), z);
      this.addColumn(pos, rotation, offset);
    }
  }

  private void addColumn(Vec3i pos, Rotation rotation, Vec3i blockOffset) {
    for (int i = 0; i < 3; ++i) {
      this.addRoom(pos.below(i), rotation, UNDERGROUND, blockOffset);
    }
    this.addRoom(pos, rotation, BOTTOM, blockOffset);
    for (int i = 1; i < 7; ++i) {
      this.addRoom(pos.above(i), rotation, MIDDLE, blockOffset);
    }
    this.addRoom(pos.above(7), rotation, TOP, blockOffset);
  }
}

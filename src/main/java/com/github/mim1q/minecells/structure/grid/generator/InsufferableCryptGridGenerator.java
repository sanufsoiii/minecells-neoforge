package com.github.mim1q.minecells.structure.grid.generator;

import com.github.mim1q.minecells.structure.grid.SpecialPointIds;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;

public class InsufferableCryptGridGenerator extends MultipartGridGenerator {
  public InsufferableCryptGridGenerator(int xPart, int zPart) {
    super(xPart, zPart);
  }

  @Override protected void addRooms(RandomSource random) {
    addRoom(room(new Vec3i(32, 2, 32), EMPTY)
      .specialPoint(SpecialPointIds.ENTRANCE, new Vec3i(6, 9, 1), Rotation.NONE));
  }

  @Override public int getVersion() {
    return 1;
  }
}

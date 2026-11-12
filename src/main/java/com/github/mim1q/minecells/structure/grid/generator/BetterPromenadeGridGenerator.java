package com.github.mim1q.minecells.structure.grid.generator;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.structure.grid.SpecialPointIds;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.block.Rotation;

public class BetterPromenadeGridGenerator extends MultipartGridGenerator {
  // Paths
  private static final ResourceLocation PATH_STRAIGHT = pool("path/straight");
  private static final ResourceLocation PATH_TURN = pool("path/turn");
  private static final ResourceLocation PATH_CROSSROADS = pool("path/crossroads");
  private static final ResourceLocation PATH_BUILDING = pool("path/building");
  private static final ResourceLocation PATH_HALF = pool("path/half");

  // Buildings
  private static final ResourceLocation BUILDING_OVERGROUND = pool("overground");
  private static final ResourceLocation BUILDING_OVERGROUND_END = pool("overground_end");
  private static final ResourceLocation BUILDING_OVERGROUND_BASE = pool("overground_base");
  private static final ResourceLocation BUILDING_OVERGROUND_ELEVATOR = pool("overground_elevator");
  private static final ResourceLocation BUILDING_UNDERGROUND = pool("underground");
  private static final ResourceLocation BUILDING_UNDERGROUND_END = pool("underground_end");

  // Special buildings
  private static final ResourceLocation VINE_RUNE = pool("special/vine_rune");
  private static final ResourceLocation SPAWN = pool("spawn");
  private static final ResourceLocation SPAWN_STAIRS = pool("stairs/spawn");
  private static final ResourceLocation END_STAIRS = pool("stairs/end");
  private static final ResourceLocation END_BOTTOM = pool("end/bottom");
  private static final ResourceLocation END_TOP = pool("end/top");

  // Posts
  private static final ResourceLocation CROSSROADS_POST = pool("path/crossroads_post");
  private static final ResourceLocation VINE_RUNE_POST = pool("path/post/vine_rune");
  private static final ResourceLocation BEFORE_CROSSROADS_POST = pool("path/post/before_crossroads");
  private static final ResourceLocation AFTER_CROSSROADS_POST = pool("path/post/after_crossroads");

  public BetterPromenadeGridGenerator(int xPart, int zPart) {
    super(xPart, zPart);
  }

  @Override
  public int getVersion() {
    return 1;
  }

  @Override
  protected void addRooms(RandomSource random) {
    addRoom(room(32, 4, 31, SPAWN)
      .offset(0, -2, 0)
      .specialPoint(SpecialPointIds.ENTRANCE, new Vec3i(14, 13, 5), Rotation.CLOCKWISE_90)
      .rotation(Rotation.CLOCKWISE_180)
    );
    addRoom(room(32, 4, 32, SPAWN_STAIRS)
      .offset(0, -2, 0)
      .rotation(Rotation.CLOCKWISE_180)
    );
    addRoom(room(32, 0, 32, PATH_HALF)
      .terrainFit()
      .rotation(Rotation.CLOCKWISE_180)
    );

    // Main road
    final var mainRoad = addPath(new Vec3i(32, 0, 33), Rotation.NONE, 22, random, 3, BEFORE_CROSSROADS_POST, AFTER_CROSSROADS_POST);
    final var mainRoadEnd = mainRoad.getA();
    final var mainRoadSkipped = mainRoad.getB();
    // Crossroads
    addRoom(room(mainRoadSkipped, PATH_CROSSROADS));
    addRoom(room(mainRoadSkipped, CROSSROADS_POST).terrainFit().terrainFitOffset(5, 0, 6));
    // Side road
    final var sideRoad = addPath(mainRoadSkipped.offset(1, 0, 0), Rotation.COUNTERCLOCKWISE_90, 9, random, -1, VINE_RUNE_POST, VINE_RUNE_POST);
    final var sideRoadEnd = sideRoad.getA();
    // End
    addRoom(room(mainRoadEnd.offset(0, 4, 1), END_STAIRS)
      .offset(0, -2, 0)
    );
    addRoom(room(mainRoadEnd.offset(0, 4, 2), END_BOTTOM)
      .offset(0, -2, 0)
    );
    addRoom(room(mainRoadEnd.offset(0, 7, 2), END_TOP)
      .offset(0, -2, 0)
      .specialPoint(SpecialPointIds.EXIT, new Vec3i(4, 36, 12), Rotation.CLOCKWISE_180)
    );
    addRoom(room(mainRoadEnd.offset(0, 0, 1), PATH_HALF).terrainFit());

    addRoom(room(sideRoadEnd, VINE_RUNE).terrainFit().terrainSampleOffset(14, 0, 8).offset(0, -21, 0).rotation(Rotation.CLOCKWISE_90));

    // Additional buildings
    tryPlaceBuildingsBetween(new Vec3i(1, 0, 32), new Vec3i(63, 0, 58), random, 32, Rotation.CLOCKWISE_180);
    tryPlaceBuildingsBetween(new Vec3i(1, 0, 1), new Vec3i(63, 0, 30), random, 48, Rotation.NONE);
  }

  private void addBuilding(Vec3i start, int length, Rotation rotation, RandomSource random) {
    if (length < 1) return;

    var underground = length > 3 && random.nextFloat() < 0.66;

    var direction = rotation.rotate(Direction.SOUTH).getNormal();
    var fitPos = start.offset(direction.multiply(length / 2));
    addRoom(room(start.subtract(direction), BUILDING_OVERGROUND_END).rotation(rotation).terrainFit(fitPos));
    var skipped = underground ? random.nextInt(length - 1) : -1;

    for (var i = 0; i < length; ++i) {
      if (i == skipped) {
        addRoom(room(start.offset(direction.multiply(i)).below(2), BUILDING_OVERGROUND_ELEVATOR).rotation(rotation).terrainFit(fitPos));
        continue;
      }
      var randomRotation = random.nextBoolean() ? rotation : Rotation.CLOCKWISE_180.getRotated(rotation);
      addRoom(room(start.offset(direction.multiply(i)), BUILDING_OVERGROUND).rotation(randomRotation).terrainFit(fitPos));
      addRoom(room(start.offset(direction.multiply(i)).below(), BUILDING_OVERGROUND_BASE).rotation(rotation).terrainFit(fitPos));

      if (underground) {
        if (i == length - 1 && random.nextFloat() < 0.67) {
          addRoom(room(start.offset(direction.multiply(i).below(3)), BUILDING_UNDERGROUND_END).rotation(rotation).terrainFit(fitPos));
        } else {
          addRoom(room(start.offset(direction.multiply(i)).below(2), BUILDING_UNDERGROUND).rotation(rotation).terrainFit(fitPos));
        }
      } else {
        addRoom(room(start.offset(direction.multiply(i)).below(2), BUILDING_OVERGROUND_BASE).rotation(rotation).terrainFit(fitPos));
      }
    }
    addRoom(room(start.offset(direction.multiply(length)), BUILDING_OVERGROUND_END).rotation(Rotation.CLOCKWISE_180.getRotated(rotation)).terrainFit(fitPos));
  }

  private void tryPlaceBuildingsBetween(Vec3i start, Vec3i end, RandomSource random, int count, Rotation excludedRotation) {
    for (int i = 0; i < count; ++i) {
      // 4 attempts per building
      var attempts = 4;
      for (int j = 0; j < attempts; ++j) {
        var x = random.nextInt(end.getX() - start.getX() + 1) + start.getX();
        var z = random.nextInt(end.getZ() - start.getZ() + 1) + start.getZ();
        var pos = new Vec3i(x, start.getY(), z);
        if (tryPlaceBuilding(pos, random, excludedRotation)) {
          break;
        }
      }
    }
  }

  private boolean tryPlaceBuilding(Vec3i start, RandomSource random, Rotation excludedRotation) {
    var rotations = Rotation.getShuffled(random);

    var maxLength = 3 + random.nextInt(6);
    var result = false;

    for (var rotation : rotations) {
      if (rotation == excludedRotation) {
        continue;
      }

      Vec3i pos = new Vec3i(start.getX(), start.getY(), start.getZ());
      var valid = true;
      var direction = rotation.rotate(Direction.SOUTH).getNormal();
      for (int i = -1; i < maxLength + 1; ++i) {
        pos = pos.offset(direction);
        if (isPositionUsed(pos) || pos.getX() <= 0 || pos.getZ() <= 0 || pos.getX() >= 63 || pos.getZ() >= 56) {
          valid = false;
          break;
        }
      }
      if (valid) {
        addBuilding(start.offset(direction), maxLength - 2, rotation, random);
        result = true;
        break;
      }
    }

    return result;
  }

  private Tuple<Vec3i, Vec3i> addPath(
    Vec3i start,
    Rotation rotation,
    int length,
    RandomSource random,
    int skippedTurn,
    ResourceLocation beforeCrossroadsPost,
    ResourceLocation afterCrossroadsPost
  ) {
    var direction = rotation.rotate(Direction.SOUTH).getNormal();
    var sideDirection = rotation.rotate(Direction.EAST).getNormal();
    Vec3i skippedVec = null;
    var pos = start;

    var turns = 0;
    var nextLength = 3 + random.nextInt(2);
    var nextLeft = random.nextBoolean();
    addBuilding(pos.offset(sideDirection).offset(direction.multiply(2)), nextLength - 2, rotation, random);
    addBuilding(pos.subtract(sideDirection).offset(direction.multiply(2)), nextLength - 2, rotation, random);

    for (int i = 0; i < length; ++i) {
      if (nextLength <= 0) {
        if (turns == skippedTurn) {
          skippedVec = pos;
        } else {
          if (nextLeft) {
            // Left turn
            addRoom(room(pos, PATH_TURN).rotation(rotation));
            pos = pos.offset(sideDirection);
            addRoom(room(pos, PATH_TURN).rotation(rotation.getRotated(Rotation.CLOCKWISE_180)));
          } else {
            // Right turn
            addRoom(room(pos, PATH_TURN).rotation(rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
            pos = pos.subtract(sideDirection);
            addRoom(room(pos, PATH_TURN).rotation(rotation.getRotated(Rotation.CLOCKWISE_90)));
          }
        }
        nextLength = Math.min(2 + random.nextInt(3), length - i);

        var leftMultipler = Math.max(nextLeft ? 0 : 1, skippedTurn == turns ? 1 : 0);
        var rightMultipler = Math.max(nextLeft ? 1 : 0, skippedTurn == turns ? 1 : 0);
        addBuilding(pos.offset(sideDirection).offset(direction.multiply(leftMultipler)), nextLength, rotation, random);
        addBuilding(pos.subtract(sideDirection).offset(direction.multiply(rightMultipler)), nextLength, rotation, random);

        turns++;
        nextLeft = random.nextBoolean();
      } else {
        addRoom(room(pos, PATH_STRAIGHT).rotation(rotation));
        if (random.nextFloat() < 0.6) {
          if (random.nextFloat() < 0.33) {
            var offset = direction.multiply(5).offset(sideDirection.multiply(6));
            addRoom(room(pos, turns < (skippedTurn + 1) ? beforeCrossroadsPost : afterCrossroadsPost)
              .terrainFitOffset(offset.getX(), offset.getY(), offset.getZ())
              .rotation(rotation)
            );
          } else {
            addRoom(room(pos, PATH_BUILDING).rotation(rotation).terrainFit());
          }
        }
        nextLength--;
      }

      pos = pos.offset(direction);
    }

    return new Tuple<>(pos.subtract(direction), skippedVec);
  }

  private static ResourceLocation pool(String path) {
    return MineCells.createId("promenade/" + path);
  }
}

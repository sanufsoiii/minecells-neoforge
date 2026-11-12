package com.github.mim1q.minecells.world.densityfunction;

import com.github.mim1q.minecells.util.MathUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;

public record CliffDensityFunction(
  int gridSize,
  boolean zAxis,
  int width,
  int offset,
  int fromY,
  int toY,
  double taperWidth,
  Optional<DensityFunction> offsetNoise
) implements DensityFunction {

  public static final KeyDispatchDataCodec<CliffDensityFunction> CODEC_HOLDER = KeyDispatchDataCodec.of(
    RecordCodecBuilder.mapCodec(instance -> instance.group(
      Codec.INT.optionalFieldOf("grid_size", 1024).forGetter(it -> it.gridSize),
      Codec.BOOL.optionalFieldOf("z_axis", false).forGetter(it -> it.zAxis),
      Codec.INT.fieldOf("width").forGetter(it -> it.width),
      Codec.INT.fieldOf("offset").forGetter(it -> it.offset),
      Codec.INT.fieldOf("from_y").forGetter(it -> it.fromY),
      Codec.INT.fieldOf("to_y").forGetter(it -> it.toY),
      Codec.DOUBLE.fieldOf("taper_width").forGetter(it -> it.taperWidth),
      DensityFunction.DIRECT_CODEC.optionalFieldOf("offset_noise").forGetter(it -> it.offsetNoise)
    ).apply(instance, CliffDensityFunction::new))
  );

  @Override
  public double compute(FunctionContext pos) {
    var coord = (zAxis ? pos.blockZ() : pos.blockX()) - offset;
    var y = pos.blockY();
    var center = MathUtils.getClosestMultiplePosition(new Vec3i(coord, 0, 0), gridSize).getX();
    var dist = Math.abs(coord - center);
    var maxDist = width / 2.0;
    if (dist > maxDist) {
      return 0.0;
    }
    if (offsetNoise.isPresent()) {
      var sample = offsetNoise.get().compute(pos) * 0.8;
      dist += (int) (taperWidth * sample);
    }
    if (y <= fromY || y >= toY) {
      return 1.0;
    }
    var heightFraction = (y - fromY) / (double) (toY - fromY);
    heightFraction = 2.0 * (heightFraction - 0.5);
    heightFraction = 1.0 - Math.abs(heightFraction);

    if (heightFraction > 0.5) {
      heightFraction = 1.0;
    } else {
      heightFraction = 2.0 * heightFraction;
    }

    var distanceToEdge = maxDist - dist;
    var randomOffset = 1.0;
    var maxDistanceToEdge = taperWidth * heightFraction * randomOffset;

    return MathUtils.easeInQuad(0f, 1f, (float) Mth.clamp((distanceToEdge / maxDistanceToEdge) * randomOffset, 0.0, 1.0));
  }

  @Override
  public void fillArray(double[] densities, ContextProvider applier) {
    applier.fillAllDirectly(densities, this);
  }

  @Override
  public DensityFunction mapAll(Visitor visitor) {
    var offsetNoise = this.offsetNoise.map(it -> it.mapAll(visitor));
    return visitor.apply(new CliffDensityFunction(
      gridSize,
      zAxis,
      width,
      offset,
      fromY,
      toY,
      taperWidth,
      offsetNoise
    ));
  }

  @Override
  public double minValue() {
    return 0.0;
  }

  @Override
  public double maxValue() {
    return 1.0;
  }

  @Override
  public KeyDispatchDataCodec<? extends DensityFunction> codec() {
    return CODEC_HOLDER;
  }
}

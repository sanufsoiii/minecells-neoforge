package com.github.mim1q.minecells.particle.colored;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class ColoredParticleType extends ParticleType<ColoredParticleEffect> {
  protected ColoredParticleType() {
    super(true);
  }

  @Override
  public MapCodec<ColoredParticleEffect> codec() {
    return ColoredParticleEffect.createCodec(this);
  }

  @Override
  public StreamCodec<? super RegistryFriendlyByteBuf, ColoredParticleEffect> streamCodec() {
    return ColoredParticleEffect.createPacketCodec(this);
  }

  public static ColoredParticleType create() {
    return new ColoredParticleType();
  }

  public ParticleOptions get(int color) {
    return new ColoredParticleEffect(this, color);
  }
}

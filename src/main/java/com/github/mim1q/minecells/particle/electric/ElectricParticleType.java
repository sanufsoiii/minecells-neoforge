package com.github.mim1q.minecells.particle.electric;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;

public class ElectricParticleType extends ParticleType<ElectricParticleEffect> {
  protected ElectricParticleType(boolean alwaysShow) {
    super(alwaysShow);
  }

  public ElectricParticleEffect get(Vec3 direction, int length, int color, float size) {
    return new ElectricParticleEffect(direction, length, color, size, true);
  }

  public static ElectricParticleType create() {
    return new ElectricParticleType(true);
  }

  @Override
  public MapCodec<ElectricParticleEffect> codec() {
    return ElectricParticleEffect.CODEC;
  }

  @Override
  public StreamCodec<? super RegistryFriendlyByteBuf, ElectricParticleEffect> streamCodec() {
    return ElectricParticleEffect.PACKET_CODEC;
  }
}

package com.github.mim1q.minecells.particle.electric;

import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;

public record ElectricParticleEffect(
  Vec3 direction,
  int length,
  int color,
  float size,
  boolean isMainBranch
) implements ParticleOptions {
  public static final MapCodec<ElectricParticleEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
    Vec3.CODEC.fieldOf("direction").forGetter(ElectricParticleEffect::direction),
    Codec.INT.fieldOf("length").forGetter(ElectricParticleEffect::length),
    Codec.INT.fieldOf("color").forGetter(ElectricParticleEffect::color),
    Codec.FLOAT.fieldOf("size").forGetter(ElectricParticleEffect::size),
    Codec.BOOL.fieldOf("isMainBranch").forGetter(ElectricParticleEffect::isMainBranch)
  ).apply(instance, ElectricParticleEffect::new));

  public static final StreamCodec<RegistryFriendlyByteBuf, ElectricParticleEffect> PACKET_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

  @Override
  public ParticleType<?> getType() {
    return MineCellsParticles.ELECTRICITY;
  }
}

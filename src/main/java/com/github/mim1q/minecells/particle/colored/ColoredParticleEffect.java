package com.github.mim1q.minecells.particle.colored;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ColoredParticleEffect(ParticleType<?> type, int color) implements ParticleOptions {
  public static MapCodec<ColoredParticleEffect> createCodec(ParticleType<ColoredParticleEffect> type) {
    return RecordCodecBuilder.mapCodec(instance -> instance.group(
      Codec.INT.fieldOf("color").forGetter(ColoredParticleEffect::getColor)
    ).apply(instance, color -> new ColoredParticleEffect(type, color)));
//    return Codec.INT.xmap(
//      (color) -> new ColoredParticleEffect(type, color),
//      (effect) -> effect.color
//    );
  }

  public static StreamCodec<RegistryFriendlyByteBuf, ColoredParticleEffect> createPacketCodec(ParticleType<ColoredParticleEffect> type) {
    return ByteBufCodecs.fromCodecWithRegistries(createCodec(type).codec());
  }

  @Override
  public ParticleType<?> getType() {
    return this.type;
  }

  public int getColor() {
    return this.color;
  }
}
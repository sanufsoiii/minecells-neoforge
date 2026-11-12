package com.github.mim1q.minecells.particle.colored;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import org.jetbrains.annotations.Nullable;

public abstract class ColoredParticle extends TextureSheetParticle {
  protected final int color;

  public ColoredParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, int color) {
    super(world, x, y, z, velocityX, velocityY, velocityZ);
    this.color = color;
    int r = color >> 16;
    int g = color >> 8 & 0xFF;
    int b = color & 0xFF;
    this.rCol = r / 255.0F;
    this.gCol = g / 255.0F;
    this.bCol = b / 255.0F;
  }

  @FunctionalInterface
  public interface ColoredParticleConstructor {
    ColoredParticle create(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, int color);
  }

  public static ParticleFactoryRegistry.PendingParticleFactory<ColoredParticleEffect> createFactory(ColoredParticleConstructor constructor) {
    return (spriteProvider) -> new Factory(spriteProvider, constructor);
  }

  public static class Factory implements ParticleProvider<ColoredParticleEffect> {
    private final SpriteSet spriteProvider;
    private final ColoredParticleConstructor constructor;

    public Factory(SpriteSet spriteProvider, ColoredParticleConstructor constructor) {
      this.spriteProvider = spriteProvider;
      this.constructor = constructor;
    }

    @Nullable
    @Override
    public Particle createParticle(ColoredParticleEffect parameters, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
      ColoredParticle particle = this.constructor.create(world, x, y, z, velocityX, velocityY, velocityZ, parameters.getColor());
      particle.setSpriteFromAge(this.spriteProvider);
      return particle;
    }
  }
}

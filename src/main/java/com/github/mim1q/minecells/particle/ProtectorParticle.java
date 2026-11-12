package com.github.mim1q.minecells.particle;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.profiling.jfr.Environment;

import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

public class ProtectorParticle extends TextureSheetParticle {

  protected final float maxSize;

  protected ProtectorParticle(ClientLevel clientWorld, double d, double e, double f) {
    super(clientWorld, d, e, f);
    //this.setVelocity(0.0D, 0.0D, 0.0D);
    this.setLifetime(clientWorld.random.nextIntBetweenInclusive(10, 30));
    this.roll = clientWorld.random.nextFloat() * Mth.PI * 2.0F;
    this.oRoll = this.roll;
    this.maxSize = this.getLifetime() * 0.05F;
  }

  @Override
  public void tick() {
    super.tick();
    this.setAlpha(1.0F - ((float) this.age / this.getLifetime()));
  }

  @Override
  public float getQuadSize(float tickDelta) {
    return this.maxSize * (((float) this.age + tickDelta) / this.getLifetime());
  }

  @Override
  public ParticleRenderType getRenderType() {
    return ParticleUtils.getTranslucentParticleType();
  }


  public static class Factory implements ParticleProvider<SimpleParticleType> {
    private final SpriteSet spriteProvider;

    public Factory(SpriteSet spriteProvider) {
      this.spriteProvider = spriteProvider;
    }

    public Particle createParticle(SimpleParticleType SimpleParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i) {
      ProtectorParticle protectorParticle = new ProtectorParticle(clientWorld, d, e, f);
      protectorParticle.setParticleSpeed(g, h, i);
      protectorParticle.pickSprite(this.spriteProvider);
      return protectorParticle;
    }
  }
}

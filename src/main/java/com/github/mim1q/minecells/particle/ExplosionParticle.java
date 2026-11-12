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

public class ExplosionParticle extends TextureSheetParticle {

  private final float targetRadius;
  private float currentRadius;

  protected ExplosionParticle(ClientLevel clientWorld, double x, double y, double z) {
    super(clientWorld, x, y, z, 0.0D, 0.0D, 0.0D);
    this.setParticleSpeed(0.0D, 0.0D, 0.0D);
    this.setLifetime(5);
    this.targetRadius = 2.0F;
    this.currentRadius = 0.0F;
  }

  @Override
  public float getQuadSize(float tickDelta) {
    return this.currentRadius;
  }

  @Override
  protected int getLightColor(float tint) {
    return 0xF000F0;
  }

  @Override
  public void tick() {
    super.tick();
    if (this.age < 3) {
      this.currentRadius = Mth.clampedLerp(0.0F, this.targetRadius, this.age / 2.0F);
    } else {
      this.currentRadius = Mth.clampedLerp(this.targetRadius, 0.0F, (this.age - 2) / 6.0F);
    }
    this.setAlpha(this.currentRadius / this.targetRadius);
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
      ExplosionParticle explosionParticle = new ExplosionParticle(clientWorld, d, e, f);
      explosionParticle.pickSprite(this.spriteProvider);
      return explosionParticle;
    }
  }
}

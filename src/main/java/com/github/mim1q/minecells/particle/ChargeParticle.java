package com.github.mim1q.minecells.particle;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class ChargeParticle extends TextureSheetParticle {

  protected final float maxSize;

  protected ChargeParticle(ClientLevel clientWorld, double d, double e, double f) {
    super(clientWorld, d, e, f);
    this.setLifetime(clientWorld.random.nextIntBetweenInclusive(10, 25));
    this.roll = clientWorld.random.nextFloat() * Mth.PI * 2.0F;
    this.oRoll = this.roll;
    this.maxSize = this.getLifetime() * 0.1F;
    this.setAlpha(0.0F);
  }

  @Override
  public void tick() {
    this.setAlpha(0.1F + ((float) this.age * 3.0F) / (float) this.getLifetime());
    super.tick();
  }

  @Override
  public float getQuadSize(float tickDelta) {
    return Math.max(this.maxSize - (this.age + tickDelta) * 0.2F, 0.0F);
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

    @Nullable
    @Override
    public Particle createParticle(SimpleParticleType parameters, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
      ChargeParticle chargeParticle = new ChargeParticle(world, x, y, z);
      chargeParticle.pickSprite(spriteProvider);
      return chargeParticle;
    }
  }
}

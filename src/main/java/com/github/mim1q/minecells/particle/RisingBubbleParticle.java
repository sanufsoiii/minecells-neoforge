package com.github.mim1q.minecells.particle;

import com.github.mim1q.minecells.particle.colored.ColoredParticle;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;

public class RisingBubbleParticle extends ColoredParticle {
  public RisingBubbleParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, int color) {
    super(world, x, y, z, velocityX, velocityY, velocityZ, color);
    this.yd = velocityY;
    this.friction = 1f;
    lifetime = 60 + random.nextInt(40);
    setAlpha(0.2f + random.nextFloat() * 0.5f);
  }

  @Override
  public void tick() {
    this.xo = this.x;
    this.yo = this.y;
    this.zo = this.z;

    if (this.age++ >= this.lifetime || this.yd <= 0.008D) {
      this.remove();
      var count = random.nextInt(3) + 1;
      for (int i = 0; i < count; i++) {
        level.addParticle(
          MineCellsParticles.SMALL_DROP.get(this.color),
          x, y, z, (random.nextDouble() - 0.5) * 0.3, 0.1D, (random.nextDouble() - 0.5) * 0.3
        );
      }
    } else {
      this.y += this.yd;
      this.yd -= 0.001D;
    }
  }

  @Override
  public ParticleRenderType getRenderType() {
    return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
  }
}

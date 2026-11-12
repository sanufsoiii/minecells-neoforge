package com.github.mim1q.minecells.util;

import com.github.mim1q.minecells.MineCellsClient;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ParticleUtils {

  public static void addParticle(Level world, ParticleOptions particle, Vec3 pos, Vec3 vel) {
    world.addParticle(particle, pos.x, pos.y, pos.z, vel.x, vel.y, vel.z);
  }

  public static void addAura(Level world, Vec3 position, ParticleOptions particle, int amount, double radius, double speed) {
    for (int i = 0; i < amount; i++) {
      Vec3 offset = new Vec3(
        world.random.nextDouble() * 2.0d - 1.0d,
        world.random.nextDouble() * 2.0d - 1.0d,
        world.random.nextDouble() * 2.0d - 1.0d
      ).normalize();
      Vec3 velocity = offset.scale(speed);
      offset = offset.scale(radius);
      addParticle(
        world,
        particle,
        position.add(offset),
        velocity
      );
    }
  }

  public static void addInBox(Level world, ParticleOptions effect, AABB box, int amount, Vec3 velScale) {
    for (int i = 0; i < amount; i++) {
      double x = box.minX + world.random.nextDouble() * (box.maxX - box.minX);
      double y = box.minY + world.random.nextDouble() * (box.maxY - box.minY);
      double z = box.minZ + world.random.nextDouble() * (box.maxZ - box.minZ);

      Vec3 pos = new Vec3(x, y, z);
      Vec3 vel = (box.getCenter().subtract(pos).normalize()).multiply(velScale);

      addParticle(world, effect, new Vec3(x, y, z), vel);
    }
  }

  public static ParticleRenderType getTranslucentParticleType() {
    return MineCellsClient.CLIENT_CONFIG.rendering().opaqueParticles
      ? ParticleRenderType.PARTICLE_SHEET_OPAQUE
      : ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
  }
}

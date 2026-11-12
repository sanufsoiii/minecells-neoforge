package com.github.mim1q.minecells.world;

import com.github.mim1q.minecells.network.ServerPacketHandler;
import com.github.mim1q.minecells.network.s2c.ExplosionS2CPacket;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import dev.mim1q.gimm1q.screenshake.ScreenShakeUtils;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MineCellsExplosion {
  public static void explode(
    ServerLevel world,
    Entity grenade,
    LivingEntity causingEntity,
    Vec3 position,
    float power,
    float radius
  ) {
    explode(
      world, grenade, causingEntity, position, power, radius,
      entity -> entity instanceof Player || entity instanceof TamableAnimal
    );
  }

  public static void explode(
    ServerLevel world,
    Entity grenade,
    LivingEntity causingEntity,
    Vec3 position,
    float power,
    float radius,
    Predicate<Entity> damagePredicate
  ) {
    world.playSound(null, BlockPos.containing(position), MineCellsSounds.EXPLOSION, SoundSource.HOSTILE, 1.0f, 1.0f);
    damageEntities(world, grenade, causingEntity, position, power, radius, damagePredicate);

    ScreenShakeUtils.shakeAround(
      world,
      position,
      1.0f,
      20,
      radius,
      radius * 3f,
      "minecells:explosion"
    );

    ServerPacketHandler.CHANNEL.serverHandle(world, BlockPos.containing(position)).send(new ExplosionS2CPacket(position, radius));
  }

  protected static void damageEntities(
    ServerLevel world,
    Entity grenade,
    LivingEntity attacker,
    Vec3 pos,
    float power,
    float radius,
    Predicate<Entity> damagePredicate
  ) {
    AABB box = new AABB(
      pos.x - radius,
      pos.y - radius,
      pos.z - radius,
      pos.x + radius,
      pos.y + radius,
      pos.z + radius
    );
    List<LivingEntity> entities = world.getEntitiesOfClass(LivingEntity.class, box, damagePredicate);
    for (LivingEntity entity : entities) {
      float distance = Mth.sqrt((float) entity.distanceToSqr(pos));
      if (distance <= radius) {
        float damage = power * getDamagePercentage(distance, radius);
        entity.hurt(world.damageSources().explosion(grenade, attacker), damage);
      }
    }
  }

  // Damage is constant for the first half of the radius, then linearly decreases to 0
  protected static float getDamagePercentage(float distance, float radius) {
    float minRadius = radius * 0.5f;
    if (distance <= minRadius) {
      return 1.0f;
    } else {
      return 1.0f - (distance - minRadius) / (radius - minRadius);
    }
  }
}

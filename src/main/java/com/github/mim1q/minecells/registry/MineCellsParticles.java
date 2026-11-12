package com.github.mim1q.minecells.registry;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.particle.*;
import com.github.mim1q.minecells.particle.colored.ColoredParticle;
import com.github.mim1q.minecells.particle.colored.ColoredParticleType;
import com.github.mim1q.minecells.particle.electric.ElectricParticle;
import com.github.mim1q.minecells.particle.electric.ElectricParticleType;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public class MineCellsParticles {

  public static final SimpleParticleType AURA = new SimpleParticleType(false);
  public static final SimpleParticleType EXPLOSION = new SimpleParticleType(false);
  public static final SimpleParticleType PROTECTOR = new SimpleParticleType(false);
  public static final SimpleParticleType CHARGE = new SimpleParticleType(false);
  public static final SimpleParticleType FLY = new SimpleParticleType(false);
  public static final ColoredParticleType SPECKLE = ColoredParticleType.create();
  public static final ColoredParticleType FALLING_LEAF = ColoredParticleType.create();
  public static final ElectricParticleType ELECTRICITY = ElectricParticleType.create();
  public static final ColoredParticleType DROP = ColoredParticleType.create();
  public static final ColoredParticleType SMALL_DROP = ColoredParticleType.create();
  public static final ColoredParticleType RISING_BUBBLE = ColoredParticleType.create();

  public static void init() {
    Registry.register(BuiltInRegistries.PARTICLE_TYPE, MineCells.createId("aura"), AURA);
    Registry.register(BuiltInRegistries.PARTICLE_TYPE, MineCells.createId("explosion"), EXPLOSION);
    Registry.register(BuiltInRegistries.PARTICLE_TYPE, MineCells.createId("protector"), PROTECTOR);
    Registry.register(BuiltInRegistries.PARTICLE_TYPE, MineCells.createId("charge"), CHARGE);
    Registry.register(BuiltInRegistries.PARTICLE_TYPE, MineCells.createId("fly"), FLY);
    Registry.register(BuiltInRegistries.PARTICLE_TYPE, MineCells.createId("speckle"), SPECKLE);
    Registry.register(BuiltInRegistries.PARTICLE_TYPE, MineCells.createId("falling_leaf"), FALLING_LEAF);
    Registry.register(BuiltInRegistries.PARTICLE_TYPE, MineCells.createId("electricity"), ELECTRICITY);
    Registry.register(BuiltInRegistries.PARTICLE_TYPE, MineCells.createId("drop"), DROP);
    Registry.register(BuiltInRegistries.PARTICLE_TYPE, MineCells.createId("small_drop"), SMALL_DROP);
    Registry.register(BuiltInRegistries.PARTICLE_TYPE, MineCells.createId("rising_bubble"), RISING_BUBBLE);
  }

  public static void initClient(RegisterParticleProvidersEvent event) {
    event.registerSpriteSet(AURA, FlameParticle.Provider::new);
    event.registerSpriteSet(EXPLOSION, ExplosionParticle.Factory::new);
    event.registerSpriteSet(PROTECTOR, ProtectorParticle.Factory::new);
    event.registerSpriteSet(CHARGE, ChargeParticle.Factory::new);
    event.registerSpriteSet(FLY, FlyParticle.Factory::new);
    event.registerSpriteSet(SPECKLE, ColoredParticle.createFactory(SpeckleParticle::new));
    event.registerSpriteSet(FALLING_LEAF, ColoredParticle.createFactory(FallingLeafParticle::new));
    event.registerSpriteSet(ELECTRICITY, ElectricParticle.Factory::new);
    event.registerSpriteSet(DROP, ColoredParticle.createFactory(DropParticle::new));
    event.registerSpriteSet(SMALL_DROP, ColoredParticle.createFactory(SmallDropParticle::new));
    event.registerSpriteSet(RISING_BUBBLE, ColoredParticle.createFactory(RisingBubbleParticle::new));
  }
}

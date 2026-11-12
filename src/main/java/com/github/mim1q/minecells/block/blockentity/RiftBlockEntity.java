package com.github.mim1q.minecells.block.blockentity;

import com.github.mim1q.minecells.registry.MineCellsBlockEntities;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import static com.github.mim1q.minecells.util.MathUtils.radians;


public class RiftBlockEntity extends MineCellsBlockEntity {
  public RiftBlockEntity(BlockPos pos, BlockState state) {
    super(MineCellsBlockEntities.RIFT, pos, state);
  }

  public float getRotation(float deltaTime) {
    if (getLevel() == null) return 0.0f;
    return (getLevel().getGameTime() + deltaTime) * 0.5f;
  }

  private void tick(Level world, BlockPos pos, BlockState state) {
    if (!world.isClientSide) return;

    var center = Vec3.atBottomCenterOf(pos).add(0.0, 0.5, 0.0);
    var theta = world.getGameTime() * 0.1f;

    for (int i = 0; i < 2; ++i) {
      var xzPos = Math.cos(theta) * 0.51;
      var particlePos = new Vec3(
        xzPos * Math.cos(radians(getRotation(0))),
        Math.sin(theta) * 1.02,
        xzPos * -Math.sin(radians(getRotation(0)))
      );
      ParticleUtils.addParticle(
         world,
        MineCellsParticles.SPECKLE.get(0x33DDFF),
        center.add(particlePos),
        particlePos.normalize().scale(world.getRandom().nextFloat() * 0.01)
      );
      theta += Mth.PI;
    }
  }

  public static void tick(Level world, BlockPos pos, BlockState state, RiftBlockEntity blockEntity) {
    blockEntity.tick(world, pos, state);
  }
}

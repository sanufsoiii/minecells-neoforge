package com.github.mim1q.minecells.block;

import com.github.mim1q.minecells.entity.MineCellsEntity;
import com.github.mim1q.minecells.network.ServerPacketHandler;
import com.github.mim1q.minecells.network.s2c.ShockwaveClientEventS2CPacket;
import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public abstract class ShockwaveBlock extends Block {
  public ShockwaveBlock(Properties settings) {
    super(settings);
  }

  @Override
  @SuppressWarnings("deprecation")
  public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
    super.tick(state, world, pos, random);
    ServerPacketHandler.CHANNEL.serverHandle(world, pos).send(new ShockwaveClientEventS2CPacket(this, pos, false));
    world.destroyBlock(pos, false);
  }

  @Override
  @SuppressWarnings("deprecation")
  public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
    var downState = world.getBlockState(pos.below());
    var posState = world.getBlockState(pos);
    return posState.canBeReplaced()
      && posState.getFluidState().isEmpty()
      && (
      downState.isFaceSturdy(world, pos.below(), Direction.UP, SupportType.CENTER)
        || downState.isCollisionShapeFullBlock(world, pos.below())
        || downState.is(BlockTags.STAIRS)
    );
  }

  public abstract void onClientStartShockwave(Level world, BlockPos pos);

  public abstract void onClientEndShockwave(Level world, BlockPos pos);

  public static class ShockwaveFlame extends ShockwaveBlock {
    private final boolean playerPlaced;

    public ShockwaveFlame(Properties settings, boolean playerPlaced) {
      super(settings);
      this.playerPlaced = playerPlaced;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
      super.entityInside(state, world, pos, entity);
      var canApply = playerPlaced || !(entity instanceof MineCellsEntity);
      var fireImmune = entity.fireImmune() || (entity instanceof LivingEntity living && living.hasEffect(MobEffects.FIRE_RESISTANCE));
      if (canApply && !fireImmune && new AABB(pos).move(0.0, -0.75, 0.0).intersects(entity.getBoundingBox())) {
        entity.igniteForSeconds(4);
      }
    }

    @Override
    public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
      super.tick(state, world, pos, random);
      if (random.nextFloat() < 0.1F && world.getBlockState(pos.below()).ignitedByLava()) {
        world.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState());
      }
    }

    @Override
    public void onClientStartShockwave(Level world, BlockPos pos) {
      world.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.15f, 0.6f + world.getRandom().nextFloat() * 0.4F, true);
      ParticleUtils.addAura(
        world,
        Vec3.atBottomCenterOf(pos),
        ParticleTypes.FLAME,
        2,
        1.0,
        0.02
      );
      for (int i = 0; i < 2; i++) {
        world.addParticle(
          ParticleTypes.FLAME,
          pos.getX() + world.getRandom().nextFloat(),
          pos.getY() + world.getRandom().nextFloat(),
          pos.getZ() + world.getRandom().nextFloat(),
          0.0,
          0.1 + world.getRandom().nextFloat() * 0.2,
          0.0
        );
      }
    }

    @Override
    public void onClientEndShockwave(Level world, BlockPos pos) {
      world.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.1f, 0.6f + world.getRandom().nextFloat() * 0.4F, true);
      ParticleUtils.addAura(
        world,
        Vec3.atBottomCenterOf(pos),
        ParticleTypes.FLAME,
        2,
        0.7,
        0.05
      );
      ParticleUtils.addAura(
        world,
        Vec3.atBottomCenterOf(pos),
        ParticleTypes.SMOKE,
        3,
        0.75,
        0.02
      );
    }
  }
}

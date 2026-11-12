package com.github.mim1q.minecells.entity.nonliving;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import static net.minecraft.world.phys.HitResult.Type.BLOCK;
import static net.minecraft.world.phys.HitResult.Type.ENTITY;

public class SimpleProjectileEntity extends Entity {
  private UUID ownerUuid;

  public SimpleProjectileEntity(EntityType<?> type, Level world) {
    super(type, world);
    this.ownerUuid = null;
  }

  public SimpleProjectileEntity(EntityType<?> type, Level world, LivingEntity owner) {
    super(type, world);
    this.ownerUuid = owner.getUUID();
  }

  @Override
  public void tick() {
    super.tick();

    var nextPos = position().add(this.getDeltaMovement());
    if (!level().isClientSide()) {
      // Check for entity collision
      var entityColision = ProjectileUtil.getEntityHitResult(
        level(),
        this,
        position(),
        nextPos,
        getBoundingBox().expandTowards(getDeltaMovement()).inflate(1.0),
        it -> it.getUUID() != ownerUuid && it instanceof LivingEntity
      );
      if (entityColision != null && entityColision.getType() == ENTITY) {
        onHitEntity((LivingEntity) entityColision.getEntity());
      }
      // Check for block collision
      var blockCollision = level().clip(new ClipContext(
        position(),
        nextPos,
        Block.COLLIDER,
        Fluid.NONE,
        this
      ));
      if (blockCollision != null && blockCollision.getType() == BLOCK) {
        var blockPos = blockCollision.getBlockPos();
        onHitBlock(blockCollision.getLocation(), blockPos, level().getBlockState(blockPos), blockCollision.getDirection());
      }

      if (this.tickCount >= 20 * 60) discard();
    }

    this.setPos(nextPos);
  }

  public void onHitEntity(LivingEntity target) {
    var owner = ((ServerLevel)level()).getEntity(ownerUuid);
    target.hurt(level().damageSources().mobProjectile(this, (LivingEntity) owner), getDamage());
    discard();
  }

  public void onHitBlock(Vec3 pos, BlockPos blockPos, BlockState state, Direction side) {
    discard();
  }

  public float getDamage() {
    return 3.0f;
  }

  @Override
  public void setDeltaMovement(Vec3 velocity) {
    super.setDeltaMovement(velocity);

    double e = this.getDeltaMovement().x;
    double f = this.getDeltaMovement().y;
    double g = this.getDeltaMovement().z;
    double l = this.getDeltaMovement().horizontalDistance();
    this.setYRot((float) (-Mth.atan2(e, g) * Mth.RAD_TO_DEG));
    this.setXRot((float) (-Mth.atan2(f, l) * Mth.RAD_TO_DEG));

    this.yRotO = this.getYRot();
    this.xRotO = this.getXRot();
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {

  }

  @Override
  protected void readAdditionalSaveData(CompoundTag nbt) {
    this.ownerUuid = nbt.getUUID("owner");
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag nbt) {
    nbt.putUUID("owner", ownerUuid);
  }
}

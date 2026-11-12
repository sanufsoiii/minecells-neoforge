package com.github.mim1q.minecells.entity.nonliving.projectile;

import com.github.mim1q.minecells.world.MineCellsExplosion;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class GrenadeEntity extends Projectile {
  private Vec3 shootVector;
  private boolean shouldResetVelocity = false;
  private static final EntityDataAccessor<Integer> FUSE = SynchedEntityData.defineId(GrenadeEntity.class, EntityDataSerializers.INT);
  protected float damage = 10.0F;
  protected float radius = 6.0F;

  public GrenadeEntity(EntityType<? extends GrenadeEntity> type, Level world) {
    super(type, world);
  }

  public void shoot(Vec3 v) {
    this.shouldResetVelocity = true;
    this.shootVector = v;
  }

  public int getMaxFuse() {
    return 10 + this.random.nextInt(5);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    builder.define(FUSE, this.getMaxFuse());
  }

  protected MovementEmission getMovementEmission() {
    return MovementEmission.NONE;
  }

  @Override
  public void tick() {
    if (this.shouldResetVelocity) {
      this.shouldResetVelocity = false;
      this.setDeltaMovement(shootVector);
    }

    int fuse = this.getFuse() - 1;
    if (this.onGround()) {
      this.setDeltaMovement(this.getDeltaMovement().multiply(0.7D, 0.0D, 0.7D));
      this.setFuse(fuse);
    }
    if (!level().isClientSide) {
      if (fuse <= 0) {
        this.explode();
        this.discard();
      }
      this.push(0.0D, -0.04D, 0.0D);
    }
    this.move(MoverType.SELF, this.getDeltaMovement());
  }

  public void explode() {
    MineCellsExplosion.explode(
      (ServerLevel) level(),
      this,
      (LivingEntity) this.getOwner(),
      this.position(),
      this.damage,
      this.radius
    );
  }

  public int getFuse() {
    return this.entityData.get(FUSE);
  }

  public void setFuse(int fuse) {
    this.entityData.set(FUSE, fuse);
  }

  @Override
  public void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    this.setFuse(nbt.getInt("fuse"));
  }

  @Override
  public void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    nbt.putInt("fuse", this.getFuse());
  }
}

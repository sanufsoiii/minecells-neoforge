package com.github.mim1q.minecells.entity.nonliving;

import com.github.mim1q.minecells.item.weapon.TentacleItem;
import com.github.mim1q.minecells.registry.MineCellsEntities;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorContext;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorParameter;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class TentacleWeaponEntity extends Entity {
  private Vec3 startingPos;
  private Player owner;
  private boolean pulling = false;
  private ItemStack stack = ItemStack.EMPTY;

  private static final EntityDataAccessor<Boolean> RETRACTING = SynchedEntityData.defineId(TentacleWeaponEntity.class, EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Vector3f> TARGET_POS = SynchedEntityData.defineId(TentacleWeaponEntity.class, EntityDataSerializers.VECTOR3);

  private final AnimationProperty length = new AnimationProperty(0.0F, MathUtils::easeOutQuad);

  public TentacleWeaponEntity(EntityType<TentacleWeaponEntity> type, Level world) {
    super(type, world);
    this.noCulling = true;
  }

  public static TentacleWeaponEntity create(Level world, Player owner, Vec3 targetPos, ItemStack stack) {
    TentacleWeaponEntity entity = MineCellsEntities.TENTACLE_WEAPON.create(world);
    if (entity == null) {
      return null;
    }
    entity.owner = owner;
    entity.setPosRaw(owner.getX(), owner.getY() + 1.5D, owner.getZ());
    entity.setTargetPos(targetPos);
    entity.startingPos = entity.position();
    entity.stack = stack.copy();

    entity.startRiding(owner, true);

    return entity;
  }

  @Override
  public void tick() {
    super.tick();
    if (this.isRetracting()) {
      this.length.setupTransitionTo(0.0F, 10.0F);
    } else {
      this.length.setupTransitionTo(1.0F, 10.0F);
    }

    if (level().isClientSide) {
      this.tickClient();
    } else {
      this.tickServer();
    }
  }

  public void tickClient() {
  }

  public void tickServer() {
    if (this.owner == null || !this.isPassenger()) {
      this.discard();
      return;
    }

    if (this.isRetracting()) {
      var length = this.getLength(0.0F);
      if (length >= 0.01F) {
        this.pullOwner();
      }
      this.owner.fallDistance = 0.0F;
      if (length <= 0.01F && this.tickCount > 30) {
        this.discard();
      }
    } else {
      var entitiesHit = level().getEntities(
        this,
        AABB.ofSize(getEndPos(this.getLength(1.0F)), 0.75, 0.75, 0.75),
        entity -> entity != this.owner
      );

      for (var entity : entitiesHit) {
        if (!(entity instanceof LivingEntity)) continue;

        this.playSound(MineCellsSounds.TENTACLE_RELEASE, 0.5F, 1.0F);
        var damage = TentacleItem.ABILITY_DAMAGE_CALCULATOR.calculate(
          ValueCalculatorContext.create()
            .with(ValueCalculatorParameter.HOLDER, this.owner)
            .with(ValueCalculatorParameter.HOLDER_STACK, this.stack)
            .with(ValueCalculatorParameter.TARGET, (LivingEntity) entity)
        );
        entity.hurt(level().damageSources().playerAttack(this.owner), (float) damage);
        this.setRetracting(true);
        this.pulling = true;
        return;
      }

      if (this.getLength(1.0F) >= 0.99F) {
        var targetBlockPos = BlockPos.containing(getTargetPos());
        var state = level().getBlockState(targetBlockPos);
        if (!state.getCollisionShape(level(), targetBlockPos).isEmpty()) {
          pulling = true;
          this.playSound(MineCellsSounds.TENTACLE_RELEASE, 0.5F, 1.0F);
        }
        this.setRetracting(true);
      }
    }
  }

  private void pullOwner() {
    if (!this.pulling) return;

    var ownerPos = this.owner.position();
    var targetPos = this.getTargetPos().add(
      0.0,
      2.5,
      0.0
    );
    var direction = targetPos.subtract(ownerPos).scale(0.15);
    this.owner.setDeltaMovement(direction);
    this.owner.hurtMarked = true;
  }

  public float getLength(float tickDelta) {
    return this.length.update(this.tickCount + tickDelta);
  }

  public Vec3 getEndPos(float length) {
    return this.getTargetPos().subtract(this.startingPos).scale(length).add(this.startingPos);
  }

  public Vec3 getStartingPos() {
    return this.startingPos;
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    builder.define(RETRACTING, false);
    builder.define(TARGET_POS, new Vector3f((float) this.getX(), (float) this.getY(), (float) this.getZ()));
  }

  private Vec3 getTargetPos() {
    var pos = this.entityData.get(TARGET_POS);
    return new Vec3(pos.x(), pos.y(), pos.z());
  }

  private void setTargetPos(Vec3 pos) {
    this.entityData.set(TARGET_POS, new Vector3f((float) pos.x, (float) pos.y, (float) pos.z));
  }

  public boolean isRetracting() {
    return this.entityData.get(RETRACTING);
  }

  public void setRetracting(boolean retracting) {
    this.entityData.set(RETRACTING, retracting);
  }

  @Override
  protected void readAdditionalSaveData(CompoundTag nbt) {
    this.setTargetPos(new Vec3(nbt.getDouble("TargetX"), nbt.getDouble("TargetY"), nbt.getDouble("TargetZ")));
    this.startingPos = new Vec3(nbt.getDouble("StartingX"), nbt.getDouble("StartingY"), nbt.getDouble("StartingZ"));
    this.setRetracting(nbt.getBoolean("Retracting"));
    this.pulling = nbt.getBoolean("Pulling");
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag nbt) {
    nbt.putDouble("TargetX", this.getTargetPos().x);
    nbt.putDouble("TargetY", this.getTargetPos().y);
    nbt.putDouble("TargetZ", this.getTargetPos().z);
    nbt.putDouble("StartingX", this.startingPos.x);
    nbt.putDouble("StartingY", this.startingPos.y);
    nbt.putDouble("StartingZ", this.startingPos.z);
    nbt.putBoolean("Retracting", this.isRetracting());
    nbt.putBoolean("Pulling", this.pulling);
  }


  @Override
  public void recreateFromPacket(ClientboundAddEntityPacket packet) {
    super.recreateFromPacket(packet);
    this.startingPos = new Vec3(packet.getX(), packet.getY(), packet.getZ());
  }
}

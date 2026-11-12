package com.github.mim1q.minecells.mixin.entity;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.accessor.FallResetEntity;
import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.item.MineCellsItemTags;
import com.github.mim1q.minecells.structure.grid.GridBasedStructureUtils;
import com.github.mim1q.minecells.structure.grid.SpecialPointIds;
import com.github.mim1q.minecells.util.MathUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import static java.lang.Math.abs;


@Mixin(Entity.class)
public abstract class EntityFallResetMixin implements FallResetEntity {
  @Shadow
  public abstract double getY();

  @Shadow
  public abstract Level level();

  @Shadow
  public abstract BlockPos blockPosition();

  @Shadow
  public float fallDistance;

  @Shadow
  public abstract boolean hurt(DamageSource source, float amount);

  @Shadow
  public abstract void setDeltaMovement(Vec3 velocity);

  @Shadow
  public abstract EntityType<?> getType();

  @Shadow
  public abstract double getX();

  @Shadow
  public abstract float getViewYRot(float tickDelta);

  @Shadow
  public abstract double getZ();

  @Shadow
  public int tickCount;

  @Shadow
  public abstract void discard();

  @Shadow
  public abstract boolean isAlwaysTicking();

  @Shadow
  public abstract Component getName();

  @Shadow
  public abstract void removeVehicle();

  @Shadow
  public abstract Vec3 position();

  @Shadow
  public abstract void dismountTo(double destX, double destY, double destZ);

  @Unique
  private Double fallResetY = 0.0;
  @Unique
  private BlockPos dimensionTpPos = BlockPos.ZERO;

  @Inject(
    method = "<init>",
    at = @At("RETURN")
  )
  private void minecells$injectInit(EntityType<?> type, Level world, CallbackInfo ci) {
    this.fallResetY = MineCellsDimension.getFallResetHeight(world);
    this.dimensionTpPos = blockPosition();
  }

  @Inject(
    method = "setLevel",
    at = @At("HEAD")
  )
  private void minecells$injectMoveToWorld(Level world, CallbackInfo ci) {
    if (world instanceof ServerLevel serverWorld && world != level()) {
      minecells$initDimensionChange((Entity) (Object) this, serverWorld);
    }
  }

  @SuppressWarnings("DataFlowIssue")
  @Override
  public void minecells$initDimensionChange(Entity result, ServerLevel destination) {
    ((EntityFallResetMixin) (Object) result).fallResetY = MineCellsDimension.getFallResetHeight(destination);
    ((EntityFallResetMixin) (Object) result).dimensionTpPos = result.blockPosition();
  }

  @Inject(
    method = "tick",
    at = @At("HEAD")
  )
  private void minecells$injectTick(CallbackInfo ci) {
    //noinspection ConstantValue
    if (level().isClientSide
      || MineCells.COMMON_CONFIG.disableFallProtection()
      || this.tickCount < 10
      || this.tickCount % 2 == 0
      || fallResetY == null
      || (abs(dimensionTpPos.getX() - getX()) < 4 && abs(dimensionTpPos.getZ() - getZ()) < 4)
      || (((Entity) (Object) this) instanceof Player player && (player.isCreative() || player.isSpectator()))
    ) {
      return;
    }

    if (getY() < fallResetY) {
      if (this.getType() == EntityType.ITEM) {
        if (tickCount % 20 != 0) {
          return;
        }
        //noinspection DataFlowIssue
        if (((ItemEntity) (Object) this).getItem().is(MineCellsItemTags.DISCARD_IN_HIGH_DIMENSIONS)) {
          this.discard();
          return;
        }
        var nearestPlayer = level().getNearestPlayer(getX(), getY(), getZ(), 180.0, false);
        if (nearestPlayer == null) {
          return;
        }
        this.dismountTo(nearestPlayer.getX(), nearestPlayer.getY(), nearestPlayer.getZ());
        this.setDeltaMovement(Vec3.ZERO);
        fallDistance = 0.0f;
        return;
      }
      //noinspection DataFlowIssue
      if ((Entity) (Object) this instanceof Monster) {
        hurt(level().damageSources().fall(), 100.0F);
        return;
      }

      var tpPos = minecells$getResetToPos();
      this.removeVehicle();

      if (this.isAlwaysTicking()) {
        MineCells.LOGGER.info("Fall protection mechanic triggered for Player {} at {} from {} in dimension {}",
          this.getName().getString(),
          tpPos.toShortString(),
          blockPosition().toShortString(),
          level().dimension().location()
        );

        minecells$grantAdvancementCriterion();
      }

      this.dismountTo(tpPos.getX() + 0.5, tpPos.getY() + 0.5, tpPos.getZ() + 0.5);
      this.setDeltaMovement(Vec3.ZERO);
      fallDistance = 0.0f;
      hurt(level().damageSources().fall(), 5.0F);
    }
  }

  @SuppressWarnings("DataFlowIssue")
  @Unique
  private void minecells$grantAdvancementCriterion() {
    var server = level().getServer();
    if (server == null) return;

    var advancement = server.getAdvancements().get(MineCells.createId("unlock/fall_from_the_ramparts"));
    if (advancement == null) return;

    var tracker = ((ServerPlayer) (Object) this).getAdvancements();
    tracker.award(advancement, "teleported_up");
  }

  @Unique
  private BlockPos minecells$getResetToPos() {
    var serverWorld = (ServerLevel) level();
    var dimension = MineCellsDimension.of(level());
    var pos = MathUtils.getClosestMultiplePosition(blockPosition(), 1024);
    var specialPoints = GridBasedStructureUtils.getSpecialPoints(serverWorld, pos, dimension.baseGenerator);

    var point = specialPoints.stream()
      .filter(it -> it.id().equals(SpecialPointIds.CHECKPOINT))
      .map(it -> {
        BlockPos result = new BlockPos(it.offset().offset(pos));
        result = new BlockPos(
          result.getX(),
          level().getHeight(Heightmap.Types.MOTION_BLOCKING, result.getX(), result.getZ()),
          result.getZ());
        return result;
      })
      .filter(it -> it.getZ() < getZ()
        && level().getBlockState(it.below()).isFaceSturdy(level(), it.below(), Direction.UP)
      )
      .min(Comparator.comparingDouble(it -> it.distToCenterSqr(position())));

    return point.orElse(BlockPos.containing(
      dimension.getNonOverworldTeleportPosition(blockPosition(), serverWorld, SpecialPointIds.ENTRANCE).getA())
    );
  }
}

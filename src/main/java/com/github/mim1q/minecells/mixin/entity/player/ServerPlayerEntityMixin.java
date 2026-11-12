package com.github.mim1q.minecells.mixin.entity.player;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.accessor.FallResetEntity;
import com.github.mim1q.minecells.accessor.MineCellsBorderEntity;
import com.github.mim1q.minecells.dimension.MineCellsDimension;
import com.github.mim1q.minecells.registry.MineCellsGameRules;
import com.github.mim1q.minecells.registry.MineCellsStatusEffects;
import com.github.mim1q.minecells.util.TeleportUtils;
import com.mojang.authlib.GameProfile;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEntityMixin extends Player {
  @Shadow
  public abstract boolean isInvulnerableTo(DamageSource damageSource);

  @Shadow
  public abstract ServerLevel getServerWorld();

  @Shadow
  public abstract ResourceKey<Level> getSpawnPointDimension();

  @Shadow
  public abstract @Nullable BlockPos getSpawnPointPosition();

  @Shadow
  public abstract float getSpawnAngle();

  @Shadow
  public abstract boolean isCreative();

  @Shadow
  public abstract boolean isSpectator();

  @Shadow
  public abstract void sendSystemMessage(Component message);

  public ServerPlayerEntityMixin(Level world, BlockPos pos, float yaw, GameProfile gameProfile) {
    super(world, pos, yaw, gameProfile);
  }

  @Inject(method = "attack", at = @At("RETURN"))
  public void attack(Entity target, CallbackInfo ci) {
    this.removeEffect(MineCellsStatusEffects.ASSASSINS_STRENGTH);
  }

  @Inject(method = "hurt", at = @At("HEAD"))
  public void damage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
    if (
      this.tickCount < 60
        && source.is(DamageTypes.IN_WALL)
        && level().getGameRules().getBoolean(MineCellsGameRules.SUFFOCATION_FIX)
        && !this.isCreative()
        && !this.isSpectator()
        && MineCellsDimension.isMineCellsDimension(this.level())
    ) {
      MinecraftServer server = this.getServer();
      if (server == null) {
        return;
      }
      BlockPos spawnPos = this.getSpawnPointPosition();
      if (spawnPos == null) {
        spawnPos = this.level().getSharedSpawnPos();
      }
      ServerLevel targetWorld = server.getLevel(this.getSpawnPointDimension());
      TeleportUtils.teleportToDimension(this, targetWorld, Vec3.atCenterOf(spawnPos), getSpawnAngle());
      MineCells.LOGGER.info("Teleporting " + this.getName().getString() + " to their spawnpoint");
      this.sendSystemMessage(
        Component.literal("[Mine Cells] ").withStyle(ChatFormatting.RED).append(
          Component.translatable("chat.minecells.suffocation_fix_message").withStyle(ChatFormatting.WHITE)
        )
      );
    }
  }

  @Inject(method = {"teleportTo", "dismountTo"}, at = @At("HEAD"), cancellable = true)
  private void minecells$cancelRequestTeleport(double destX, double destY, double destZ, CallbackInfo ci) {
    if (MineCellsDimension.isMineCellsDimension(this.level())
      && ((MineCellsBorderEntity) this).getMineCellsBorder().getDistanceToBorder(destX, destZ) < 2.0D
    ) {
      ci.cancel();
    }
  }

  @Inject(method = "initInventoryMenu", at = @At("HEAD"))
  void minecells$injectOnSpawn(CallbackInfo ci) {
    // MineCellsData.syncCurrentPlayerData((ServerPlayerEntity) (Object) this, this.getServerWorld());
  }

  @Inject(
    method = "setServerLevel",
    at = @At("HEAD")
  )
  private void minecells$injectMoveToWorld(ServerLevel world, CallbackInfo ci) {
    if (world != null && world != level()) {
      ((FallResetEntity) this).minecells$initDimensionChange(this, world);
    }
  }
}

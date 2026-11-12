package com.github.mim1q.minecells.mixin.entity.player;

import com.github.mim1q.minecells.accessor.LivingEntityAccessor;
import com.github.mim1q.minecells.accessor.PlayerEntityAccessor;
import com.github.mim1q.minecells.effect.MineCellsEffectFlags;
import com.github.mim1q.minecells.item.weapon.interfaces.CrittingWeapon;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SuppressWarnings("WrongEntityDataParameterClass")
@Mixin(Player.class)
public abstract class PlayerEntityMixin extends LivingEntity implements PlayerEntityAccessor {

  @Shadow public abstract void playSound(SoundEvent sound, float volume, float pitch);
  @Shadow public abstract int getBaseExperienceReward();

  private static final EntityDataAccessor<Integer> CELL_AMOUNT = SynchedEntityData.defineId(Player.class, EntityDataSerializers.INT);
  private int kingdomPortalCooldown = 0;
  private int balancedBladeStacks = 0;
  private int balancedBladeTimer = 0;
  private int minecells$invincibilityFrames = 0;

  protected PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, Level world) {
    super(entityType, world);
  }

  @Inject(method = "defineSynchedData", at = @At("TAIL"))
  public void initDataTracker(SynchedEntityData.Builder builder, CallbackInfo ci) {
    builder.define(CELL_AMOUNT, 0);
  }

  public int getCells() {
    return this.entityData.get(CELL_AMOUNT);
  }

  public void setCells(int amount) {
    this.entityData.set(CELL_AMOUNT, amount);
  }

  @Inject(method = "tick", at = @At("TAIL"))
  public void tick(CallbackInfo ci) {
    if (kingdomPortalCooldown > 0) {
      kingdomPortalCooldown--;
    }
    if (balancedBladeTimer > 0) {
      balancedBladeTimer--;
    } else {
      balancedBladeStacks = 0;
    }
    if (minecells$invincibilityFrames > 0) {
      minecells$invincibilityFrames--;
    }
  }

  @Inject(method = "isInvulnerableTo", at = @At("HEAD"), cancellable = true)
  private void minecells$isInvulnerableTo(DamageSource damageSource, CallbackInfoReturnable<Boolean> cir) {
    if (minecells$invincibilityFrames > 0) {
      cir.setReturnValue(true);
    }
  }

  @ModifyVariable(
    method = "attack",
    at = @At(value = "STORE", ordinal = 1),
    ordinal = 0
  )
  private float modifyDamage(float original, Entity target) {
    var stack = this.getMainHandItem();
    var damage = original;
    if (stack.getItem() instanceof CrittingWeapon critWeapon
      && target instanceof LivingEntity livingTarget
    ) {
      damage += critWeapon.getExtraDamage(stack, livingTarget, this);

      if (critWeapon.canCrit(stack, livingTarget, this)) {
        if (critWeapon.shouldPlayCritSound(stack, livingTarget, this)) {
          level().playSound(null, this.getX(), this.getY(), this.getZ(), MineCellsSounds.CRIT, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        damage += critWeapon.getAdditionalCritDamage(stack, livingTarget, this);
      }
    }
    return damage;
  }

  @Inject(method = "hurt", at = @At("HEAD"))
  private void minecells$injectDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
    this.balancedBladeStacks = 0;
  }

  @Inject(method = "blockActionRestricted", at = @At("HEAD"), cancellable = true)
  public void isBlockBreakingRestricted(Level world, BlockPos pos, GameType gameMode, CallbackInfoReturnable<Boolean> cir) {
    if (((LivingEntityAccessor) this).getMineCellsFlag(MineCellsEffectFlags.DISARMED)) {
      cir.setReturnValue(true);
    }
  }

  @Inject(method = "addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"))
  protected void writeCustomDataToNbt(CompoundTag nbt, CallbackInfo ci) {
    nbt.putInt("cells", this.getCells());
    nbt.putInt("kingdomPortalCooldown", kingdomPortalCooldown);

  }

  @Inject(method = "readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"))
  protected void readCustomDataFromNbt(CompoundTag nbt, CallbackInfo ci) {
    this.setCells(nbt.getInt("cells"));
    kingdomPortalCooldown = nbt.getInt("kingdomPortalCooldown");
  }

  @Override
  public void addBalancedBladeStack() {
    if (balancedBladeStacks < 9) {
      balancedBladeStacks++;
    }
    balancedBladeTimer = 20 * 5;
  }

  @Override
  public int getBalancedBladeStacks() {
    return balancedBladeStacks;
  }

  @Override
  public void setInvincibilityFrames(int frames) {
    this.minecells$invincibilityFrames = frames;
  }
}

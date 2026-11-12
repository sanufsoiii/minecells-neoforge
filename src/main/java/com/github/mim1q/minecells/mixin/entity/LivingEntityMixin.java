package com.github.mim1q.minecells.mixin.entity;

import com.github.mim1q.minecells.accessor.LivingEntityAccessor;
import com.github.mim1q.minecells.effect.MineCellsEffectFlags;
import com.github.mim1q.minecells.effect.MineCellsStatusEffect;
import com.github.mim1q.minecells.entity.damage.MineCellsDamageSource;
import com.github.mim1q.minecells.entity.nonliving.ElevatorEntity;
import com.github.mim1q.minecells.registry.MineCellsItems;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.registry.MineCellsStatusEffects;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements LivingEntityAccessor {
  @Shadow
  public abstract ItemStack getMainHandStack();

  @Shadow
  public abstract boolean addStatusEffect(MobEffectInstance effect);

  @Shadow
  public abstract boolean hurt(DamageSource source, float amount);

  @Shadow
  public abstract void kill();

  @Shadow
  public abstract Map<MobEffect, MobEffectInstance> getActiveStatusEffects();

  @Shadow
  public abstract ItemStack getOffHandStack();

  @Shadow
  public abstract LivingEntity getLastAttacker();

  @Shadow
  private long lastDamageStamp;

  @Shadow
  public abstract AttributeMap getAttributes();

  @Shadow
  @Nullable
  public abstract MobEffectInstance getStatusEffect(Holder<MobEffect> effect);

  @Shadow
  public abstract boolean removeStatusEffect(Holder<MobEffect> effect);

  @Unique
  @SuppressWarnings("WrongEntityDataParameterClass")
  private static final EntityDataAccessor<Integer> MINECELLS_FLAGS = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.INT);

  public LivingEntityMixin(EntityType<?> type, Level world) {
    super(type, world);
  }

  @Inject(method = "defineSynchedData", at = @At("TAIL"))
  public void initDataTracker(SynchedEntityData.Builder builder, CallbackInfo ci) {
    builder.define(MINECELLS_FLAGS, 0);
  }

  @Inject(method = "tick()V", at = @At("HEAD"))
  public void tick(CallbackInfo ci) {
    if (!level().isClientSide()) {
      if (
        this.getMainHandStack().is(MineCellsItems.CURSED_SWORD)
          || this.getOffHandStack().is(MineCellsItems.CURSED_SWORD)
      ) {
        this.addStatusEffect(new MobEffectInstance(MineCellsStatusEffects.CURSED, 30, 0, false, false, true));
      }
    }
  }

  @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
  private void minecells$injectDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
    if (!source.is(DamageTypeTags.IS_FREEZING)) {
      this.removeStatusEffect(MineCellsStatusEffects.FROZEN);
    }

    if (getMineCellsFlag(MineCellsEffectFlags.CURSED) && !source.is(MineCellsDamageSource.CURSED.key)) {
      level().playSound(null, this.getX(), this.getY(), this.getZ(), MineCellsSounds.CURSE_DEATH, this.getSoundSource(), 1.0F, 1.0F);
      cir.setReturnValue(this.hurt(MineCellsDamageSource.CURSED.get(level(), getLastAttacker()), 2048f));
    }
  }

  @Override
  public void clearCurableStatusEffects() {
    Iterator<MobEffectInstance> iterator = this.getActiveStatusEffects().values().iterator();
    while (iterator.hasNext()) {
      MobEffectInstance statusEffectInstance = iterator.next();
      if (statusEffectInstance.getEffect() instanceof MineCellsStatusEffect effect && effect.isIncurable()) {
        continue;
      }
      ((LivingEntityInvoker) this).invokeOnStatusEffectRemoved(statusEffectInstance);
      iterator.remove();
    }
  }

  @Override
  public boolean hasIncurableStatusEffects() {
    for (MobEffectInstance statusEffectInstance : this.getActiveStatusEffects().values()) {
      if (statusEffectInstance.getEffect() instanceof MineCellsStatusEffect effect && effect.isIncurable()) {
        return true;
      }
    }
    return false;
  }

  @Inject(
    method = "onEffectRemoved",
    at = @At("HEAD")
  )
  public void removeStatusEffectInternal(MobEffectInstance effect, CallbackInfo ci) {
    if (effect.getEffect().value() instanceof MineCellsStatusEffect mineCellsStatusEffect) {
      mineCellsStatusEffect.onRemoved((LivingEntity) (Object) this, this.getAttributes(), effect.getAmplifier());
    }
  }

  @Override
  protected boolean canRide(Entity entity) {
    return entity instanceof ElevatorEntity || super.canRide(entity);
  }

  @Override
  public long getLastDamageTime() {
    return lastDamageStamp;
  }

  public boolean getMineCellsFlag(MineCellsEffectFlags flag) {
    return (this.entityData.get(MINECELLS_FLAGS) & flag.getOffset()) != 0;
  }

  public void setMineCellsFlag(MineCellsEffectFlags flag, boolean value) {
    int flags = this.entityData.get(MINECELLS_FLAGS);
    if (value) {
      flags |= flag.getOffset();
    } else {
      flags &= ~flag.getOffset();
    }
    this.entityData.set(MINECELLS_FLAGS, flags);
  }

  @Inject(method = "readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"))
  public void readCustomDataFromNbt(CompoundTag nbt, CallbackInfo ci) {
    this.entityData.set(MINECELLS_FLAGS, nbt.getInt("MineCellsFlags"));
  }

  @Inject(method = "addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"))
  public void writeCustomDataToNbt(CompoundTag nbt, CallbackInfo ci) {
    nbt.putInt("MineCellsFlags", this.entityData.get(MINECELLS_FLAGS));
  }
}

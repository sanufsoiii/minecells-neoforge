package com.github.mim1q.minecells.entity.nonliving.projectile;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.item.weapon.bow.CustomArrowType;
import com.github.mim1q.minecells.item.weapon.bow.CustomArrowType.ArrowBlockHitContext;
import com.github.mim1q.minecells.item.weapon.bow.CustomArrowType.ArrowEntityHitContext;
import com.github.mim1q.minecells.registry.MineCellsEntities;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import dev.mim1q.gimm1q.valuecalculators.ValueCalculator;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorContext;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorParameter;
import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import static net.minecraft.network.syncher.EntityDataSerializers.STRING;


public class CustomArrowEntity extends AbstractArrow {
  public static final EntityDataAccessor<String> ARROW_TYPE = SynchedEntityData.defineId(CustomArrowEntity.class, STRING);

  private static final ValueCalculator GLOBAL_ARROW_EXTRA_DAMAGE =
    ValueCalculator.of(MineCells.createId("ranged/global"), "global_extra_damage");

  private CustomArrowType arrowType = CustomArrowType.DEFAULT;
  private Vec3 shotFromPos;
  private ItemStack bow;
  private ItemStack item = ItemStack.EMPTY;

  public CustomArrowEntity(EntityType<? extends CustomArrowEntity> entityType, Level world) {
    super(entityType, world);
  }

  public CustomArrowEntity(Level world, Player owner, CustomArrowType arrowType, Vec3 shotFromPos, ItemStack bow) {
    super(MineCellsEntities.CUSTOM_ARROW, world);
    this.entityData.set(ARROW_TYPE, arrowType.getName());
    this.setSilent(true);

    setOwner(owner);
    setPos(owner.getEyePosition().subtract(0.0, 0.2, 0.0));
    this.shotFromPos = shotFromPos;
    this.bow = bow.copy();
    var enchant = world.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.INFINITY);
    this.item = EnchantmentHelper.getItemEnchantmentLevel(enchant, bow) > 0
      ? ItemStack.EMPTY
      : arrowType.getAmmoItem().map(ItemStack::new).orElse(ItemStack.EMPTY);
  }

  @Override
  protected double getDefaultGravity() {
    return 0.035;
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(ARROW_TYPE, CustomArrowType.DEFAULT.getName());
  }

  @Override
  public void tick() {
    super.tick();
    if (level().isClientSide && !inGround) {
      var particle = this.getArrowType().getParticle();
      if (particle != null) {
        var reverseVelocity = getDeltaMovement().scale(-0.1);
        level().addParticle(
          particle,
          getX(), getY(), getZ(),
          reverseVelocity.x, reverseVelocity.y, reverseVelocity.z
        );
      }
    }

    if (level() instanceof ServerLevel serverWorld && tickCount > arrowType.getMaxAge()) {
      this.discard();
      var particle = this.getArrowType().getParticle();
      if (particle == null) particle = ParticleTypes.CRIT;
      serverWorld.sendParticles(
        particle,
        getX(), getY(), getZ(),
        3, 0.05, 0.05, 0.05, 0.05
      );
    }
  }

  @Override
  protected void onHitEntity(EntityHitResult entityHitResult) {
    if (level().isClientSide || this.getOwner() == null) return;

    if (entityHitResult.getEntity() instanceof LivingEntity target && getOwner() instanceof LivingEntity holder) {
      var entityHitContext = new ArrowEntityHitContext(
        (ServerLevel) level(),
        bow,
        (Player) getOwner(),
        target,
        shotFromPos,
        entityHitResult.getLocation(),
        this
      );

      var context = ValueCalculatorContext.create()
        .with(ValueCalculatorParameter.HOLDER, holder)
        .with(ValueCalculatorParameter.HOLDER_STACK, bow)
        .with(ValueCalculatorParameter.TARGET, target);

      var damage = arrowType.getDamage(context);
      var critDamage = 0f;

      if (arrowType.shouldCrit(entityHitContext)) {
        level().playSound(null, getOwner().blockPosition(), MineCellsSounds.CRIT, SoundSource.PLAYERS, 1f, 1f);
        critDamage = arrowType.getAdditionalCritDamage(context);
      }

      var globalExtraDamage = (float) GLOBAL_ARROW_EXTRA_DAMAGE.calculate(
        context
          .withVariable("BASE_DAMAGE", damage)
          .withVariable("CRIT_DAMAGE", critDamage)
      );

      damage += critDamage + globalExtraDamage;
      var source = arrowType.getDamageSource(level(), this, holder);
      target.hurt(source, damage);
      var knockback = this.calculateHorizontalHurtKnockbackDirection(target, source);

      if (knockback.leftDouble() != 0.0 || knockback.rightDouble() != 0.0) {
        var punchEnchant = level().registryAccess().registryOrThrow(Registries.ENCHANTMENT)
          .getHolder(Enchantments.PUNCH)
          .orElseThrow();
        var punch = 0.8 + EnchantmentHelper.getItemEnchantmentLevel(punchEnchant, bow) * 1.2;
        double d = Math.max(0.0, 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        var vec3d = new Vec3(
          knockback.leftDouble() * 0.3 * d * punch,
          0.0,
          knockback.rightDouble() * 0.3 * d * punch
        );
        if (vec3d.lengthSqr() > 0.0) {
          target.push(vec3d.x, 0.1, vec3d.z);
        }
      }

      if (isOnFire()) {
        target.igniteForSeconds(5);
      }

      this.getArrowType().onEntityHit(entityHitContext);
      this.discard();
    }
  }

  @Override
  protected void onHitBlock(BlockHitResult blockHitResult) {
    super.onHitBlock(blockHitResult);

    if (level().isClientSide) return;

    var blockHitContext = new ArrowBlockHitContext(
      (ServerLevel) level(),
      bow,
      (Player) getOwner(),
      shotFromPos,
      blockHitResult.getBlockPos(),
      blockHitResult.getLocation(),
      blockHitResult.getDirection(),
      this
    );

    this.getArrowType().onBlockHit(blockHitContext);
  }

  public CustomArrowType getArrowType() {
    return arrowType;
  }

  @Override
  protected ItemStack getPickupItem() {
    return item == null ? Items.ARROW.getDefaultInstance() : item.copy();
  }

  @Override
  protected ItemStack getDefaultPickupItem() {
    return getPickupItem();
  }

  @Override
  protected Component getTypeName() {
    return arrowType.getTranslation();
  }

  @Override
  public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
    super.onSyncedDataUpdated(data);

    if (data.equals(ARROW_TYPE)) {
      this.arrowType = CustomArrowType.get(this.entityData.get(ARROW_TYPE));
    }
  }

  @Override
  public void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    nbt.putString("arrowType", arrowType.getName());
  }

  @Override
  public void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    this.entityData.set(ARROW_TYPE, nbt.getString("arrowType"));
  }
}

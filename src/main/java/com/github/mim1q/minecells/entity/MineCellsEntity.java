package com.github.mim1q.minecells.entity;

import com.github.mim1q.minecells.entity.ai.goal.TimedActionGoal.State;
import com.github.mim1q.minecells.entity.ai.goal.TimedAuraGoal;
import com.github.mim1q.minecells.entity.damage.MineCellsDamageSource;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.ParticleUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import java.util.Objects;
import java.util.function.BiConsumer;

import static net.minecraft.network.syncher.SynchedEntityData.defineId;
import static net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN;


public class MineCellsEntity extends Monster {
  public static final float ELITE_SCALE = 1.25F;
  private static final EntityDataAccessor<Boolean> IS_ELITE = defineId(MineCellsEntity.class, BOOLEAN);
  private static final EntityDataAccessor<Boolean> ELITE_AURA_CHARGING = defineId(MineCellsEntity.class, BOOLEAN);
  private static final EntityDataAccessor<Boolean> ELITE_AURA_RELEASING = defineId(MineCellsEntity.class, BOOLEAN);
  public static final EntityDataAccessor<Boolean> FOR_DISPLAY = defineId(MineCellsEntity.class, BOOLEAN);

  public BlockPos spawnRunePos = null;
  private boolean recalculatedDimensions = false;
  private ResourceLocation additionalLootTable = null;
  private long disappearTime = -1;

  private int eliteAttackCooldown = 100;

  protected MineCellsEntity(EntityType<? extends Monster> entityType, Level world) {
    super(entityType, world);
  }

  @Override
  protected void registerGoals() {
    this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
    this.goalSelector.addGoal(8, new RandomStrollGoal(this, 1.0D));
    if (isElite()) {
      this.goalSelector.addGoal(
        0,
        new TimedAuraGoal<>(this, settings -> {
          settings.radius = 2.6D;
          settings.defaultCooldown = 80;
          settings.cooldownGetter = () -> eliteAttackCooldown;
          settings.cooldownSetter = value -> eliteAttackCooldown = value + this.random.nextInt(40);
          settings.stateSetter = handleStateChange(ELITE_AURA_CHARGING, ELITE_AURA_RELEASING);
          settings.chargeSound = MineCellsSounds.SHOCKER_CHARGE;
          settings.releaseSound = MineCellsSounds.SHOCKER_RELEASE;
          settings.length = 80;
          settings.actionTick = 40;
          settings.damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
          settings.chance = 0.05F;
        }, Objects::nonNull
        )
      );
    }

    this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 0, false, false, null));
    this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(IS_ELITE, false);
    builder.define(ELITE_AURA_CHARGING, false);
    builder.define(ELITE_AURA_RELEASING, false);
    builder.define(FOR_DISPLAY, false);
  }

  @Override
  public void tick() {
    super.tick();
    if (!recalculatedDimensions) {
      recalculatedDimensions = true;
      refreshDimensions();
      makeBoundingBox();
    }
    if (level().isClientSide) {
      processAnimations();
      spawnAuraParticles();
    } else {
      decrementCooldowns();
      eliteAttackCooldown--;
    }

    if (!level().isClientSide) {
      if (disappearTime > 0 && level().getGameTime() >= disappearTime) {
        this.discard();
      }
    }
  }

  private void spawnAuraParticles() {
    var amount = 0;
    var speed = 0.0;
    if (this.entityData.get(ELITE_AURA_CHARGING)) {
      amount = 5;
      speed = -0.05;
    } else if (this.entityData.get(ELITE_AURA_RELEASING)) {
      amount = 20;
      speed = 0.25;
    }
    ParticleUtils.addAura(
      level(),
      position().add(0.0D, getBbHeight() * 0.5D, 0.0D),
      MineCellsParticles.AURA,
      amount,
      2.5,
      0.0
    );
    ParticleUtils.addAura(
      level(),
      position().add(0.0D, getBbHeight() * 0.5D, 0.0D),
      MineCellsParticles.AURA,
      amount,
      getBbHeight() * 0.5D,
      speed
    );
  }

  @Override
  public EntityDimensions getDefaultDimensions(Pose pose) {
    var result = super.getDefaultDimensions(pose);
    if (isElite()) {
      return EntityDimensions.fixed(result.width() * ELITE_SCALE, result.height() * ELITE_SCALE);
    }
    return result;
  }

  public float getWalkTargetValue(BlockPos pos, LevelReader world) {
    return 0.0F;
  }

  @Override
  public boolean checkSpawnRules(LevelAccessor world, MobSpawnType spawnReason) {
    int worldY = world.getHeight(Heightmap.Types.WORLD_SURFACE, this.getBlockX(), this.getBlockZ());
    if (this.getRandom().nextFloat() < 0.9F || Mth.abs(worldY - this.getBlockY()) > 5) {
      return false;
    }
    if (world.getNearestPlayer(this, 64.0D) != null) {
      return false;
    }
    BlockState blockBelow = world.getBlockState(this.blockPosition().below());
    return blockBelow.isFaceSturdy(world, this.blockPosition().below(),
      Direction.UP
    ) && blockBelow.getBlock() != Blocks.BEDROCK;
  }

  @Override
  protected void dropExperience(Entity attacker) {
    super.dropExperience(attacker);
    if (additionalLootTable != null) {
      var server = this.level().getServer();
      if (server == null) return;

      var lootTable = server.reloadableRegistries().getLootTable(
        ResourceKey.create(Registries.LOOT_TABLE, additionalLootTable));
      if (lootTable == null) return;

      LootParams.Builder builder = new LootParams.Builder((ServerLevel) this.level())
        .withParameter(LootContextParams.THIS_ENTITY, this)
        .withParameter(LootContextParams.ORIGIN, this.position())
        .withParameter(LootContextParams.DAMAGE_SOURCE, this.damageSources().generic());

      var damageSource = this.getLastDamageSource();
      if (damageSource != null) {
        builder = builder.withParameter(LootContextParams.DAMAGE_SOURCE, damageSource)
          .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, damageSource.getEntity())
          .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, damageSource.getDirectEntity());
      }

      if (getLastAttacker() != null && getLastAttacker().isAlwaysTicking() && this.lastHurtByPlayer != null) {
        builder = builder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, this.lastHurtByPlayer).withLuck(
          this.lastHurtByPlayer.getLuck());
      }

      LootParams lootContextParameterSet = builder.create(LootContextParamSets.ENTITY);
      lootTable.getRandomItems(lootContextParameterSet, this::spawnAtLocation);
    }
  }

  @Override
  public boolean isInvulnerableTo(DamageSource damageSource) {
    if (damageSource.is(MineCellsDamageSource.GRENADE.key)) {
      return true;
    }
    return super.isInvulnerableTo(damageSource);
  }

  protected void decrementCooldown(EntityDataAccessor<Integer> cooldown) {
    int current = this.entityData.get(cooldown);
    if (current > 0) {
      this.entityData.set(cooldown, current - 1);
    }
  }

  protected State getStateFromTrackedData(EntityDataAccessor<Boolean> charging, EntityDataAccessor<Boolean> releasing) {
    if (this.entityData.get(charging)) {
      return State.CHARGE;
    }
    if (this.entityData.get(releasing)) {
      return State.RELEASE;
    }
    return State.IDLE;
  }

  protected void decrementCooldowns() {
  }

  protected void processAnimations() {
  }

  public boolean isElite() {
    return entityData.get(IS_ELITE);
  }

  @Override
  protected SoundEvent getDeathSound() {
    return MineCellsSounds.LEAPING_ZOMBIE_DEATH;
  }

  public boolean isForDisplay() {
    return this.entityData.get(FOR_DISPLAY);
  }

  public void setDisappearTime(long disappearTime) {
    this.disappearTime = disappearTime;
  }

  @Override
  public void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);

    if (spawnRunePos != null)
      nbt.putLong("spawnRunePos", spawnRunePos.asLong());
    nbt.putBoolean("isElite", entityData.get(IS_ELITE));
    if (additionalLootTable != null)
      nbt.putString("additionalLootTable", additionalLootTable.toString());
    nbt.putBoolean("forDisplay", this.entityData.get(FOR_DISPLAY));
    nbt.putLong("disappear_time", disappearTime);
  }

  @Override
  public void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);

    if (nbt.contains("spawnRunePos"))
      spawnRunePos = BlockPos.of(nbt.getLong("spawnRunePos"));
    entityData.set(IS_ELITE, nbt.getBoolean("isElite"));
    if (nbt.contains("additionalLootTable"))
      additionalLootTable = ResourceLocation.tryParse(nbt.getString("additionalLootTable"));
    if (nbt.contains("forDisplay")) this.entityData.set(FOR_DISPLAY, nbt.getBoolean("forDisplay"));
    if (nbt.contains("disappear_time")) this.disappearTime = nbt.getLong("disappear_time");

    this.refreshDimensions();
    this.makeBoundingBox();
    this.goalSelector.removeAllGoals(Objects::nonNull);
    this.targetSelector.removeAllGoals(Objects::nonNull);
    this.registerGoals();
  }

  protected void handleStateChange(
    State state,
    boolean value,
    EntityDataAccessor<Boolean> charging,
    EntityDataAccessor<Boolean> releasing
  ) {
    switch (state) {
      case CHARGE -> this.entityData.set(charging, value);
      case RELEASE -> this.entityData.set(releasing, value);
    }
  }

  protected BiConsumer<State, Boolean> handleStateChange(
    EntityDataAccessor<Boolean> charging,
    EntityDataAccessor<Boolean> releasing
  ) {
    return (state, value) -> this.handleStateChange(state, value, charging, releasing);
  }

  public float getDamage(float scale) {
    return (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * scale;
  }
}

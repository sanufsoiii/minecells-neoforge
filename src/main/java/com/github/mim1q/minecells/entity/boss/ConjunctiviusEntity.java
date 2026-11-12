package com.github.mim1q.minecells.entity.boss;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.MineCellsBlockTags;
import com.github.mim1q.minecells.entity.SewersTentacleEntity;
import com.github.mim1q.minecells.entity.ai.goal.TimedActionGoal;
import com.github.mim1q.minecells.entity.ai.goal.TimedAuraGoal;
import com.github.mim1q.minecells.entity.ai.goal.conjunctivius.ConjunctiviusBarrageGoal;
import com.github.mim1q.minecells.entity.ai.goal.conjunctivius.ConjunctiviusMoveAroundGoal;
import com.github.mim1q.minecells.entity.ai.goal.conjunctivius.ConjunctiviusTargetGoal;
import com.github.mim1q.minecells.network.ServerPacketHandler;
import com.github.mim1q.minecells.network.s2c.UpdateConjunctiviusBossBarS2CPacket;
import com.github.mim1q.minecells.registry.*;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.ParticleUtils;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import com.github.mim1q.minecells.util.client.ClientUtil;
import dev.mim1q.gimm1q.interpolation.AnimatedProperty;
import dev.mim1q.gimm1q.interpolation.AnimatedProperty.EasingFunction;
import dev.mim1q.gimm1q.interpolation.Easing;
import dev.mim1q.gimm1q.interpolation.EasingUtils;
import dev.mim1q.gimm1q.screenshake.ScreenShakeUtils;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.*;
import java.util.function.Consumer;

import static com.github.mim1q.minecells.entity.boss.ConjunctiviusEntity.EyeState.SHAKING;
import static net.minecraft.network.syncher.SynchedEntityData.defineId;
import static net.minecraft.network.syncher.EntityDataSerializers.*;


public class ConjunctiviusEntity extends MineCellsBossEntity {

  public final AnimationProperty spikeOffset = new AnimationProperty(5.0F, MathUtils::easeInOutQuad);

  public static final EntityDataAccessor<Boolean> DASH_CHARGING = defineId(ConjunctiviusEntity.class, BOOLEAN);
  public static final EntityDataAccessor<Boolean> DASH_RELEASING = defineId(ConjunctiviusEntity.class, BOOLEAN);
  public static final EntityDataAccessor<Boolean> AURA_CHARGING = defineId(ConjunctiviusEntity.class, BOOLEAN);
  public static final EntityDataAccessor<Boolean> AURA_RELEASING = defineId(ConjunctiviusEntity.class, BOOLEAN);
  public static final EntityDataAccessor<Boolean> BARRAGE_ACTIVE = defineId(ConjunctiviusEntity.class, BOOLEAN);
  public static final EntityDataAccessor<BlockPos> ANCHOR_TOP = defineId(ConjunctiviusEntity.class, BLOCK_POS);
  public static final EntityDataAccessor<BlockPos> ANCHOR_LEFT = defineId(ConjunctiviusEntity.class, BLOCK_POS);
  public static final EntityDataAccessor<BlockPos> ANCHOR_RIGHT = defineId(ConjunctiviusEntity.class, BLOCK_POS);
  public static final EntityDataAccessor<Integer> STAGE = defineId(ConjunctiviusEntity.class, INT);
  public static final EntityDataAccessor<Integer> TARGET_ID = defineId(ConjunctiviusEntity.class, INT);
  public static final EntityDataAccessor<Vector3f> DASH_TARGET = defineId(ConjunctiviusEntity.class, VECTOR3);
  public static final EntityDataAccessor<Integer> TENTACLE_COUNT = defineId(ConjunctiviusEntity.class, INT);
  public static final EntityDataAccessor<Integer> MAX_TENTACLE_COUNT = defineId(ConjunctiviusEntity.class, INT);
  public static final EntityDataAccessor<Optional<UUID>> BOSSBAR_UUID = defineId(ConjunctiviusEntity.class, OPTIONAL_UUID);

  // Stages:
  // 0 - has not seen any player yet
  // 1 - first full phase
  // 2 - first transition phase
  // 3 - second full phase
  // 4 - second transition phase
  // 5 - third full phase
  // 6 - third transition phase
  // 7 - fourth full phase

  private Vec3 spawnPos = Vec3.ZERO;
  private Direction direction;
  private float spawnRot = 180.0F;
  private BoundingBox roomBox = null;
  private int dashCooldown = 0;
  private int auraCooldown = 0;
  public int barrageCooldown = 0;
  public boolean moving = false;
  private int stageTicks = 1;
  private int lastStage = 0;

  private final HashMap<LivingEntity, Integer> hitEntities = new HashMap<>();

  private EasingFunction eyeEasing = Easing::lerp;
  private Vec3 eyeOffset = Vec3.ZERO;
  private Vec3 lastEyeOffset = Vec3.ZERO;

  private int blinkTimer = 0;
  private final AnimatedProperty eyeBlink = new AnimatedProperty(0.0F, MathUtils::lerp);

  private int lastTargetId = -1;

  public ConjunctiviusEntity(EntityType<? extends Monster> entityType, Level world) {
    super(entityType, world);
    this.moveControl = new ConjunctiviusMoveControl(this);
    this.navigation = new FlyingPathNavigation(this, level());
    this.setNoGravity(true);
    this.noCulling = true;
    this.noPhysics = true;
    this.setRot(180.0F, 0.0F);
    this.yBodyRot = 180.0F;
    this.yBodyRotO = 180.0F;
    this.yRotO = 180.0F;
    this.yHeadRot = 180.0F;
    this.yHeadRotO = 180.0F;
    this.bossBar.setVisible(false);
  }

  @Nullable
  @Override
  public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData) {
    this.spawnPos = Vec3.atCenterOf(this.blockPosition());
    this.roomBox = this.createBox();
    this.direction = Direction.NORTH;
    this.spawnRot = this.direction.toYRot();
    BlockPos topAnchor = this.blockPosition().offset(0, 9, 0);
    BlockPos leftAnchor = this.blockPosition().offset(11, 0, 0);
    BlockPos rightAnchor = this.blockPosition().offset(-11, 0, 0);
    this.setAnchors(topAnchor, leftAnchor, rightAnchor);
    return super.finalizeSpawn(world, difficulty, spawnReason, entityData);
  }

  protected BoundingBox createBox() {
    BlockPos startPos = this.blockPosition();
    int minX = startPos.getX() - 11;
    int maxX = startPos.getX() + 11;
    int minY = startPos.getY() - 10;
    int maxY = startPos.getY() + 9;
    int minZ = startPos.getZ() - 25;
    int maxZ = startPos.getZ() + 2;
    return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(DASH_RELEASING, false);
    builder.define(DASH_CHARGING, false);
    builder.define(AURA_RELEASING, false);
    builder.define(AURA_CHARGING, false);
    builder.define(BARRAGE_ACTIVE, false);
    builder.define(ANCHOR_TOP, this.blockPosition());
    builder.define(ANCHOR_LEFT, this.blockPosition());
    builder.define(ANCHOR_RIGHT, this.blockPosition());
    builder.define(STAGE, 0);
    builder.define(TARGET_ID, -1);
    builder.define(DASH_TARGET, new Vector3f(0.0F, 0.0F, 0.0F));
    builder.define(MAX_TENTACLE_COUNT, 0);
    builder.define(TENTACLE_COUNT, 0);
    builder.define(BOSSBAR_UUID, bossBar == null ? Optional.empty() : Optional.of(bossBar.getId()));
  }

  @Override
  protected void registerGoals() {
    this.goalSelector.getAvailableGoals().forEach(it -> {
      if (it.isRunning()) it.stop();
    });
    this.goalSelector.removeAllGoals(it -> true);

    var auraGoal = new ConjunctiviusAuraGoal(this, s -> {
      s.cooldownGetter = () -> this.auraCooldown;
      s.cooldownSetter = (cooldown) -> this.auraCooldown = cooldown;
      s.stateSetter = this::switchAuraState;
      s.chargeSound = MineCellsSounds.SHOCKER_CHARGE;
      s.releaseSound = MineCellsSounds.SHOCKER_RELEASE;
      s.soundVolume = 2.0F;
      s.damage = getDamage(1f);
      s.radius = 8.0D;
      s.defaultCooldown = 400;
      s.actionTick = 30;
      s.chance = 0.05F;
      s.length = 60;
    });

    var dashGoal = (new ConjunctiviusDashGoal(this, s -> {
      s.cooldownGetter = () -> this.dashCooldown;
      s.cooldownSetter = (cooldown) -> this.dashCooldown = cooldown;
      s.stateSetter = this::switchDashState;
      s.chargeSound = MineCellsSounds.CONJUNCTIVIUS_DASH_CHARGE;
      s.releaseSound = MineCellsSounds.CONJUNCTIVIUS_DASH_RELEASE;
      s.soundVolume = 2.0F;
      s.defaultCooldown = getStageAdjustedValue(300, 250, 200, 150);
      s.actionTick = getStageAdjustedValue(40, 35, 30, 30);
      s.chance = 0.1F;
      s.length = getStageAdjustedValue(105, 90, 83, 65);
    }, getStageAdjustedValue(50, 45, 40, 30)));

    this.goalSelector.addGoal(4, dashGoal);
    this.goalSelector.addGoal(9, auraGoal);
    this.goalSelector.addGoal(10, new ConjunctiviusMoveAroundGoal(this));
    addStageGoals(getStage());

    if (targetSelector.getAvailableGoals().isEmpty()) {
      this.targetSelector.addGoal(0, new ConjunctiviusTargetGoal(this));
      this.targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Pig.class, false));
    }
  }

  public void addStageGoals(int stage) {
    if (stage >= 3) {
      this.goalSelector.addGoal(2, new ConjunctiviusBarrageGoal.Targeted(this, s -> {
        s.chance = 0.2F;
        s.length = getStageAdjustedValue(60, 80, 100, 120);
        s.interval = getStageAdjustedValue(8, 6, 5, 4);
        s.cooldown = getStageAdjustedValue(20 * 16, 20 * 14, 20 * 12, 20 * 10);
      }));
      this.goalSelector.addGoal(2, new ConjunctiviusBarrageGoal.Around(this, s -> {
        s.chance = 0.05F;
        s.length = getStageAdjustedValue(20, 26, 32, 37);
        s.interval = getStageAdjustedValue(8, 6, 5, 4);
        s.cooldown = 40;
        s.speed = 0.1f;
        s.count = () -> random.nextIntBetweenInclusive(2, 5);
        s.minPause = getStageAdjustedValue(10, 8, 6, 4);
        s.maxPause = getStageAdjustedValue(20, 16, 12, 8);
      }));
    }
  }

  @Override
  public void tick() {
    this.yBodyRot = this.spawnRot;
    this.yBodyRotO = this.spawnRot;
    this.setYRot(this.spawnRot);

    super.tick();

    if (level().isClientSide()) {
      calculateEyeOffset();
      if (this.getDashState() != TimedActionGoal.State.IDLE || this.getAuraState() == TimedActionGoal.State.RELEASE) {
        this.spikeOffset.setupTransitionTo(0.0F, 10.0F, Easing::easeInQuad);
      } else {
        this.spikeOffset.setupTransitionTo(5.0F, 30.0F, Easing::easeInOutQuad);
      }
      this.spawnParticles();

      var blinkTime = this.getBlinkTicks();
      if (blinkTime > 0) {
        this.blinkTimer = Math.max(blinkTime, this.blinkTimer);
      } else {
        this.blinkTimer = Math.max(0, this.blinkTimer - 1);
      }

      if (this.blinkTimer > 0) {
        this.eyeBlink.transitionTo(4.0F, 1.5F);
      } else {
        this.eyeBlink.transitionTo(0.0F, 4.0F);
      }

    } else {
      for (Entity e : level().getEntities(this, this.getBoundingBox().inflate(0.2D))) {
        if (e instanceof LivingEntity livingEntity && !(e instanceof SewersTentacleEntity)) {
          var lastHit = this.hitEntities.getOrDefault(livingEntity, 0);

          if (tickCount - lastHit < 40) continue;

          livingEntity.hurt(level().damageSources().mobAttack(this), getDamage(0.5f));
          this.hitEntities.put(livingEntity, tickCount);
        }
      }
      BlockPos.withinManhattan(this.blockPosition(), 3, 4, 3).forEach((blockPos) -> {
        if (level().getBlockState(blockPos).is(MineCellsBlockTags.CONJUNCTIVIUS_BREAKABLE)) {
          level().destroyBlock(blockPos, true);
        }
      });

      if (!level().getBlockState(this.blockPosition().below(2)).isAir()) {
        this.move(MoverType.SELF, new Vec3(0.0D, 0.1D, 0.0D));
      }

      if (this.tickCount % 20 == 0) {
        // Handle bossbar visibility
        entityData.set(BOSSBAR_UUID, Optional.of(this.bossBar.getId()));
        boolean closestPlayerNearby = level().getNearestPlayer(this, 32.0D) != null;
        List<Player> playersInArea = level().getNearbyPlayers(TargetingConditions.DEFAULT, this, AABB.of(this.roomBox).inflate(2.0D));
        this.bossBar.setVisible(closestPlayerNearby && !playersInArea.isEmpty());

        this.switchStages(this.getStage());

        if (!this.isInFullStage()) {
          var tentacles = level().getEntitiesOfClass(SewersTentacleEntity.class, AABB.of(roomBox.inflatedBy(10)), Entity::isAlive);
          if (tentacles.size() != entityData.get(TENTACLE_COUNT)) {
            this.entityData.set(TENTACLE_COUNT, tentacles.size());
          }

          if (this.stageTicks > 30 && tentacles.isEmpty() && this.getStage() != 0) {
            this.setStage(this.getStage() + 1);
          } else if (this.getStage() != 0) {
            this.addEffect(new MobEffectInstance(MineCellsStatusEffects.PROTECTED, 30, 0, false, false));
          }
        } else {
          entityData.set(TENTACLE_COUNT, 0);
          entityData.set(MAX_TENTACLE_COUNT, 0);
        }

        updateBossBarForPlayers();
      }
    }

    int stage = this.getStage();
    if (stage != this.lastStage) {
      this.stageTicks = 0;
    }
    this.lastStage = stage;
    this.stageTicks++;
  }

  private void calculateEyeOffset() {
    this.lastEyeOffset = this.eyeOffset;

    Vec3 targetPos = ClientUtil.getClientCameraPos();

    var targetId = this.entityData.get(TARGET_ID);

    if (targetId != -1) {
      var entity = level().getEntity(targetId);
      if (entity != null) targetPos = entity.position();
    }

    Vec3 entityPos = this.position().add(0.0D, 2.5D, 0.0D);
    Vec3 diff = targetPos.subtract(entityPos);
    float rotation = this.yBodyRot;

    Vec3 rotatedDiff = MathUtils.vectorRotateY(diff, rotation * Mth.DEG_TO_RAD + Mth.HALF_PI);
    float xOffset = (float) -rotatedDiff.x;
    float yOffset = (float) -rotatedDiff.y;
    float distance = 1.0F - ((float) rotatedDiff.z - 2.5F) / 30.0F;
    distance = Mth.clamp(distance, 0.25F, 1.0F);

    xOffset *= distance * 0.5F;
    yOffset *= distance * 0.5F;

    if (getEyeState() == SHAKING) {
      xOffset += (this.random.nextFloat() - 0.5F) * 2.0F;
      yOffset += (this.random.nextFloat() - 0.5F) * 2.0F;
      this.eyeEasing = Easing::easeOutBack;
    } else {
      this.eyeEasing = Easing::lerp;
    }

    xOffset = Mth.clamp(xOffset, -6F, 6F);
    yOffset = Mth.clamp(yOffset, -4F, 4F);

    this.eyeOffset = new Vec3(xOffset, yOffset, 0.0D);
  }

  public Vec3 getEyeOffset(float tickDelta) {
    return EasingUtils.interpolateVec(this.lastEyeOffset, this.eyeOffset, tickDelta, this.eyeEasing);
  }

  private int getBlinkTicks() {
    var targetId = this.entityData.get(TARGET_ID);
    if (targetId != lastTargetId) {
      lastTargetId = targetId;
      return 4;
    }

    if (hurtTime == hurtDuration - 1) return 3;
    if (this.tickCount % (20 * 20) == 0) return 5;
    if (this.deathTime > 40 || this.getStage() == 0) return 1;
    return 0;
  }

  public int getEyelidFrame(float progress) {
    return (int) this.eyeBlink.update(progress);
  }

  @Override
  public void setTarget(@Nullable LivingEntity target) {
    super.setTarget(target);
    this.entityData.set(TARGET_ID, target == null ? -1 : target.getId());
  }

  @Override
  protected void tickDeath() {
    if (level().isClientSide()) {
      int interval = this.deathTime >= 55 ? 1 : 10;
      if (this.deathTime % interval == 0) {
        level().addParticle(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 2.5D, this.getZ(), 0.0D, 0.0D, 0.0D);
      }
    } else {
      if (this.deathTime == 1) {
        this.playSound(MineCellsSounds.CONJUNCTIVIUS_DYING, 2.0F, 1.0F);
        ScreenShakeUtils.shakeAround(
          (ServerLevel) level(),
          this.position(),
          0.5f,
          80,
          30,
          40,
          "minecells:conjunctivius_death"
        );
      }
      if (this.deathTime == 60) {
        ScreenShakeUtils.shakeAround(
          (ServerLevel) level(),
          this.position(),
          1f,
          40,
          30,
          40,
          "minecells:conjunctivius_death"
        );
        this.playSound(MineCellsSounds.CONJUNCTIVIUS_DEATH, 2.0F, 1.0F);
      }

      if (deathTime >= 60) {
        this.remove(RemovalReason.KILLED);
      }
    }
    this.deathTime++;
  }

  @Override
  public void die(DamageSource damageSource) {
    super.die(damageSource);
    if (level().isClientSide || level().getServer() == null) {
      return;
    }

    var server = level().getServer();
    var advancement = server.getAdvancements().get(MineCells.createId("conjunctivius"));

    if (advancement == null) {
      return;
    }

    level().getNearbyPlayers(TargetingConditions.DEFAULT, this, AABB.of(this.getRoomBox().inflatedBy(10))).forEach(
      player -> ((ServerPlayer) player).getAdvancements().award(advancement, "conjunctivius_killed")
    );
  }

  protected void switchStages(int stage) {
    if (stage == 0 && this.getTarget() != null) {
      this.setStage(1);
      return;
    }
    float healthPercent = this.getHealth() / this.getMaxHealth();
    if (stage == 1 && healthPercent <= 0.8F) {
      this.spawnTentacles();
      this.setStage(2);
      return;
    }
    if (stage == 3 && healthPercent <= 0.55F) {
      this.spawnTentacles();
      this.setStage(4);
      return;
    }
    if (stage == 5 && healthPercent <= 0.3F) {
      this.spawnTentacles();
      this.setStage(6);
    }
  }

  protected void spawnTentacles() {
    int playerAmount = level().getNearbyPlayers(TargetingConditions.DEFAULT, this, AABB.of(this.roomBox).inflate(4.0D)).size();
    var tentacleCount = 2 + 2 * playerAmount;
    for (int i = 0; i < tentacleCount; i++) {
      SewersTentacleEntity tentacle = MineCellsEntities.SEWERS_TENTACLE.create(level());
      if (tentacle != null) {
        tentacle.setVariant(this.getStage() == 1 ? 0 : this.getStage() == 3 ? 1 : 2);
        tentacle.setPos(this.getTentaclePos());
        tentacle.setSpawnedByBoss(true);
        level().addFreshEntity(tentacle);
      }
    }
    entityData.set(MAX_TENTACLE_COUNT, tentacleCount);
    entityData.set(TENTACLE_COUNT, tentacleCount);
    updateBossBarForPlayers();
  }

  private Vec3 getTentaclePos() {
    BlockPos center = this.roomBox.getCenter().offset(
      this.random.nextInt(16) - 8,
      0,
      this.random.nextInt(16) - 8
    );
    return Vec3.atCenterOf(center);
  }

  protected void spawnParticles() {
    Vec3 pos = this.position().add(0.0D, this.getBbHeight() * 0.5D, 0.0D);
    if (this.getAuraState() == TimedActionGoal.State.CHARGE) {
      ParticleUtils.addAura(level(), pos, MineCellsParticles.AURA, 2, 7.5D, -0.01D);
    } else if (this.getAuraState() == TimedActionGoal.State.RELEASE) {
      ParticleUtils.addAura(level(), pos, MineCellsParticles.AURA, 50, 7.0D, 0.01D);
      ParticleUtils.addAura(level(), pos, MineCellsParticles.AURA, 10, 1.0D, 0.5D);
    }

    if ((this.getEyeState() == SHAKING || this.tickCount % 5 == 0) && random.nextFloat() < 0.33f) {
      ParticleUtils.addInBox(
        level(),
        ParticleTypes.FALLING_WATER,
        AABB.ofSize(position().add(0.0, 0.25, 0.0), 2.0, 0.5, 2.0),
        this.getEyeState() == SHAKING ? 3 : 1,
        Vec3.ZERO
      );
    }

    int stage = this.getStage();
    if (this.isInFullStage() || stage == 0) {
      return;
    }
    if (this.stageTicks == 1) {
      Vec3 offset = switch (stage) {
        case 2 -> new Vec3(2.2D, -0.85D, 0.0D);
        case 4 -> new Vec3(-2.2D, -0.85D, 0.0D);
        default -> new Vec3(0.0D, 1.75D, 0.0D);
      };
      Vec3 target = switch (stage) {
        case 2 -> Vec3.atCenterOf(this.getRightAnchor());
        case 4 -> Vec3.atCenterOf(this.getLeftAnchor());
        default -> Vec3.atCenterOf(this.getTopAnchor());
      };
      this.spawnChainBreakingParticles(offset, target);
    }
  }

  private void spawnChainBreakingParticles(Vec3 offset, Vec3 target) {
    ParticleOptions particle = new BlockParticleOption(ParticleTypes.BLOCK, MineCellsBlocks.BIG_CHAIN.defaultBlockState());
    Vec3 diff = target.subtract(this.position().add(offset));
    double length = diff.length();
    for (int i = 0; i < length; i++) {
      Vec3 pos = this.position().add(offset).add(diff.scale(i / length));
      level().addParticle(particle, pos.x, pos.y, pos.z, 0.0D, 0.0D, 0.0D);
    }
  }

  @Override
  protected void decrementCooldowns() {
    this.dashCooldown = Math.max(0, this.dashCooldown - 1);
    this.auraCooldown = Math.max(0, this.auraCooldown - 1);
    this.barrageCooldown = Math.max(0, this.barrageCooldown - 1);
  }

  @Override
  public boolean hurt(DamageSource source, float amount) {
    if (source.is(DamageTypeTags.IS_PROJECTILE)) {
      return super.hurt(source, amount * 0.5F);
    }
    return super.hurt(source, amount);
  }

  private void updateBossBarForPlayers() {
    ServerPacketHandler.CHANNEL.serverHandle(bossBar.getPlayers()).send(
      new UpdateConjunctiviusBossBarS2CPacket(
        bossBar.getId(),
        entityData.get(TENTACLE_COUNT),
        entityData.get(MAX_TENTACLE_COUNT)
      ));
  }

  protected void switchDashState(TimedActionGoal.State state, boolean value) {
    switch (state) {
      case CHARGE -> this.entityData.set(DASH_CHARGING, value);
      case RELEASE -> this.entityData.set(DASH_RELEASING, value);
    }
  }

  protected void switchAuraState(TimedActionGoal.State state, boolean value) {
    switch (state) {
      case CHARGE -> this.entityData.set(AURA_CHARGING, value);
      case RELEASE -> this.entityData.set(AURA_RELEASING, value);
    }
  }

  public TimedActionGoal.State getDashState() {
    return this.getStateFromTrackedData(DASH_CHARGING, DASH_RELEASING);
  }

  public TimedActionGoal.State getAuraState() {
    return this.getStateFromTrackedData(AURA_CHARGING, AURA_RELEASING);
  }

  public void setAnchors(BlockPos top, BlockPos left, BlockPos right) {
    this.entityData.set(ANCHOR_TOP, top);
    this.entityData.set(ANCHOR_LEFT, left);
    this.entityData.set(ANCHOR_RIGHT, right);
  }

  public BlockPos getTopAnchor() {
    return this.entityData.get(ANCHOR_TOP);
  }

  public BlockPos getLeftAnchor() {
    return this.entityData.get(ANCHOR_LEFT);
  }

  public BlockPos getRightAnchor() {
    return this.entityData.get(ANCHOR_RIGHT);
  }

  public int getStage() {
    return this.entityData.get(STAGE);
  }

  public boolean isInFullStage() {
    int stage = this.getStage();
    return stage == 1 || stage == 3 || stage == 5 || stage == 7;
  }

  public boolean canAttack() {
    return this.isInFullStage() && this.stageTicks > 40;
  }

  public void setStage(int stage) {
    if (stage != this.getStage()) {
      this.playSound(MineCellsSounds.CONJUNCTIVIUS_SHOUT, 2.0F, 1.0F);
      ScreenShakeUtils.shakeAround(
        (ServerLevel) level(),
        this.position(),
        1f,
        50,
        20,
        40,
        "minecells:conjunctivius_roar"
      );
      this.entityData.set(STAGE, stage);
      this.registerGoals();
    }
  }

  public EyeState getEyeState() {
    boolean stageBeginning = this.stageTicks > 0 && this.stageTicks < 30;
    if (stageBeginning || !this.isAlive()) {
      return SHAKING;
    }
    if (this.entityData.get(BARRAGE_ACTIVE)) {
      return EyeState.GREEN;
    }
    if (this.getDashState() != TimedActionGoal.State.IDLE) {
      return EyeState.YELLOW;
    }
    return EyeState.PINK;
  }

  public <T> T getStageAdjustedValue(T stage1, T stage3, T stage5, T stage7) {
    int stage = this.getStage();
    return switch (stage) {
      case 3, 4 -> stage3;
      case 5, 6 -> stage5;
      case 7 -> stage7;
      default -> stage1;
    };
  }

  public static AttributeSupplier.Builder createConjunctiviusAttributes() {
    return createMonsterAttributes()
      .add(Attributes.ATTACK_DAMAGE, 8.0D)
      .add(Attributes.FOLLOW_RANGE, 64.0D)
      .add(Attributes.MAX_HEALTH, 400.0D)
      .add(Attributes.ARMOR, 10.0D)
      .add(Attributes.ARMOR_TOUGHNESS, 6.0D)
      .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
      .add(Attributes.ATTACK_KNOCKBACK, 5.0D);
  }

  public BoundingBox getRoomBox() {
    return this.roomBox;
  }

  public Vec3 getSpawnPos() {
    return this.spawnPos;
  }

  public Vec3 getDashTarget() {
    return new Vec3(this.entityData.get(DASH_TARGET));
  }

  @Override
  public boolean isPushable() {
    return false;
  }

  public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
    return false;
  }

  protected void checkFallDamage(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
  }

  public void travel(Vec3 movementInput) {
    if (this.isEffectiveAi() || this.isControlledByLocalInstance()) {
      this.moveRelative(0.02F, movementInput);
      this.move(MoverType.SELF, this.getDeltaMovement());
      this.setDeltaMovement(this.getDeltaMovement().scale(0.85D));
    }
  }

  @Override
  public void setPos(double x, double y, double z) {
    BoundingBox box = this.getRoomBox();
    if (box == null) {
      super.setPos(x, y, z);
      return;
    }
    super.setPos(
      Mth.clamp(x, box.minX(), box.maxX()),
      Mth.clamp(y, box.minY(), box.maxY()),
      Mth.clamp(z, box.minZ(), box.maxZ())
    );
  }

  public boolean onClimbable() {
    return false;
  }

  @Override
  public int getMaxHeadYRot() {
    return 360;
  }

  @Override
  public void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    nbt.putInt("dashCooldown", this.dashCooldown);
    nbt.putIntArray("spawnPos", new int[]{
      (int) this.spawnPos.x, (int) this.spawnPos.y, (int) this.spawnPos.z
    });
    if (this.roomBox != null) {
      nbt.putIntArray("roomBox", new int[]{
        this.roomBox.minX(), this.roomBox.minY(), this.roomBox.minZ(),
        this.roomBox.maxX(), this.roomBox.maxY(), this.roomBox.maxZ()
      });
    }
    nbt.putFloat("spawnRot", this.spawnRot);
    nbt.putIntArray("anchors", new int[]{
      this.getTopAnchor().getX(), this.getTopAnchor().getY(), this.getTopAnchor().getZ(),
      this.getLeftAnchor().getX(), this.getLeftAnchor().getY(), this.getLeftAnchor().getZ(),
      this.getRightAnchor().getX(), this.getRightAnchor().getY(), this.getRightAnchor().getZ(),
    });
    nbt.putInt("stage", this.entityData.get(STAGE));
    nbt.putInt("stageTicks", this.stageTicks);
  }

  @Override
  public void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    this.dashCooldown = nbt.getInt("dashCooldown");
    if (nbt.contains("spawnPos") && nbt.getIntArray("spawnPos").length == 3) {
      int[] posArray = nbt.getIntArray("spawnPos");
      this.spawnPos = new Vec3(posArray[0], posArray[1], posArray[2]);
    }
    if (nbt.contains("roomBox") && nbt.getIntArray("roomBox").length == 6) {
      int[] boxArray = nbt.getIntArray("roomBox");
      this.roomBox = new BoundingBox(boxArray[0], boxArray[1], boxArray[2], boxArray[3], boxArray[4], boxArray[5]);
    }
    this.spawnRot = nbt.getFloat("spawnRot");
    this.direction = Direction.fromYRot(this.spawnRot);
    if (nbt.contains("anchors") && nbt.getIntArray("anchors").length == 9) {
      int[] anchors = nbt.getIntArray("anchors");
      BlockPos anchorTop = new BlockPos(anchors[0], anchors[1], anchors[2]);
      BlockPos anchorLeft = new BlockPos(anchors[3], anchors[4], anchors[5]);
      BlockPos anchorRight = new BlockPos(anchors[6], anchors[7], anchors[8]);
      this.setAnchors(anchorTop, anchorLeft, anchorRight);
    }
    this.setStage(nbt.getInt("stage"));
    this.stageTicks = nbt.getInt("stageTicks");
  }

  @Override
  protected SoundEvent getHurtSound(DamageSource source) {
    return MineCellsSounds.CONJUNCTIVIUS_HIT;
  }

  public enum EyeState {
    SHAKING(-1),
    PINK(0),
    YELLOW(1),
    GREEN(2),
    BLUE(3);

    public final int index;

    EyeState(int index) {
      this.index = index;
    }
  }

  protected static class ConjunctiviusMoveControl extends MoveControl {
    public ConjunctiviusMoveControl(ConjunctiviusEntity entity) {
      super(entity);
    }

    public void tick() {
      if (this.operation == Operation.MOVE_TO) {
        Vec3 vec3d = new Vec3(this.wantedX - this.mob.getX(), this.wantedY - this.mob.getY(), this.wantedZ - this.mob.getZ());
        double d = vec3d.length();
        vec3d = vec3d.normalize();
        if (!this.willCollide(vec3d, Mth.ceil(d))) {
          this.operation = Operation.WAIT;
        }
      }
    }

    private boolean willCollide(Vec3 direction, int steps) {
      AABB box = this.mob.getBoundingBox().setMinY(this.mob.getY() - 1.0D);
      for (int i = 1; i < steps; ++i) {
        box = box.move(direction);
        if (!this.mob.level().noCollision(this.mob, box)) {
          return false;
        }
      }
      return true;
    }
  }

  protected static class ConjunctiviusDashGoal extends TimedActionGoal<ConjunctiviusEntity> {
    private Vec3 startPos;
    private Vec3 targetPos;
    private final int restTime;

    public ConjunctiviusDashGoal(ConjunctiviusEntity entity, Consumer<TimedActionSettings> settings, int restTime) {
      super(entity, settings, it -> it.canAttack() && !it.moving && it.getTarget() != null);
      this.setFlags(EnumSet.of(Flag.MOVE));
      this.startPos = entity.position();
      this.targetPos = entity.position();
      this.restTime = restTime;
    }

    @Override
    public void start() {
      super.start();
      startPos = this.entity.position();
      var target = this.entity.getTarget();
      targetPos = target == null ? startPos : target.position();
      entity.getEntityData().set(DASH_TARGET, new Vector3f((float) targetPos.x, (float) targetPos.y + 1, (float) targetPos.z));
    }

    @Override
    protected void release() {
      var delta = (this.ticks() - this.actionTick) / (float) (this.length - this.actionTick - restTime);
      var tickPos = EasingUtils.interpolateVec(startPos, targetPos, delta, Easing::easeInOutCubic);

      if (this.ticks() <= this.length - restTime + 2) {
        var entities = entity.level().getEntities(entity, entity.getBoundingBox().inflate(0.75));
        for (Entity e : entities) {
          if (e instanceof LivingEntity livingEntity) {
            livingEntity.hurt(entity.level().damageSources().mobAttack(entity), entity.getDamage(2f));
            entity.hitEntities.put(livingEntity, entity.tickCount);
          }
        }
      }

      if (this.ticks() == this.length - restTime) {
        if (this.entity.level() instanceof ServerLevel serverWorld) {
          serverWorld.sendParticles(
            ParticleTypes.EXPLOSION_EMITTER,
            targetPos.x, targetPos.y, targetPos.z,
            2,
            2.0, 2.0, 2.0, 0.0
          );
          ScreenShakeUtils.shakeAround(
            serverWorld,
            tickPos,
            1f,
            30,
            20,
            40D,
            "minecells:conjunctivius_smash"
          );
          serverWorld.playSound(null, entity.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.0F, 1.0F);
        }
      }

      this.entity.setPos(tickPos);
    }

    @Override
    public void stop() {
      super.stop();
      if (this.entity.getSpawnPos() != null) {
        this.entity.setDeltaMovement(this.entity.getSpawnPos().subtract(this.entity.position()).normalize());
      }
    }
  }

  protected static class ConjunctiviusAuraGoal extends TimedAuraGoal<ConjunctiviusEntity> {

    public ConjunctiviusAuraGoal(ConjunctiviusEntity entity, Consumer<TimedAuraSettings> settings) {
      super(entity, settings, null);
    }

    @Override
    public boolean canUse() {
      return super.canUse()
        && this.entity.canAttack()
        && !this.entity.moving
        && this.entity.dashCooldown > this.length
        && !this.entity.level().getNearbyPlayers(TargetingConditions.DEFAULT, this.entity, this.entity.getBoundingBox().inflate(6.0D)).isEmpty();
    }
  }
}

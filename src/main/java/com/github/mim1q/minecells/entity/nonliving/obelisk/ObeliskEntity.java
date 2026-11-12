package com.github.mim1q.minecells.entity.nonliving.obelisk;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.data.spawner_runes.SpawnerRuneController;
import com.github.mim1q.minecells.entity.MineCellsEntity;
import com.github.mim1q.minecells.network.ServerPacketHandler;
import com.github.mim1q.minecells.network.s2c.ObeliskActivationS2CPacket;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.ParticleUtils;
import com.github.mim1q.minecells.util.animation.AnimationProperty;
import java.util.List;
import com.github.mim1q.minecells.util.PlayerLookupUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static net.minecraft.world.entity.EntitySelector.LIVING_ENTITY_STILL_ALIVE;

public abstract class ObeliskEntity extends Entity {
  private static final EntityDimensions HIDDEN_DIMENSIONS = EntityDimensions.scalable(1.75F, 0.0F);

  private static final EntityDataAccessor<Boolean> HIDDEN = SynchedEntityData.defineId(ObeliskEntity.class, EntityDataSerializers.BOOLEAN);
  private boolean wasHidden = true;
  private int activatedTicks = 1000;
  private int riseTicks = 1000;
  public final AnimationProperty bury = new AnimationProperty(0.0F, MathUtils::easeInOutQuad);
  public final AnimationProperty glow = new AnimationProperty(0.0F, MathUtils::easeInOutQuad);

  public ObeliskEntity(EntityType<?> type, Level world) {
    super(type, world);
    this.blocksBuilding = true;
    this.noCulling = true;
  }

  public abstract Item getActivationItem();

  public abstract ResourceLocation getSpawnerRuneDataId();

  public abstract AABB getBox();

  protected abstract void postProcessEntity(Entity entity);

  @Override
  public void tick() {
    super.tick();
    if (level().isClientSide()) {
      this.clientTick();
    } else {
      this.serverTick();
    }
    this.activatedTicks++;
    this.riseTicks++;
  }

  protected void clientTick() {
    this.bury.setupTransitionTo(this.isHidden() ? 50.0F : 0.0F, 40.0F);
    if (this.bury.getProgress() > 0.0F && this.bury.getProgress() < 1.0F) {
      this.spawnRiseParticles();
    }
    this.glow.setupTransitionTo(this.activatedTicks < 100 ? 1.0F : 0.0F, 10.0F);
    if (this.activatedTicks <= 40) {
      this.spawnActivationParticles(this.activatedTicks);
    }
  }

  protected void serverTick() {
    if (this.tickCount % 20 == 0) {
      boolean hidden = isEntityPresent();
      this.setHidden(hidden);
      this.setPose(hidden ? Pose.SLEEPING : Pose.STANDING);
      if (hidden != this.wasHidden) {
        this.riseTicks = 0;
      }
      this.wasHidden = hidden;
    }
    if (this.tickCount % 3 == 0 && this.riseTicks > 10 && this.riseTicks < 49) {
      this.playSound(SoundEvents.STONE_STEP, 1.0F, this.random.nextFloat() * 0.5F + 0.25F);
      this.playSound(SoundEvents.GRAVEL_HIT, 0.3F, this.random.nextFloat() * 0.5F + 0.5F);
    }
    if (this.activatedTicks == 40 && !this.isEntityPresent()) {
      var entities = SpawnerRuneController.spawnEntities((ServerLevel) this.level(), this.getSpawnerRuneDataId(), this.blockPosition(), this::postProcessEntity);
      for (var entity : entities) {
        try {
          this.postProcessEntity(entity);
          if (entity instanceof MineCellsEntity mcEntity) {
            mcEntity.spawnRunePos = this.blockPosition();
          }
        } catch (ClassCastException e) {
          MineCells.LOGGER.warn("Failed to post process entity " + entity + " by obelisk at pos: " + this.blockPosition());
        }
      }
    }
  }

  @Override
  public EntityDimensions getDimensions(Pose pose) {
    return pose == Pose.SLEEPING ? HIDDEN_DIMENSIONS : super.getDimensions(pose);
  }

  protected void spawnRiseParticles() {
    var stateBelow = level().getBlockState(blockPosition().below());
    ParticleUtils.addInBox(
      level(),
      new BlockParticleOption(ParticleTypes.BLOCK, stateBelow),
      AABB.ofSize(this.position(), 2.5D, 0.25D, 2.0D),
      50,
      new Vec3(-1.0D, 1.0D, -1.0D)
    );
  }

  public void resetActivatedTicks() {
    this.activatedTicks = 0;
  }

  protected void spawnActivationParticles(int activatedTicks) {
  }

  @Override
  public InteractionResult interact(Player user, InteractionHand hand) {
    if (this.isHidden() || this.activatedTicks < 100 || this.isEntityPresent()) {
      return InteractionResult.FAIL;
    }
    ItemStack stack = user.getItemInHand(hand);
    if (getActivationItem() == null || stack.is(this.getActivationItem())) {
      if (!level().isClientSide) {
        this.playSound(MineCellsSounds.OBELISK, 1.0F, 1.0F);
        this.activatedTicks = 0;
        if (getActivationItem() != null) {
          stack.setCount(stack.getCount() - 1);
        }
        PlayerLookupUtil.tracking(this).forEach((player) ->
          ServerPacketHandler.CHANNEL.serverHandle(player).send(new ObeliskActivationS2CPacket(this.getId())));
      }
      return InteractionResult.SUCCESS;
    }
    user.displayClientMessage(Component.translatable("chat.minecells.obelisk_item_message", Component.translatable(this.getActivationItem().getDescriptionId())), true);
    return InteractionResult.FAIL;
  }

  protected boolean isEntityPresent() {
    for (Entity e : level().getEntities(this, this.getBox(), LIVING_ENTITY_STILL_ALIVE)) {
      if (e instanceof MineCellsEntity mcEntity && this.blockPosition().equals(mcEntity.spawnRunePos)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public InteractionResult interactAt(Player player, Vec3 hitPos, InteractionHand hand) {
    return interact(player, hand);
  }

  @Override
  public boolean canBeCollidedWith() {
    return !this.isHidden();
  }

  @Override
  public boolean canCollideWith(Entity other) {
    return !this.isHidden();
  }

  @Override
  public boolean isPickable() {
    return true;
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    builder.define(HIDDEN, true);
  }

  public void setHidden(boolean hidden) {
    this.entityData.set(HIDDEN, hidden);
  }

  public boolean isHidden() {
    return this.entityData.get(HIDDEN);
  }

  @Override
  protected void readAdditionalSaveData(CompoundTag nbt) {
    this.setHidden(nbt.getBoolean("hidden"));
    if (nbt.contains("activatedTicks")) {
      this.activatedTicks = nbt.getInt("activatedTicks");
    }
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag nbt) {
    nbt.putBoolean("hidden", this.isHidden());
    nbt.putInt("activatedTicks", this.activatedTicks);
  }

  @Override
  public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entityTrackerEntry) {
    return new ClientboundAddEntityPacket(this, entityTrackerEntry);
  }
}

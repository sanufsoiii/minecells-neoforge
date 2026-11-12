package com.github.mim1q.minecells.entity.boss;

import com.github.mim1q.minecells.entity.MineCellsEntity;
import com.github.mim1q.minecells.registry.MineCellsItems;
import com.github.mim1q.minecells.util.PlayerLookupUtil;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class MineCellsBossEntity extends MineCellsEntity {
  protected final ServerBossEvent bossBar;

  protected MineCellsBossEntity(EntityType<? extends Monster> entityType, Level world) {
    super(entityType, world);
    this.bossBar = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
    this.xpReward = 500;
  }

  @Override
  public void tick() {
    super.tick();
    if (!level().isClientSide()) {
      this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
    }
  }

  @Override
  public void playSound(SoundEvent sound, float volume, float pitch) {
    if (level().isClientSide) {
      level().playLocalSound(getX(), getY(), getZ(), sound, SoundSource.HOSTILE, volume, pitch, false);
      return;
    }
    PlayerLookupUtil.tracking(this).forEach(player -> {
      var diff = this.position().subtract(player.position()).normalize();
      var packet = new ClientboundSoundPacket(
        Holder.direct(sound),
        SoundSource.HOSTILE,
        player.getX() + diff.x(), player.getY() + diff.y(), player.getZ() + diff.z(),
        volume, pitch, getRandom().nextLong()
      );
      player.connection.send(packet);
    });
  }

  @Override
  public boolean requiresCustomPersistence() {
    return true;
  }

  public void startSeenByPlayer(ServerPlayer player) {
    this.bossBar.addPlayer(player);
  }

  public void stopSeenByPlayer(ServerPlayer player) {
    this.bossBar.removePlayer(player);
  }

  @Override
  protected void dropExperience(Entity attacker) {
    if (!level().isClientSide) {
      this.bossBar.getPlayers().forEach(player -> {
        var item = new ItemEntity(level(), getX(), getY(), getZ(), MineCellsItems.BOSS_STEM_CELL.getDefaultInstance());
        item.setTarget(player.getUUID());
        item.setDeltaMovement(Vec3.ZERO.offsetRandom(getRandom(), 0.3f));
        level().addFreshEntity(item);
      });
    }
    super.dropExperience(attacker);
  }

  @Override
  protected boolean shouldDespawnInPeaceful() {
    return false;
  }
}

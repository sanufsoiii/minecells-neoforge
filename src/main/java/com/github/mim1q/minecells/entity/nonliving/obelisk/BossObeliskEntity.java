package com.github.mim1q.minecells.entity.nonliving.obelisk;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.entity.boss.MineCellsBossEntity;
import com.github.mim1q.minecells.registry.MineCellsStatusEffects;
import java.util.List;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public abstract class BossObeliskEntity extends ObeliskEntity {
  public BossObeliskEntity(EntityType<?> type, Level world) {
    super(type, world);
  }

  @Override
  protected void serverTick() {
    super.serverTick();
    if (this.tickCount % 20 == 0) {
      List<Player> players = this.level().getNearbyPlayers(TargetingConditions.DEFAULT, null, this.getBox());
      for (Player player : players) {
        player.addEffect(new MobEffectInstance(MineCellsStatusEffects.DISARMED, 175, 0, false, false, true));
      }
    }
  }

  @Override
  public InteractionResult interact(Player user, InteractionHand hand) {
    var result = super.interact(user, hand);
    if (!level().isClientSide && getServer() != null && result == InteractionResult.SUCCESS) {
      var advancement = getServer().getAdvancements().get(MineCells.createId("respawn_boss"));
      ((ServerPlayer) user).getAdvancements().award(advancement, "obelisk_used");
    }
    return result;
  }

  @Override
  protected boolean isEntityPresent() {
    return !this.level().getEntitiesOfClass(MineCellsBossEntity.class, this.getBox(), e -> true).isEmpty();
  }
}

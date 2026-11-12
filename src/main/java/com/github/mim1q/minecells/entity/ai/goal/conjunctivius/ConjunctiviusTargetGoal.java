package com.github.mim1q.minecells.entity.ai.goal.conjunctivius;

import com.github.mim1q.minecells.entity.ai.goal.TargetRandomPlayerGoal;
import com.github.mim1q.minecells.entity.boss.ConjunctiviusEntity;
import java.util.List;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public class ConjunctiviusTargetGoal extends TargetRandomPlayerGoal<ConjunctiviusEntity> {

  public ConjunctiviusTargetGoal(ConjunctiviusEntity entity) {
    super(entity);
  }

  @Override
  protected List<Player> getTargetablePlayers() {
    AABB box = AABB.of(this.entity.getRoomBox().inflatedBy(1));
    return this.entity.level().getNearbyPlayers(TargetingConditions.DEFAULT.ignoreLineOfSight(), this.entity, box);
  }
}

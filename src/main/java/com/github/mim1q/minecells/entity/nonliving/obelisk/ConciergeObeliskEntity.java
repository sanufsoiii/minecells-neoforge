package com.github.mim1q.minecells.entity.nonliving.obelisk;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.registry.MineCellsItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ConciergeObeliskEntity extends BossObeliskEntity {
  private static final ResourceLocation SPAWNER_RUNE = MineCells.createId("boss/concierge");

  public ConciergeObeliskEntity(EntityType<?> type, Level world) {
    super(type, world);
  }

  @Override
  public Item getActivationItem() {
    return MineCellsItems.CONCIERGE_RESPAWN_RUNE;
  }

  @Override
  public ResourceLocation getSpawnerRuneDataId() {
    return SPAWNER_RUNE;
  }

  @Override
  public AABB getBox() {
    return AABB.ofSize(position(), 256, 256, 256);
  }

  @Override
  protected void postProcessEntity(Entity entity) {
    var pos = position().add(getLookAngle().scale(-5.0));
    entity.moveTo(pos.x, pos.y + 0.5, pos.z, 0F, 0F);
    ((Mob) entity).finalizeSpawn((ServerLevelAccessor) this.level(), level().getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.NATURAL, null);
  }
}

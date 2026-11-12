package com.github.mim1q.minecells.entity.nonliving.obelisk;

import com.github.mim1q.minecells.MineCells;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EliteObeliskEntity extends ObeliskEntity {
  private ResourceLocation spawnerRuneDataId = null;

  public EliteObeliskEntity(EntityType<?> type, Level world) {
    super(type, world);
  }

  @Override
  public Item getActivationItem() {
    return null;
  }

  @Override
  public ResourceLocation getSpawnerRuneDataId() {
    return spawnerRuneDataId;
  }

  @Override
  public AABB getBox() {
    return AABB.ofSize(position(), 32.0, 32.0, 32.0);
  }

  @Override
  protected void postProcessEntity(Entity entity) {
    var pos = this.position().add(getLookAngle().scale(2.0));
    entity.setPosRaw(pos.x(), pos.y(), pos.z());
  }

  @Override
  public InteractionResult interact(Player user, InteractionHand hand) {
    if (!level().isClientSide) {
      var server = getServer();
      if (server != null) {
        var advancement = server.getAdvancements().get(MineCells.createId("elite"));
        ((ServerPlayer) user).getAdvancements().award(advancement, "obelisk_activated");
      }
    }
    return super.interact(user, hand);
  }

  @Override
  protected void readAdditionalSaveData(CompoundTag nbt) {
    super.readAdditionalSaveData(nbt);
    if (nbt.contains("spawnerRuneDataId")) {
      spawnerRuneDataId = ResourceLocation.tryParse(nbt.getString("spawnerRuneDataId"));
    }
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag nbt) {
    super.addAdditionalSaveData(nbt);
    if (spawnerRuneDataId != null) {
      nbt.putString("spawnerRuneDataId", spawnerRuneDataId.toString());
    }
  }
}

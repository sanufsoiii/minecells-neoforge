package com.github.mim1q.minecells.dimension;

import com.github.mim1q.minecells.cc.MineCellsLevelCC;
import com.github.mim1q.minecells.client.render.misc.AdvancementHintRenderer;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public interface DimensionRequirement {
  boolean isMet(MineCellsDimension dimension, Player player, @Nullable MineCellsLevelCC.PortalData portal);

  Component getTooltip();

  record AccessFromDimension(
    MineCellsDimension from
  ) implements DimensionRequirement {

    @Override
    public boolean isMet(MineCellsDimension dimension, Player player, MineCellsLevelCC.PortalData portal) {
      if (portal == null) return false;
      return portal.visitedDimensions().contains(dimension);
    }

    @Override
    public Component getTooltip() {
      return Component.translatable("gui.minecells.doorway_selection.requirement.visit", Component.translatable(from.translationKey));
    }
  }

  record GetAdvancement(
    ResourceLocation advancementId
  ) implements DimensionRequirement {
    @Override
    public boolean isMet(MineCellsDimension dimension, Player player, MineCellsLevelCC.PortalData portal) {
      if (player instanceof ServerPlayer serverPlayer) {
        var advancement = serverPlayer.server.getAdvancements().get(advancementId);
        return serverPlayer.getAdvancements().getOrStartProgress(advancement).isDone();
      } else if (player.level().isClientSide()) {
        // Workaround
        return !AdvancementHintRenderer.isAdvancementRendered(advancementId);
      }
      return false;
    }

    @Override
    public Component getTooltip() {
      return Component.translatable("gui.minecells.doorway_selection.requirement.advancement." + advancementId.getPath());
    }
  }
}

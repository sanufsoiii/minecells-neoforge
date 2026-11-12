package com.github.mim1q.minecells.mixin.client;

import com.github.mim1q.minecells.client.render.misc.AdvancementHintRenderer;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientAdvancements.class)
public class ClientAdvancementManagerMixin {
  @Inject(method = "update", at = @At("HEAD"))
  private void minecells$onAdvancements(ClientboundUpdateAdvancementsPacket packet, CallbackInfo ci) {
    packet.getProgress().forEach(
      (id, progress) -> {
        if (!progress.getRemainingCriteria().iterator().hasNext())
          AdvancementHintRenderer.setAdvancementRendered(id, false);
      }
    );
    packet.getRemoved().forEach(
      id -> AdvancementHintRenderer.setAdvancementRendered(id, true)
    );
  }
}

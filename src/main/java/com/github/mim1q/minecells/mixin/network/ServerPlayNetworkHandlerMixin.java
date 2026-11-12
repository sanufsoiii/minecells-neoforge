package com.github.mim1q.minecells.mixin.network;

import com.github.mim1q.minecells.item.weapon.shield.CustomShieldItem;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorContext;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorParameter;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerPlayNetworkHandlerMixin {
  @Shadow public ServerPlayer player;

  @Inject(
    method = "handlePlayerAction(Lnet/minecraft/network/protocol/game/ServerboundPlayerActionPacket;)V",
    at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/server/level/ServerPlayer;stopUsingItem()V",
      shift = At.Shift.BEFORE,
      ordinal = 0
    )
  )
  private void minecells$onPlayerAction(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
    var mainhandStack = this.player.getMainHandItem();
    var offhandStack = this.player.getOffhandItem();

    var ctx = ValueCalculatorContext.create()
      .with(ValueCalculatorParameter.HOLDER, player)
      .with(ValueCalculatorParameter.HOLDER_STACK, mainhandStack);

    if (mainhandStack.getItem() instanceof CustomShieldItem shield) {
      player.getCooldowns().addCooldown(shield, shield.shieldType.getCooldown(ctx, false));
    }

    if (offhandStack.getItem() instanceof CustomShieldItem shield) {
      player.getCooldowns().addCooldown(shield, shield.shieldType.getCooldown(ctx, false));
    }
  }
}

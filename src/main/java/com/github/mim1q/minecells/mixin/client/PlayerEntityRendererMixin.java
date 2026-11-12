package com.github.mim1q.minecells.mixin.client;

import com.github.mim1q.minecells.item.weapon.bow.CustomCrossbowItem;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerRenderer.class)
public class PlayerEntityRendererMixin {
  @ModifyExpressionValue(
    method = "getArmPose",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z", ordinal = 0)
  )
  private static boolean minecells$modifyIsCrossbowInGetArmPose(
    boolean original,
    AbstractClientPlayer playerEntity,
    InteractionHand hand
  ) {
    return original || playerEntity.getItemInHand(hand).getItem() instanceof CustomCrossbowItem;
  }
}

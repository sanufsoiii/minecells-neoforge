package com.github.mim1q.minecells.mixin.client;

import com.github.mim1q.minecells.item.weapon.bow.CustomCrossbowItem;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemInHandRenderer.class)
public abstract class HeldItemRendererMixin {
  @ModifyExpressionValue(
    method = "renderArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
    // Fabric/vanilla: stack.isOf(Items.CROSSBOW) (2nd ItemStack#is call). NeoForge patches that check into
    // `stack.getItem() instanceof CrossbowItem`, so the same expression is modified here.
    at = @At(
      value = "CONSTANT",
      args = "classValue=net/minecraft/world/item/CrossbowItem",
      ordinal = 0
    )
  )
  private boolean minecells$modifyIsCrossbowInRenderFirstPersonItem(boolean original, @Local(argsOnly = true) ItemStack stack) {
    return original || stack.getItem() instanceof CustomCrossbowItem;
  }
}

package com.github.mim1q.minecells.mixin.entity.player;

import com.github.mim1q.minecells.item.weapon.bow.CustomBowItem;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerEntityMixin extends Player {
  private AbstractClientPlayerEntityMixin(Level world, BlockPos pos, float yaw, GameProfile gameProfile) {
    super(world, pos, yaw, gameProfile);
    throw new AssertionError();
  }

  @Inject(method = "getFieldOfViewModifier", at = @At("HEAD"), cancellable = true)
  private void minecells$getFovMultiplier(CallbackInfoReturnable<Float> cir) {
    var item = this.getUseItem().getItem();
    if (item instanceof CustomBowItem bow && this.isUsingItem()) {
      cir.setReturnValue(bow.getFovMultiplier(this, this.getUseItem()));
    }
  }
}

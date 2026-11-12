package com.github.mim1q.minecells.mixin.item;

import com.github.mim1q.minecells.accessor.LivingEntityAccessor;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MilkBucketItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MilkBucketItem.class)
public abstract class MilkBucketItemMixin extends Item {
  public MilkBucketItemMixin(Properties settings) {
    super(settings);
  }

  @Inject(
    method = "finishUsingItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;",
    at = @At("HEAD"),
    cancellable = true
  )
  public void finishUsing(ItemStack stack, Level world, LivingEntity user, CallbackInfoReturnable<ItemStack> cir) {
    if (((LivingEntityAccessor) user).hasIncurableStatusEffects()) {

      if (user instanceof ServerPlayer serverPlayerEntity) {
        CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayerEntity, stack);
        serverPlayerEntity.awardStat(Stats.ITEM_USED.get(this));
      }

      if (user instanceof Player && !((Player)user).getAbilities().instabuild) {
        stack.shrink(1);
      }

      if (!world.isClientSide) {
        ((LivingEntityAccessor) user).clearCurableStatusEffects();
      }

      cir.setReturnValue(stack.isEmpty() ? new ItemStack(Items.BUCKET) : stack);
      cir.cancel();
    }
  }
}

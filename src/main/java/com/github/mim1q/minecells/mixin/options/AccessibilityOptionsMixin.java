package com.github.mim1q.minecells.mixin.options;

import com.github.mim1q.minecells.accessor.GameOptionsAccessor;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AccessibilityOptionsScreen.class)
public class AccessibilityOptionsMixin {

  @ModifyReturnValue(
    method = "options",
    at = @At("RETURN")
  )
  private static OptionInstance<?>[] modifyOptions(OptionInstance<?>[] original, Options options) {
    var newArray = new OptionInstance<?>[original.length + 1];
    System.arraycopy(original, 0, newArray, 0, original.length);
    newArray[original.length] = ((GameOptionsAccessor)options).minecells$getMinecellsScreenshake();
    return newArray;
  }
}

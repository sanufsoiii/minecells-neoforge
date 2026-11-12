package com.github.mim1q.minecells.mixin.world;

import com.github.mim1q.minecells.world.densityfunction.CliffDensityFunction;
import com.github.mim1q.minecells.world.densityfunction.RingDensityFunction;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DensityFunctions.class)
public abstract class DensityFunctionTypesMixin {

  @Shadow
  private static MapCodec<? extends DensityFunction> register(Registry<MapCodec<? extends DensityFunction>> registry, String id, KeyDispatchDataCodec<? extends DensityFunction> codecHolder) {
    return null;
  }

  @Inject(
    method = "bootstrap",
    at = @At("RETURN")
  )
  private static void minecells$registerDensityFunctions(
    Registry<MapCodec<? extends DensityFunction>> registry,
    CallbackInfoReturnable<MapCodec<? extends DensityFunction>> cir
  ) {
    register(registry, "minecells:ring", RingDensityFunction.CODEC_HOLDER);
    register(registry, "minecells:cliff", CliffDensityFunction.CODEC_HOLDER);
  }
}

package com.github.mim1q.minecells.mixin.options;

import com.github.mim1q.minecells.MineCellsClient;
import com.github.mim1q.minecells.accessor.GameOptionsAccessor;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Options.class)
public class GameOptionsMixin implements GameOptionsAccessor {
  @Unique
  private final OptionInstance<Double> minecellsScreenshake = new OptionInstance<>(
    "options.minecells.screenshake",
    OptionInstance.cachedConstantTooltip(Component.translatable("options.minecells.screenshake.tooltip")),
    GameOptionsMixin::getPercentValueText,
    OptionInstance.UnitDouble.INSTANCE,
    (double) MineCellsClient.CLIENT_CONFIG.screenShake().global,
    (it) -> {
      MineCellsClient.CLIENT_CONFIG.screenShake().global = it.floatValue();
      MineCellsClient.CLIENT_CONFIG.save();
      MineCellsClient.setupScreenShakeModifiers(it.floatValue());
    }
  );

  @Unique
  private static Component getPercentValueText(Component prefix, double value) {
    return Component.translatable("options.percent_value", prefix, (int)(value * 100.0));
  }

  @Unique
  @Override
  public OptionInstance<Double> minecells$getMinecellsScreenshake() {
    return minecellsScreenshake;
  }

  @Unique
  @Override
  public float minecells$getMinecellsScreenshakeValue() {
    return minecellsScreenshake.get().floatValue() * 5.0f;
  }
}

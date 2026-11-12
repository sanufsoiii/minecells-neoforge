package com.github.mim1q.minecells.registry;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.effect.*;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;


public class MineCellsStatusEffects {
  private static final ResourceLocation ASSASSINS_STRENGTH_UUID = MineCells.createId("assassins_strength");

  public static final Holder<MobEffect> CURSED = register(
    new MineCellsStatusEffect(MobEffectCategory.HARMFUL, 0x000000, false, MineCellsEffectFlags.CURSED, false),
    "cursed"
  );
  public static final Holder<MobEffect> ELECTRIFIED = register(new ElectrifiedStatusEffect(), "electrified");
  public static final Holder<MobEffect> PROTECTED = register(new ProtectedStatusEffect(), "protected");
  public static final Holder<MobEffect> BLEEDING = register(new BleedingStatusEffect(), "bleeding");
  public static final Holder<MobEffect> DISARMED = register(
    new MineCellsStatusEffect(MobEffectCategory.HARMFUL, 0x000000, false, MineCellsEffectFlags.DISARMED, false),
    "disarmed"
  );
  public static final Holder<MobEffect> FROZEN = register(new FrozenStatusEffect(MineCellsEffectFlags.FROZEN, 0x96f0ff, true), "frozen");
  public static final Holder<MobEffect> STUNNED = register(new FrozenStatusEffect(MineCellsEffectFlags.STUNNED, 0xf1f8b5, false), "stunned");
  public static final Holder<MobEffect> ASSASSINS_STRENGTH = register(
    new MineCellsStatusEffect(MobEffectCategory.BENEFICIAL, 0xDA1C1C, false, null, false)
      .addAttributeModifier(Attributes.ATTACK_DAMAGE, ASSASSINS_STRENGTH_UUID, 1.25F, Operation.ADD_MULTIPLIED_TOTAL),
    "assassins_strength"
  );

  public static void init() {
  }

  public static Holder<MobEffect> register(MobEffect effect, String name) {
    var e = Registry.register(BuiltInRegistries.MOB_EFFECT, MineCells.createId(name), effect);
    return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(e);

  }
}

package com.github.mim1q.minecells.item.weapon.bow;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.effect.BleedingStatusEffect;
import com.github.mim1q.minecells.entity.damage.MineCellsDamageSource;
import com.github.mim1q.minecells.entity.nonliving.projectile.CustomArrowEntity;
import com.github.mim1q.minecells.registry.MineCellsItems;
import com.github.mim1q.minecells.registry.MineCellsParticles;
import com.github.mim1q.minecells.registry.MineCellsStatusEffects;
import com.github.mim1q.minecells.util.LegacyUtil;
import com.github.mim1q.minecells.world.MineCellsExplosion;
import dev.mim1q.gimm1q.valuecalculators.ValueCalculator;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorContext;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class CustomArrowType {
  private static final HashMap<String, CustomArrowType> arrowTypes = new HashMap<>();

  public static final CustomArrowType DEFAULT = create("default");

  public static final CustomArrowType MARKSMAN = create("marksman", it -> {
    it.shouldCrit = context -> {
      var distanceSq = context.shotFromPos.distanceToSqr(context.hitPos);
      return distanceSq > 24 * 24;
    };
  });

  public static final CustomArrowType INFANTRY = create("infantry", it -> {
    it.shouldCrit = context -> {
      var distanceSq = context.shotFromPos.distanceToSqr(context.hitPos);
      return distanceSq < 10 * 10;
    };
  });

  public static final CustomArrowType ICE = create("ice", it -> {
    it.onEntityHit = context -> {
      context.target.addEffect(new MobEffectInstance(MineCellsStatusEffects.FROZEN, 100));
    };
    it.particle = ParticleTypes.SNOWFLAKE;
    it.ammo = () -> MineCellsItems.ICE_ARROW;
  });

  public static final CustomArrowType EXPLOSIVE_BOLT = create("explosive_bolt", it -> {
    it.onBlockHit = context -> {
      MineCellsExplosion.explode(context.world, context.arrow, context.shooter, context.hitPos, 10f, 4f, Objects::nonNull);
      context.arrow.discard();
    };
    it.onEntityHit = context -> {
      MineCellsExplosion.explode(context.world, context.arrow, context.shooter, context.hitPos, 10f, 4f, Objects::nonNull);
      context.arrow.discard();
    };
    it.particle = ParticleTypes.SMOKE;
    it.ammo = () -> MineCellsItems.EXPLOSIVE_BOLT;
  });

  public static final CustomArrowType QUICK = create("quick", it -> {
    it.damageSourceFactory = (world, arrow, shooter) -> MineCellsDamageSource.HEAVY_BOLT.get(world, shooter);
  });

  public static final CustomArrowType NERVES_OF_STEEL = create("nerves_of_steel", it -> {
    it.shouldCrit = context -> {
      var nbt = LegacyUtil.getOrCreateNbt(context.bow());
      return nbt.getBoolean("crit");
    };
  });

  public static final CustomArrowType HEAVY_BOLT = create("heavy_bolt", it -> {
    it.maxAge = 15;
    it.damageSourceFactory = (world, arrow, shooter) -> MineCellsDamageSource.HEAVY_BOLT.get(world, shooter);
  });

  public static final CustomArrowType MULTIPLE_NOCKS = create("multiple_nocks", it -> {

  });

  public static final CustomArrowType ENDLESS = create("endless", it -> {
    it.ammo = () -> null;
  });

  private static void placeFire(ArrowBlockHitContext context) {
    var blockPos = context.hitBlockPos().offset(context.hitFace().getNormal());
    var fireState = Blocks.FIRE.getStateForPlacement(new BlockPlaceContext(
      context.shooter(),
      context.shooter().getUsedItemHand(),
      context.bow(),
      new BlockHitResult(
        context.hitPos(),
        context.hitFace(),
        context.hitBlockPos(),
        false
      )
    ));
    if (context.world.getBlockState(blockPos).canBeReplaced()) {
      context.world.setBlockAndUpdate(blockPos, fireState);
    }
  }

  public static final CustomArrowType FIREBRANDS = create("firebrands", it -> {
    it.onEntityHit = context -> context.target.igniteForSeconds(5);
    it.onBlockHit = context -> {
      placeFire(context);
      context.arrow.discard();
    };
    it.particle = ParticleTypes.FLAME;
  });

  public static final CustomArrowType THROWING_KNIFE = create("throwing_knife", it -> {
    it.onEntityHit = context -> BleedingStatusEffect.apply(context.target, 20 * 4);
    it.ammo = () -> MineCellsItems.THROWING_KNIFE;
    it.particle = MineCellsParticles.DROP.get(0xDD3000);
    it.damageSourceFactory = (world, arrow, shooter) -> MineCellsDamageSource.HEAVY_BOLT.get(world, shooter);
  });

  //#region Class definition

  private final String name;
  private final ValueCalculator defaultDamage;
  private final ValueCalculator additionalCritDamage;
  private final ValueCalculator drawTime;
  private final ValueCalculator speed;
  private final ValueCalculator spread;
  private final ValueCalculator cooldown;
  private int maxAge = 60 * 20;
  private ParticleOptions particle = null;
  private Consumer<ArrowEntityHitContext> onEntityHit = context -> {
  };
  private Consumer<ArrowBlockHitContext> onBlockHit = context -> {
  };
  private Function<ArrowEntityHitContext, Boolean> shouldCrit = context -> false;
  private DamageSourceFactory damageSourceFactory = (world, arrow, shooter) -> world.damageSources().mobProjectile(arrow, shooter);
  private Supplier<Item> ammo = () -> Items.ARROW;
  private final String translationKey;

  private CustomArrowType(String name) {
    this.name = name;
    this.translationKey = "entity.minecells.custom_arrow." + name;

    var base = "default".equals(name);

    defaultDamage = ValueCalculator.of(MineCells.createId("ranged/" + name), "damage", base ? ctx -> 1.0 : DEFAULT.defaultDamage::calculate);
    additionalCritDamage = ValueCalculator.of(MineCells.createId("ranged/" + name), "crit_damage", base ? ctx -> 0.0 : DEFAULT.additionalCritDamage::calculate);
    drawTime = ValueCalculator.of(MineCells.createId("ranged/" + name), "draw_time", base ? ctx -> 1.0 : DEFAULT.drawTime::calculate);
    speed = ValueCalculator.of(MineCells.createId("ranged/" + name), "speed", base ? ctx -> 2.0 : DEFAULT.speed::calculate);
    spread = ValueCalculator.of(MineCells.createId("ranged/" + name), "spread", base ? ctx -> 1.0 : DEFAULT.spread::calculate);
    cooldown = ValueCalculator.of(MineCells.createId("ranged/" + name), "cooldown", base ? ctx -> 0.0 : DEFAULT.cooldown::calculate);
  }

  public void onEntityHit(ArrowEntityHitContext context) {
    onEntityHit.accept(context);
  }

  public void onBlockHit(ArrowBlockHitContext context) {
    onBlockHit.accept(context);
  }

  public int getDrawTime(ValueCalculatorContext context) {
    return (int) (20 * drawTime.calculate(context));
  }

  public boolean shouldCrit(ArrowEntityHitContext context) {
    return shouldCrit.apply(context);
  }

  public float getDamage(ValueCalculatorContext context) {
    return (float) defaultDamage.calculate(context);
  }

  public float getAdditionalCritDamage(ValueCalculatorContext context) {
    return (float) additionalCritDamage.calculate(context);
  }

  public String getName() {
    return name;
  }

  public ParticleOptions getParticle() {
    return particle;
  }

  public float getSpeed(ValueCalculatorContext context) {
    return (float) speed.calculate(context);
  }

  public int getMaxAge() {
    return maxAge;
  }

  public float getSpread(ValueCalculatorContext context) {
    return (float) spread.calculate(context);
  }

  public int getCooldown(ValueCalculatorContext context) {
    return (int) (cooldown.calculate(context) * 20);
  }

  public Optional<Item> getAmmoItem() {
    return Optional.ofNullable(ammo.get());
  }

  public DamageSource getDamageSource(Level world, CustomArrowEntity arrow, LivingEntity shooter) {
    return damageSourceFactory.create(world, arrow, shooter);
  }

  public Component getTranslation() {
    return Component.translatable(translationKey);
  }

  //#endregion

  //#region Static methods
  protected static CustomArrowType create(String name, Consumer<CustomArrowType> setup) {
    CustomArrowType arrowType = new CustomArrowType(name);
    setup.accept(arrowType);
    arrowTypes.put(name, arrowType);
    return arrowType;
  }

  protected static CustomArrowType create(String name) {
    return create(name, it -> {
    });
  }

  public static CustomArrowType get(String name) {
    return arrowTypes.getOrDefault(name, DEFAULT);
  }

  public static Set<String> getAllNames() {
    return arrowTypes.keySet();
  }
  //#endregion

  //#region Context classes
  @FunctionalInterface
  public interface DamageSourceFactory {
    DamageSource create(Level world, CustomArrowEntity arrow, LivingEntity shooter);
  }

  public record ArrowEntityHitContext(
    ServerLevel world,
    ItemStack bow,
    Player shooter,
    LivingEntity target,
    Vec3 shotFromPos,
    Vec3 hitPos,
    CustomArrowEntity arrow
  ) {
  }

  public record ArrowBlockHitContext(
    ServerLevel world,
    ItemStack bow,
    Player shooter,
    Vec3 shotFromPos,
    BlockPos hitBlockPos,
    Vec3 hitPos,
    Direction hitFace,
    CustomArrowEntity arrow
  ) {
  }
  //#endregion
}

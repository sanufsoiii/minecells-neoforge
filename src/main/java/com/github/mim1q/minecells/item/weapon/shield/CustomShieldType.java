package com.github.mim1q.minecells.item.weapon.shield;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.registry.MineCellsStatusEffects;
import dev.mim1q.gimm1q.valuecalculators.ValueCalculator;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorContext;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CustomShieldType {
  //#region Custom Shield Types
  public static final CustomShieldType DEFAULT = new CustomShieldType("default", it -> {
  });

  public static final CustomShieldType CUDGEL = new CustomShieldType("cudgel", it -> {
//    it.blockDamageReduction = 0.3f;
    it.onMeleeParry = context -> {
      context.attacker.addEffect(new MobEffectInstance(
        MineCellsStatusEffects.STUNNED, 30, 0, false, false, true
      ));
    };
    it.onMeleeBlock = context -> {
      context.attacker.addEffect(new MobEffectInstance(
        MineCellsStatusEffects.STUNNED, 5, 0, false, false, true
      ));
    };
  });

  public static final CustomShieldType RAMPART = new CustomShieldType("rampart", it -> {
//    it.blockDamageReduction = 0.85f;
    it.blockAngle = 100f;
    it.onMeleeParry = context -> {
      context.player().addEffect(new MobEffectInstance(
        MineCellsStatusEffects.PROTECTED, 30, 0, false, false, true
      ));
    };
  });

  public static final CustomShieldType ASSAULT = new CustomShieldType("assault", it -> {
//    it.blockDamageReduction = 0.6f;
    it.parryAngle = 360f;
//    it.cooldown = 60;
//    it.cooldownAfterParry = 20;
    it.onUse = context -> {
      var player = context.player();
      player.level().playSound(null, player.getX(), player.getY(), player.getZ(), MineCellsSounds.LEAPING_ZOMBIE_RELEASE, player.getSoundSource(), 1.0f, 1.0f);
      player.setDeltaMovement(player.getLookAngle()
        .multiply(0.5, 0.0, 0.5)
        .normalize()
        .scale(1.5)
        .add(0.0, 0.2, 0.0)
      );
      var stack = Blocks.AIR.asItem().getDefaultInstance();
      var mainHand = player.getMainHandItem();
      var offHand = player.getOffhandItem();

      if (mainHand.getItem() instanceof CustomShieldItem shield && shield.shieldType == it) {
        stack = mainHand;
      } else if (offHand.getItem() instanceof CustomShieldItem shield && shield.shieldType == it) {
        stack = offHand;
      }

      if (stack.isEmpty()) return;
      stack.hurtAndBreak(1, player, player.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
    };
    it.onHold = context -> {
      var user = context.player();
      if (context.useTicks() < 10) {
        var box = user.getBoundingBox().inflate(1.0);
        var entities = user.getCommandSenderWorld().getEntities(
          user,
          box,
          entity -> entity instanceof LivingEntity
        );
        entities.forEach(entity -> {
          ((LivingEntity) entity).knockback(0.5, entity.getX() - user.getX(), entity.getZ() - user.getZ());
          entity.hurt(user.level().damageSources().playerAttack(user), 8.0f);
        });
      }
    };
  });

  private static void applyBleedingAround(Player user, Vec3 pos) {
    var entities = user.level().getEntities(
      (net.minecraft.world.entity.Entity) null,
      AABB.ofSize(pos, 8, 8, 8),
      entity ->
        entity.distanceToSqr(pos) <= 16
          && entity != user
          && entity instanceof LivingEntity
    );
    entities.forEach(entity -> {
      ((LivingEntity) entity).addEffect(
        new MobEffectInstance(MineCellsStatusEffects.BLEEDING, 60, 1, false, false, true)
      );
    });
  }

  public static final CustomShieldType BLOOD = new CustomShieldType("blood", it -> {
    it.onParry = context -> {
      applyBleedingAround(context.player(), context.player().position());
    };

    it.onMeleeParry = context -> {
      applyBleedingAround(context.player(), context.attacker.position());
      context.attacker.addEffect(new MobEffectInstance(
        MineCellsStatusEffects.BLEEDING, 100, 2, false, false, true
      ));
    };
  });

  public static final CustomShieldType ICE = new CustomShieldType("ice", it -> {
    it.onMeleeParry = context -> {
      context.attacker.addEffect(new MobEffectInstance(
        MineCellsStatusEffects.FROZEN, 100, 0, false, false, true
      ));
    };
    it.onMeleeBlock = context -> {
      context.attacker.addEffect(new MobEffectInstance(
        MobEffects.MOVEMENT_SLOWDOWN, 30, 0, false, false, true
      ));
    };
    it.particle = ParticleTypes.SNOWFLAKE;
  });

  public static final CustomShieldType GREED = new CustomShieldType("greed", it -> {
    it.onMeleeParry = context -> {
      var serverWorld = (ServerLevel) context.player().level();
      var lootTable = serverWorld.getServer()
        .reloadableRegistries()
        .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, MineCells.createId("gameplay/greed_shield_parry")));

      if (lootTable == null) return;

      var attacker = context.attacker();

      var lootContext = new LootParams.Builder(serverWorld)
        .withParameter(LootContextParams.THIS_ENTITY, attacker)
        .withParameter(LootContextParams.ORIGIN, attacker.position())
        .withParameter(LootContextParams.DAMAGE_SOURCE, context.source())
        .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, context.player())
        .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, context.player())
        .create(LootContextParamSets.ENTITY);

      lootTable.getRandomItems(lootContext, stack -> {
        var item = new ItemEntity(serverWorld, attacker.getX(), attacker.getY() + attacker.getBbHeight() / 2.0, attacker.getZ(), stack);
        item.setPickUpDelay(20);
        serverWorld.addFreshEntity(item);
      });
    };
  });


  //#endregion

  //#region Class Definition
  private final ValueCalculator blockDamageReduction;
  private final ValueCalculator cooldown;
  private final ValueCalculator cooldownAfterParry;
  private final ValueCalculator parryDamage;

  private float blockAngle = 90f;
  private float parryAngle = 90f;
  private float parryTime = 5f;

  private ParticleOptions particle = null;

  private Consumer<ShieldUseContext> onUse = context -> {
  };
  private Consumer<DamageContext> onParry = context -> {
  };
  private Consumer<MeleeDamageContext> onMeleeParry = context -> {
  };
  private Consumer<RangedDamageContext> onRangedParry = context -> {
  };

  private Consumer<ShieldHoldContext> onHold = context -> {
  };
  private Consumer<DamageContext> onBlock = context -> {
  };
  private Consumer<MeleeDamageContext> onMeleeBlock = context -> {
  };
  private Consumer<RangedDamageContext> onRangedBlock = context -> {
  };

  public CustomShieldType(String name, Consumer<CustomShieldType> setup) {
    setup.accept(this);

    var base = "default".equals(name);

    blockDamageReduction = ValueCalculator.of(MineCells.createId("shields/" + name), "block_damage_reduction", base ? ctx -> 0.5 : DEFAULT.blockDamageReduction::calculate);
    cooldown = ValueCalculator.of(MineCells.createId("shields/" + name), "cooldown", base ? ctx -> 20.0 : DEFAULT.cooldown::calculate);
    cooldownAfterParry = ValueCalculator.of(MineCells.createId("shields/" + name), "cooldown_after_parry", base ? ctx -> 2.0 : DEFAULT.cooldownAfterParry::calculate);
    parryDamage = ValueCalculator.of(MineCells.createId("shields/" + name), "parry_damage", base ? ctx -> 6.0 : DEFAULT.parryDamage::calculate);
  }

  public float getBlockDamageReduction(ValueCalculatorContext context) {
    return (float) blockDamageReduction.calculate(context);
  }

  public float getBlockAngle() {
    return blockAngle;
  }

  public float getParryAngle() {
    return parryAngle;
  }

  public float getParryTime() {
    return parryTime + MineCells.COMMON_CONFIG.additionalParryTime();
  }

  public float getParryDamage(ValueCalculatorContext context) {
    return (float) parryDamage.calculate(context);
  }

  public ParticleOptions getParticle() {
    return particle;
  }

  public int getCooldown(ValueCalculatorContext context, boolean parried) {
    var calculator = parried ? cooldownAfterParry : cooldown;
    return (int) calculator.calculate(context);
  }

  public void onUse(ShieldUseContext context) {
    onUse.accept(context);
  }

  public void onParry(DamageContext context) {
    onParry.accept(context);
  }

  public void onMeleeParry(MeleeDamageContext context) {
    onMeleeParry.accept(context);
  }

  public void onRangedParry(RangedDamageContext context) {
    onRangedParry.accept(context);
  }

  public void onHold(ShieldHoldContext context) {
    onHold.accept(context);
  }

  public void onBlock(DamageContext context) {
    onBlock.accept(context);
  }

  public void onMeleeBlock(MeleeDamageContext context) {
    onMeleeBlock.accept(context);
  }

  public void onRangedBlock(RangedDamageContext context) {
    onRangedBlock.accept(context);
  }
  //#endregion

  //#region Context Classes
  public record ShieldUseContext(
    Player player
  ) {
  }

  public record ShieldHoldContext(
    Player player,
    int useTicks
  ) {
  }

  public record DamageContext(
    DamageSource source,
    Player player,
    float amount
  ) {
    public MeleeDamageContext toMelee(LivingEntity attacker) {
      return new MeleeDamageContext(source, player, attacker, amount);
    }

    public RangedDamageContext toRanged(LivingEntity attacker, Projectile projectile) {
      return new RangedDamageContext(source, player, attacker, projectile, amount);
    }
  }

  public record MeleeDamageContext(
    DamageSource source,
    Player player,
    LivingEntity attacker,
    float amount
  ) {
  }

  public record RangedDamageContext(
    DamageSource source,
    Player player,
    LivingEntity attacker,
    Projectile projectile,
    float amount
  ) {
  }
  //#endregion
}

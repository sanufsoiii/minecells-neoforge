package com.github.mim1q.minecells.item.weapon.bow;

import com.github.mim1q.minecells.entity.nonliving.projectile.CustomArrowEntity;
import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.LegacyUtil;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorContext;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorParameter;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import java.util.Optional;
import java.util.function.Predicate;

import static com.github.mim1q.minecells.item.MineCellsItemTags.*;


public class CustomBowItem extends ProjectileWeaponItem implements CustomArrowShooter {
  private final static int MAX_USE_TIME = 60 * 60 * 20;

  protected final CustomArrowType arrowType;
  protected final int maxProjectileCount;

  protected CustomBowItem(Properties settings, CustomArrowType arrowType, int maxProjectileCount) {
    super(settings);
    this.arrowType = arrowType;
    this.maxProjectileCount = maxProjectileCount;
  }

  public CustomBowItem(Properties settings, CustomArrowType arrowType) {
    this(settings, arrowType, 1);
  }

  @Override
  public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
    if (world.isClientSide) return;

    var ticks = getUseDuration(stack, user) - remainingUseTicks;

    if (ticks < getDrawTime(user, stack) || !user.isAlwaysTicking()) return;

    var loaded = loadMaxProjectiles(world, (Player) user, stack, user.getProjectile(stack), maxProjectileCount);
    setLoadedProjectiles(stack, loaded);
    shoot(world, user, stack);
    stack.hurtAndBreak(1, user, user.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
  }

  protected void shoot(Level world, LivingEntity user, ItemStack stack) {
    world.playSound(null, user.blockPosition(), MineCellsSounds.BOW_RELEASE, SoundSource.PLAYERS, 0.5f, 0.9f);

    var velocity = user.getViewVector(1f);
    spawnArrow(world, (Player) user, stack, velocity);
    setLoadedProjectiles(stack, 0);
  }

  protected CustomArrowEntity spawnArrow(Level world, Player user, ItemStack stack, Vec3 velocity) {
    var arrow = new CustomArrowEntity(world, user, arrowType, user.getEyePosition(), stack);
    var context = ValueCalculatorContext.create()
      .with(ValueCalculatorParameter.HOLDER, user)
      .with(ValueCalculatorParameter.HOLDER_STACK, stack);

    arrow.shoot(velocity.x(), velocity.y(), velocity.z(), arrowType.getSpeed(context), arrowType.getSpread(context));

    var flame = world.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(Enchantments.FLAME);
    var punch = world.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(Enchantments.PUNCH);

    var flameLevel = flame.map(it -> EnchantmentHelper.getItemEnchantmentLevel(it, stack)).orElse(0);
    var punchLevel = punch.map(it -> EnchantmentHelper.getItemEnchantmentLevel(it, stack)).orElse(0);

    if (flameLevel > 0) {
      arrow.igniteForSeconds(1000);
    }
//    arrow.setPunch(punchLevel, stack);
    world.addFreshEntity(arrow);
    return arrow;
  }

  public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
    var stack = user.getItemInHand(hand);
    var projectileStack = user.getProjectile(stack);
    var infinity = world.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(Enchantments.INFINITY);
    boolean hasInfinity = infinity.map(it -> EnchantmentHelper.getItemEnchantmentLevel(it, stack) > 0).orElse(false);
    var projectileNeeded = arrowType.getAmmoItem().isPresent();

    var hasProjectile = !projectileStack.isEmpty();

    if (hasProjectile || hasInfinity || !projectileNeeded) {
      world.playSound(null, user.blockPosition(), MineCellsSounds.BOW_CHARGE, SoundSource.PLAYERS, 0.5f, 0.8f);
      user.startUsingItem(hand);
      return InteractionResultHolder.consume(stack);
    }

    return InteractionResultHolder.fail(stack);
  }

  @Override
  public Predicate<ItemStack> getAllSupportedProjectiles() {
    return item -> arrowType.getAmmoItem()
      .map(arrow -> item.getItem() == arrow)
      .orElse(true);
  }

  protected final int loadMaxProjectiles(Level world, Player user, ItemStack bow, ItemStack arrow, int maxCount) {
    var infinity = world.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(Enchantments.INFINITY);
    var hasInfinity = infinity.map(it -> EnchantmentHelper.getItemEnchantmentLevel(it, bow) > 0).orElse(false);
    if (
      user.isCreative()
        || world.isClientSide
        || arrow.isEmpty()
        || arrowType.getAmmoItem().isEmpty()
        || hasInfinity
    ) {
      return maxCount;
    }

    for (int i = 0; i < maxCount; i++) {
      if (arrow.isEmpty()) {
        return i;
      }
      arrow.shrink(1);
    }
    return maxCount;
  }

  @Override
  public int getDefaultProjectileRange() {
    return 100;
  }

  @Override
  protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float speed, float divergence, float yaw, @Nullable LivingEntity target) {
  }

  @Override
  public UseAnim getUseAnimation(ItemStack stack) {
    return UseAnim.BOW;
  }

  @Override
  public int getUseDuration(ItemStack stack, LivingEntity user) {
    return MAX_USE_TIME;
  }

  public int getDrawTime(LivingEntity user, ItemStack stack) {
    var context = ValueCalculatorContext.create()
      .with(ValueCalculatorParameter.HOLDER, user)
      .with(ValueCalculatorParameter.HOLDER_STACK, stack);
    return arrowType.getDrawTime(context);
  }

  public float getFovMultiplier(Player player, ItemStack stack) {
    var multiplier = player.getTicksUsingItem() / (float) getDrawTime(player, stack);
    if (multiplier > 1.0F) {
      multiplier = 1.0F;
    } else {
      multiplier *= multiplier;
    }
    return 1.0f - multiplier * 0.15f;
  }

  // Fabric: FabricItem#canBeEnchantedWith(stack, enchantment, EnchantingContext).
  // ACCEPTABLE context (anvil, commands) -> supportsEnchantment; PRIMARY context (enchanting table) -> isPrimaryItemFor.
  private static boolean isExtraBowEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
    var enchantId = enchantment.unwrapKey().orElseThrow();
    return enchantId == Enchantments.INFINITY && stack.is(BOWS_ACCEPTING_INFINITY)
      || enchantId == Enchantments.PUNCH && stack.is(BOWS_ACCEPTING_PUNCH)
      || enchantId == Enchantments.POWER && stack.is(BOWS_ACCEPTING_POWER)
      || enchantId == Enchantments.FLAME && stack.is(BOWS_ACCEPTING_FLAME)
      || enchantId == Enchantments.QUICK_CHARGE && stack.is(BOWS_ACCEPTING_QUICK_CHARGE);
  }

  @Override
  public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
    if (isExtraBowEnchantment(stack, enchantment)) {
      return true;
    }
    return super.supportsEnchantment(stack, enchantment);
  }

  @Override
  public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
    if (isExtraBowEnchantment(stack, enchantment)) {
      return true;
    }
    return super.isPrimaryItemFor(stack, enchantment);
  }

  public static int getLoadedProjectiles(ItemStack bow) {
    var bowItem = (CustomBowItem) bow.getItem();
    return bowItem.maxProjectileCount == 1 ? 1 : LegacyUtil.getOrCreateNbt(bow).getInt("LoadedProjectiles");
  }

  public static void setLoadedProjectiles(ItemStack bow, int count) {
    var bowItem = (CustomBowItem) bow.getItem();
    if (bowItem.maxProjectileCount == 1) return;
    var nbt = LegacyUtil.getOrCreateNbt(bow);
    nbt.putInt("LoadedProjectiles", count);
    LegacyUtil.writeNbt(bow, nbt);
  }

  @Override
  public CustomArrowType getArrowType() {
    return arrowType;
  }
}

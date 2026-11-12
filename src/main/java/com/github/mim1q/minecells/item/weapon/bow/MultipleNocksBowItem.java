package com.github.mim1q.minecells.item.weapon.bow;

import com.github.mim1q.minecells.registry.MineCellsSounds;
import com.github.mim1q.minecells.util.MathUtils;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorContext;
import dev.mim1q.gimm1q.valuecalculators.parameters.ValueCalculatorParameter;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import static com.github.mim1q.minecells.registry.MineCellsItems.CELL_INFUSED_STEEL;


public class MultipleNocksBowItem extends CustomBowItem {
  public MultipleNocksBowItem(Properties settings) {
    super(settings, CustomArrowType.MULTIPLE_NOCKS, 3);
  }

  @Override
  protected void shoot(Level world, LivingEntity user, ItemStack stack) {
    world.playSound(null, user.blockPosition(), MineCellsSounds.BOW_RELEASE, SoundSource.PLAYERS, 0.7f, 0.9f);

    var context = ValueCalculatorContext.create()
      .with(ValueCalculatorParameter.HOLDER, user)
      .with(ValueCalculatorParameter.HOLDER_STACK, stack);
    var velocity = user.getViewVector(1f).scale(arrowType.getSpeed(context));
    var angle = 15;
    var loaded = getLoadedProjectiles(stack);

    for (int i = 0; i < loaded; i++) {
      spawnArrow(world, (Player) user, stack, velocity.yRot(MathUtils.radians(angle)));
      angle -= 15;
    }

    setLoadedProjectiles(stack, 0);
  }

  @Override
  public boolean isValidRepairItem(ItemStack stack, ItemStack ingredient) {
    return ingredient.is(CELL_INFUSED_STEEL);
  }
}

package com.github.mim1q.minecells.compat.emi;

import com.github.mim1q.minecells.util.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public record EmiBlockIngredient(
  BlockState state
) implements EmiIngredient {
  @Override
  public List<EmiStack> getEmiStacks() {
    return List.of(EmiStack.of(state.getBlock()));
  }

  @Override
  public EmiIngredient copy() {
    return new EmiBlockIngredient(state);
  }

  @Override
  public long getAmount() {
    return 0;
  }

  @Override
  public EmiIngredient setAmount(long amount) {
    return this;
  }

  @Override
  public float getChance() {
    return 1f;
  }

  @Override
  public EmiIngredient setChance(float chance) {
    return this;
  }

  @Override
  public void render(GuiGraphics draw, int x, int y, float delta, int flags) {
    var matrices = draw.pose();
    var blockRenderer = Minecraft.getInstance().getBlockRenderer();
    var model = blockRenderer.getBlockModel(state);

    matrices.pushPose();

    matrices.translate(x + 8, y + 8, 200);
    matrices.scale(10, -10, 10);
    matrices.mulPose(Axis.XP.rotationDegrees(30f));
    matrices.mulPose(Axis.YP.rotationDegrees(-45f));

    RenderUtils.renderBakedModel(
      model,
      RandomSource.create(),
      0xF000F0,
      matrices,
      draw.bufferSource().getBuffer(RenderType.cutout())
    );

    matrices.popPose();
  }

  @Override
  public List<ClientTooltipComponent> getTooltip() {
    ItemStack stack = state.getBlock().asItem().getDefaultInstance();
    var tooltip = Screen.getTooltipFromItem(Minecraft.getInstance(), stack);
    return tooltip.stream().map(it -> ClientTooltipComponent.create(it.getVisualOrderText())).toList();
  }
}

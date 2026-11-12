package com.github.mim1q.minecells.client.gui.toast;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.recipe.CellForgeRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;


public class CellCrafterRecipeToast implements Toast {
  private static final ResourceLocation TEXTURE = MineCells.createId("textures/gui/toast/background.png");
  private final CellForgeRecipe recipe;

  public CellCrafterRecipeToast(CellForgeRecipe recipe) {
    this.recipe = recipe;
  }

  @Override
  public Visibility render(GuiGraphics context, ToastComponent manager, long time) {
    var textRenderer = Minecraft.getInstance().font;

    context.blit(
      TEXTURE,
      0, 0,
      0, 0,
      160, 32
    );
    context.drawString(textRenderer, Component.translatable("toast.minecells.recipe_unlocked"), 30, 5, 0xffee4d, true);
    context.drawString(textRenderer, recipe.getResultItem(null).getHoverName(), 30, 15, 0xffffff, true);
    context.renderItem(recipe.getResultItem(null).copyWithCount(1), 8, 6);

    return time > 5000 ? Visibility.HIDE : Visibility.SHOW;
  }
}

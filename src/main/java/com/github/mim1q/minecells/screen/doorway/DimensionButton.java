package com.github.mim1q.minecells.screen.doorway;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.dimension.MineCellsDimension;
import io.wispforest.owo.ui.component.ButtonComponent;
import io.wispforest.owo.ui.core.CursorStyle;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import io.wispforest.owo.ui.core.Sizing;
import java.util.ArrayList;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class DimensionButton extends ButtonComponent {
  private boolean isSelected;
  private final boolean locked;

  protected DimensionButton(MineCellsDimension dimension, Consumer<ButtonComponent> onPress, boolean locked) {
    super(Component.empty(), locked ? b -> {
    } : onPress);
    this.locked = locked;

    var texture = MineCells.createId("textures/gui/doorway_selection/dimension/" + dimension.key.location().getPath() + ".png");
    this.renderer(new com.github.mim1q.minecells.screen.doorway.DimensionButton.Renderer(texture));

    var tooltips = new ArrayList<Component>();
    tooltips.add(Component.translatable(dimension.translationKey).withStyle(it -> it.withBold(true).withColor(dimension.getColor())));
    if (dimension == MineCellsDimension.BLACK_BRIDGE || dimension == MineCellsDimension.INSUFFERABLE_CRYPT) {
      tooltips.add(Component.translatable("gui.minecells.doorway_selection.boss").withStyle(it -> it.withColor(ChatFormatting.RED)));
    }
    if (locked) {
      tooltips.add(Component.translatable("gui.minecells.doorway_selection.locked").withStyle(ChatFormatting.GRAY));
      dimension.getRequirements().forEach(
        it -> tooltips.add(it.getTooltip().copy().withStyle(style -> style.withColor(ChatFormatting.GRAY)))
      );
    }
    tooltip(tooltips);

    this.sizing(Sizing.fixed(32), Sizing.fixed(32));
  }

  @Override
  public CursorStyle cursorStyle() {
    return locked ? CursorStyle.NONE : super.cursorStyle();
  }

  @Override
  public boolean isHoveredOrFocused() {
    return super.isHoveredOrFocused() || isSelected;
  }


  @Override
  public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
    super.renderWidget(context, mouseX, mouseY, delta);
  }

  public void setSelected(boolean selected) {
    this.isSelected = selected;
  }

  public record Renderer(
    ResourceLocation texture
  ) implements ButtonComponent.Renderer {
    @Override
    public void draw(OwoUIDrawContext context, ButtonComponent button, float delta) {
      var v = 32;
      if (!button.active() || button instanceof DimensionButton dimButton && dimButton.locked) v = 0;
      else if (button.isHoveredOrFocused()) v = 64;
      context.blit(texture, button.x() + 4, button.y() + 4, 0, v, 32, 32, 32, 96);
    }
  }
}

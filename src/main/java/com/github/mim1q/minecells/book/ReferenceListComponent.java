package com.github.mim1q.minecells.book;

import vazkii.patchouli.api.IComponentRenderContext;
import vazkii.patchouli.api.ICustomComponent;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.client.book.BookEntry;
import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.client.book.gui.button.GuiButtonEntry;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

@SuppressWarnings("unused")
public class ReferenceListComponent implements ICustomComponent {
  private IVariable content;

  private transient GuiBook bookGui = null;
  private final transient Map<Integer, String> titles = new HashMap<>();
  private final transient List<ResourceLocation> referencesList = new ArrayList<>();
  private static List<BookEntry> entries = new ArrayList<>();

  private transient int y = 0;
  private transient int x = 0;
  private transient int pageNum = 0;
  private static final ArrayList<Button> buttons = new ArrayList<>();

  @Override
  public void build(int componentX, int componentY, int pageNum) {
    entries.clear();
    y = componentY;
    x = componentX;
    this.pageNum = pageNum;
  }

  @Override
  public void onDisplayed(IComponentRenderContext context) {
    if (context.getGui() instanceof GuiBook) {
      bookGui = (GuiBook) context.getGui();
    }

    entries = referencesList.stream()
      .map(it -> bookGui.book.getContents().entries.get(it))
      .filter(Objects::nonNull)
      .collect(Collectors.toCollection(ArrayList::new));

    int buttonY = y + 5;
    for (var i = 0; i < entries.size(); i++) {
      if (titles.get(i) != null) {
        buttonY += 20;
      }
      var entry = entries.get(i);
      var guiButton = new GuiButtonEntry(bookGui, x, buttonY, entry, (button) -> {
        context.navigateToEntry(entry.getId(), 0, false);
      });
      context.addWidget(guiButton, pageNum);
      buttons.add(guiButton);
      buttonY += 10;
    }
  }

  @Override
  public void render(GuiGraphics graphics, IComponentRenderContext context, float pticks, int mouseX, int mouseY) {
    var spaceAtomic = new AtomicInteger(-3);
    var textRenderer = Minecraft.getInstance().font;
    titles.forEach((key, value) -> {
      var space = spaceAtomic.getAndAdd(20);
      graphics.drawString(textRenderer, Component.translatable(value), x, y + space + key * 10, 0x404040, false);
    });
  }



  @Override
  public void onVariablesAvailable(UnaryOperator<IVariable> lookup, HolderLookup.Provider registries) {
    var tempList = lookup.apply(content)
      .asList(registries)
      .stream()
      .map(IVariable::asString)
      .toList();

    var i = 0;
    for (var entry : tempList) {
      if (entry.startsWith("# ")) {
        titles.put(i, entry.substring(2));
      } else {
        referencesList.add(ResourceLocation.parse(entry));
        i++;
      }
    }
  }

  public static void clearButtons() {
    var screen = Minecraft.getInstance().screen;
    if (screen instanceof GuiBook book) {
      book.removeDrawablesIn(buttons);
      buttons.clear();
    }
  }
}

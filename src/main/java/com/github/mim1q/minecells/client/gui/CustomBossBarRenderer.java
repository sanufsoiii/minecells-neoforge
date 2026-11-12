package com.github.mim1q.minecells.client.gui;

import com.github.mim1q.minecells.MineCells;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.BossEvent;

public class CustomBossBarRenderer {
  private static final ResourceLocation TEXTURE = MineCells.createId("textures/gui/boss_bars.png");
  private static final String CONJUNCTIVIUS_KEY = "entity.minecells.conjunctivius";
  private static final String CONCIERGE_KEY = "entity.minecells.concierge";
  private static final int TEXTURE_SIZE = 256;

  public static boolean renderCustomBossBar(GuiGraphics context, int x, int y, BossEvent bossBar) {
    if (bossBar.getName().getContents() instanceof TranslatableContents translatable) {
      var key = translatable.getKey();
      if (!key.startsWith("entity.minecells.")) return false;

      return switch (key) {
        case CONJUNCTIVIUS_KEY -> {
          if (bossBar instanceof ConjunctiviusClientBossBar conjuBar) {
            renderConjunctiviusTentacles(
              context, x, y, conjuBar.getTentacleCount(), conjuBar.getMaxTentacleCount()
            );
          }
          yield renderBossBar(context, x, y, bossBar, 0);
        }

        case CONCIERGE_KEY -> renderBossBar(context, x, y, bossBar, 1);
        default -> false;
      };
    }

    return false;
  }

  private static boolean renderBossBar(GuiGraphics context, int x, int y, BossEvent bossBar, int verticalIndex) {
    var u = 0;
    var v = verticalIndex * 64;

    context.blit(TEXTURE, x, y, u, v, 208, 32, TEXTURE_SIZE, TEXTURE_SIZE);
    var width = 14 + (int) (180 * bossBar.getProgress());
    context.blit(TEXTURE, x, y, u, v + 32, width, 32, TEXTURE_SIZE, TEXTURE_SIZE);

    return true;
  }

  private static void renderConjunctiviusTentacles(GuiGraphics context, int x, int y, int count, int maxCount) {
    var uAlive = 208;
    var uDead = 224;
    var v = 0;

    var currentX = (int) (x + 104 - (maxCount * 4.5f));
    for (var i = 0; i < maxCount; ++i) {
      if (i < count) {
        context.blit(TEXTURE, currentX, y + 24, uAlive, v, 8, 16, TEXTURE_SIZE, TEXTURE_SIZE);
      } else {
        context.blit(TEXTURE, currentX, y + 24, uDead, v, 8, 16, TEXTURE_SIZE, TEXTURE_SIZE);
      }

      currentX += 9;
    }

  }

  public static Component getCustomBossBarName(Component text) {
    if (text.getContents() instanceof TranslatableContents translatable) {
      var key = translatable.getKey();
      if (!key.startsWith("entity.minecells.")) return text;

      return switch (key) {
        case CONJUNCTIVIUS_KEY -> text.copy().withStyle(it -> it.withBold(true).withColor(0xDF5FE2));
        case CONCIERGE_KEY -> text.copy().withStyle(it -> it.withBold(true).withColor(0xF8af0C));
        default -> text;
      };
    }
    return text;
  }
}

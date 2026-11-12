package com.github.mim1q.minecells.registry;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.screen.cellcrafter.CellCrafterScreenHandler;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class MineCellsScreenHandlerTypes {
  public static final MenuType<CellCrafterScreenHandler> CELL_FORGE_SCREEN_HANDLER = registerScreenHandler("cell_forge", CellCrafterScreenHandler::new);

  private static <T extends AbstractContainerMenu> MenuType<T> registerScreenHandler(String path, MenuType.MenuSupplier<T> factory) {
    return Registry.register(BuiltInRegistries.MENU, MineCells.createId(path), new MenuType<>(factory, FeatureFlags.VANILLA_SET));
  }

  public static void init() { }
}

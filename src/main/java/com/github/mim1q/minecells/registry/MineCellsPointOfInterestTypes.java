package com.github.mim1q.minecells.registry;

import com.github.mim1q.minecells.MineCells;
import com.google.common.collect.ImmutableSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.village.poi.PoiType;

public class MineCellsPointOfInterestTypes {
  public static final PoiType KINGDOM_PORTAL = Registry.register(
    BuiltInRegistries.POINT_OF_INTEREST_TYPE,
    MineCells.createId("kingdom_portal"),
    // Same as Fabric's PointOfInterestHelper: all states of the block, ticketCount 1, searchDistance 1.
    // NeoForge maps block states to the PoiType through its registry callback.
    new PoiType(ImmutableSet.copyOf(MineCellsBlocks.KINGDOM_PORTAL_CORE.getStateDefinition().getPossibleStates()), 1, 1)
  );

  public static void init() { }
}

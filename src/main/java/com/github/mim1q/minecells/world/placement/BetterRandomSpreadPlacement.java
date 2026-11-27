package com.github.mim1q.minecells.world.placement;

import com.github.mim1q.minecells.world.feature.MineCellsStructurePlacementTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import java.util.List;
import java.util.Optional;

/**
 * Random-spread placement with Mine Cells' extra options.
 *
 * <p>It intentionally extends {@link RandomSpreadStructurePlacement} instead of {@link StructurePlacement}:
 * vanilla {@code /locate} and third-party structure-control mods (Structurify, C2ME, structure layout
 * optimizer, Sparse Structures, ...) only process instances of the vanilla random-spread type. When this
 * class extended {@code StructurePlacement} directly, those systems silently ignored Mine Cells structure
 * sets, which made the next-area portal and the elevators impossible to locate or even stopped the
 * structures from generating. Extending the vanilla type keeps the custom salt/spacing/frequency logic
 * while making the placement visible to them.
 */
public class BetterRandomSpreadPlacement extends RandomSpreadStructurePlacement {
  public static final MapCodec<BetterRandomSpreadPlacement> CODEC = RecordCodecBuilder.mapCodec(
    instance -> instance.group(
      Vec3i.offsetCodec(16).optionalFieldOf("locate_offset", Vec3i.ZERO).forGetter(it -> it.locateOffset()),
      Codec.floatRange(0.0F, 1.0F).optionalFieldOf("frequency", 1.0F).forGetter(it -> it.actualFrequency),
      ExtraCodecs.NON_NEGATIVE_INT.fieldOf("salt").forGetter(it -> it.salt()),
      BetterExclusionZone.CODEC.listOf().optionalFieldOf("exclusion_zones", List.of()).forGetter(BetterRandomSpreadPlacement::getExclusionZones),
      // Using the minecells prefix as a workaround for Sparse Structures...
      ExtraCodecs.NON_NEGATIVE_INT.fieldOf("minecells_spacing").forGetter(BetterRandomSpreadPlacement::spacing),
      ExtraCodecs.NON_NEGATIVE_INT.fieldOf("minecells_separation").forGetter(BetterRandomSpreadPlacement::separation),
      RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR).forGetter(BetterRandomSpreadPlacement::spreadType)
    ).apply(instance, BetterRandomSpreadPlacement::new)
  );

  private final List<BetterExclusionZone> exclusionZones;
  private final float actualFrequency;

  private BetterRandomSpreadPlacement(
    Vec3i locateOffset,
    float frequency,
    int salt,
    List<BetterExclusionZone> exclusionZones,
    int spacing,
    int separation,
    RandomSpreadType spreadType
  ) {
    super(
      locateOffset,
      FrequencyReductionMethod.DEFAULT,
      1.0F,
      salt,
      Optional.empty(),
      spacing,
      separation,
      spreadType
    );
    this.exclusionZones = exclusionZones;
    this.actualFrequency = frequency;
  }

  private List<BetterExclusionZone> getExclusionZones() {
    return exclusionZones;
  }

  @Override
  public boolean isStructureChunk(ChunkGeneratorStructureState calculator, int chunkX, int chunkZ) {
    var result = super.isStructureChunk(calculator, chunkX, chunkZ);
    WorldgenRandom chunkRandom = new WorldgenRandom(new LegacyRandomSource(0L));
    chunkRandom.setLargeFeatureSeed(calculator.getLevelSeed() + salt(), chunkX, chunkZ);
    return result
      && chunkRandom.nextFloat() <= actualFrequency
      && exclusionZones.stream().noneMatch(zone -> zone.shouldExclude(calculator, chunkX, chunkZ));
  }

  @Override
  public StructurePlacementType<?> type() {
    return MineCellsStructurePlacementTypes.BETTER_RANDOM_SPREAD;
  }

  private static class BetterExclusionZone {
    public static final Codec<BetterExclusionZone> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
        RegistryFileCodec.create(Registries.STRUCTURE_SET, StructureSet.DIRECT_CODEC, false).fieldOf("other_set").forGetter(it -> it.otherSet),
        Codec.intRange(1, 32).fieldOf("chunk_count").forGetter(it -> it.chunkCount)
      ).apply(instance, BetterExclusionZone::new)
    );

    private final Holder<StructureSet> otherSet;
    private final int chunkCount;

    public BetterExclusionZone(Holder<StructureSet> registryEntry, int i) {
      this.otherSet = registryEntry;
      this.chunkCount = i;
    }

    boolean shouldExclude(ChunkGeneratorStructureState calculator, int x, int z) {
      return calculator.hasStructureChunkInRange(this.otherSet, x, z, this.chunkCount);
    }
  }
}

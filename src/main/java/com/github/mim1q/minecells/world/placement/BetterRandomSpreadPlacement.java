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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import java.util.List;
import java.util.Optional;

public class BetterRandomSpreadPlacement extends StructurePlacement {
  public static final MapCodec<BetterRandomSpreadPlacement> CODEC = RecordCodecBuilder.mapCodec(
    instance -> instance.group(
      Vec3i.offsetCodec(16).optionalFieldOf("locate_offset", Vec3i.ZERO).forGetter(BetterRandomSpreadPlacement::locateOffset),
      Codec.floatRange(0.0F, 1.0F).optionalFieldOf("frequency", 1.0F).forGetter(BetterRandomSpreadPlacement::frequency),
      ExtraCodecs.NON_NEGATIVE_INT.fieldOf("salt").forGetter(BetterRandomSpreadPlacement::salt),
      BetterExclusionZone.CODEC.listOf().optionalFieldOf("exclusion_zones", List.of()).forGetter(BetterRandomSpreadPlacement::getExclusionZones),
      // Using the minecells prefix as a workaround for Sparse Structures...
      ExtraCodecs.NON_NEGATIVE_INT.fieldOf("minecells_spacing").forGetter(it -> it.spacing),
      ExtraCodecs.NON_NEGATIVE_INT.fieldOf("minecells_separation").forGetter(it -> it.separation),
      RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR).forGetter(it -> it.spreadType)
    ).apply(instance, BetterRandomSpreadPlacement::new)
  );

  private final List<BetterExclusionZone> exclusionZones;
  private final float actualFrequency;
  private final int spacing;
  private final int separation;
  private final RandomSpreadType spreadType;

  private BetterRandomSpreadPlacement(
    Vec3i locateOffset,
    float frequency,
    int salt,
    List<BetterExclusionZone> exclusionZones,
    int spacing,
    int separation,
    RandomSpreadType spreadType
  ) {
    super(locateOffset, FrequencyReductionMethod.DEFAULT, 1F, salt, Optional.empty());
    this.exclusionZones = exclusionZones;
    this.actualFrequency = frequency;
    this.spacing = spacing;
    this.separation = separation;
    this.spreadType = spreadType;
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

  // copied over from the vanilla RandomSpreadStructurePlacement to prevent mods that tweak the vanilla behavior
  // from breaking this custom structure placement
  // region Copied
  public ChunkPos getStartChunk(long seed, int chunkX, int chunkZ) {
    int i = Math.floorDiv(chunkX, this.spacing);
    int j = Math.floorDiv(chunkZ, this.spacing);
    WorldgenRandom chunkRandom = new WorldgenRandom(new LegacyRandomSource(0L));
    chunkRandom.setLargeFeatureWithSalt(seed, i, j, this.salt());
    int k = this.spacing - this.separation;
    int l = this.spreadType.evaluate(chunkRandom, k);
    int m = this.spreadType.evaluate(chunkRandom, k);
    return new ChunkPos(i * this.spacing + l, j * this.spacing + m);
  }

  @Override
  protected boolean isPlacementChunk(ChunkGeneratorStructureState calculator, int chunkX, int chunkZ) {
    ChunkPos chunkPos = this.getStartChunk(calculator.getLevelSeed(), chunkX, chunkZ);
    return chunkPos.x == chunkX && chunkPos.z == chunkZ;
  }
  // endregion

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

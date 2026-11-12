package com.github.mim1q.minecells.data.spawner_runes;

import com.github.mim1q.minecells.MineCells;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;

public record SpawnerRuneData(
  float cooldown,
  float spawnDistance,
  float playerDistance,
  List<Pool> pools
) {
  public static final Codec<SpawnerRuneData> CODEC = RecordCodecBuilder.create(instance ->
    instance.group(
      Codec.FLOAT.optionalFieldOf("cooldown", 0F).forGetter(SpawnerRuneData::cooldown),
      Codec.FLOAT.optionalFieldOf("spawnDistance", 0F).forGetter(SpawnerRuneData::spawnDistance),
      Codec.FLOAT.fieldOf("playerDistance").forGetter(SpawnerRuneData::playerDistance),
      Pool.CODEC.listOf().fieldOf("pools").forGetter(SpawnerRuneData::pools)
    ).apply(instance, SpawnerRuneData::new)
  );

  public List<EntitySpawnData> getSelectedEntities(RandomSource random) {
    var entities = new ArrayList<EntitySpawnData>();
    for (var pool : pools) {
      entities.addAll(pool.getSelectedEntities(random));
    }
    return entities;
  }

  private record Pool(
    IntProvider rolls,
    List<Entry> entries
  ) {
    private static final Codec<Pool> CODEC = RecordCodecBuilder.create(instance ->
      instance.group(
        IntProvider.NON_NEGATIVE_CODEC.fieldOf("rolls").forGetter(Pool::rolls),
        Entry.CODEC.listOf().fieldOf("entries").forGetter(Pool::entries)
      ).apply(instance, Pool::new)
    );

    private List<EntitySpawnData> getSelectedEntities(RandomSource random) {
      int weightSum = entries.stream().map(e -> e.weight).reduce(Integer::sum).orElse(1);
      var count = rolls.sample(random);
      var entities = new ArrayList<EntitySpawnData>();
      for (int i = 0; i < count; i++) {
        entities.add(chooseEntity(weightSum, random));
      }
      return entities;
    }

    private EntitySpawnData chooseEntity(int weightSum, RandomSource random) {
      var randomWeight = random.nextInt(weightSum);

      for (var entry : entries) {
        randomWeight -= entry.weight;
        if (randomWeight < 0) {
          return new EntitySpawnData(entry.entityType, entry.attributeOverrides, entry.nbt);
        }
      }
      return null;
    }
  }

  private static class Entry {
    private final int weight;
    private final EntityType<?> entityType;
    private final Map<String, Double> attributeMap;
    public final Map<Attribute, Double> attributeOverrides;
    public final CompoundTag nbt = new CompoundTag();

    private Entry(int weight, String entityType, Map<String, Double> attributeOverrides, CompoundTag nbt) {
      this.weight = weight;
      this.entityType = entityType == null ? null : BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.tryParse(entityType));
      this.attributeMap = attributeOverrides;
      this.attributeOverrides = attributeOverrides
        .entrySet()
        .stream()
        .map(entry -> {
            var attribute = BuiltInRegistries.ATTRIBUTE.get(ResourceLocation.tryParse(entry.getKey()));
            if (attribute == null) {
              MineCells.LOGGER.warn("Unknown attribute in Spawner Rune data: " + entry.getKey());
              return null;
            }
            return Map.entry(
              attribute,
              entry.getValue()
            );
          }
        )
        .filter(Objects::nonNull)
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
      this.nbt.merge(nbt);
    }

    private static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance ->
      instance.group(
        Codec.INT.optionalFieldOf("weight", 1).forGetter(e -> e.weight),
        Codec.STRING.optionalFieldOf("entity", null).forGetter(e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.entityType).toString()),
        Codec.unboundedMap(Codec.STRING, Codec.DOUBLE).optionalFieldOf("attributes", Map.of()).forGetter(e -> e.attributeMap),
        CompoundTag.CODEC.optionalFieldOf("nbt", new CompoundTag()).forGetter(e -> e.nbt)
      ).apply(instance, Entry::new)
    );
  }

  public record EntitySpawnData(
    EntityType<?> entityType,
    Map<Attribute, Double> attributeOverrides,
    CompoundTag nbt
  ) {
  }
}

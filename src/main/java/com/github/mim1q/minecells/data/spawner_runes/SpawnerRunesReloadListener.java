package com.github.mim1q.minecells.data.spawner_runes;

import com.github.mim1q.minecells.MineCells;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SpawnerRunesReloadListener implements SimpleSynchronousResourceReloadListener {
  private final Map<ResourceLocation, SpawnerRuneData> data = new HashMap<>();

  @Override
  public ResourceLocation getFabricId() {
    return MineCells.createId("spawner_runes");
  }

  @Override
  public void onResourceManagerReload(ResourceManager manager) {
    data.clear();
    MineCells.LOGGER.info("Reloading Spawner Rune data...");
    var resources = manager.listResources("spawner_runes", id -> id.getPath().endsWith(".json"));
    resources.forEach((id, resource) -> {
      try (var stream = resource.open()) {
        addResource(
          ResourceLocation.fromNamespaceAndPath(
            id.getNamespace(),
            id.getPath().replace(".json", "").replace("spawner_runes/", "")),
          stream
        );
      } catch (IOException e) {
        MineCells.LOGGER.error("Failed to read resource: {}", id.toString(), e);
      }
    });
  }

  public SpawnerRuneData get(ResourceLocation id) {
    return data.getOrDefault(id, null);
  }

  public SpawnerRuneData get(String id) {
    return get(ResourceLocation.tryParse(id));
  }

  private void addResource(ResourceLocation id, InputStream stream) {
    SpawnerRuneData.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(new InputStreamReader(stream)))
      .resultOrPartial(it -> MineCells.LOGGER.error("Failed to parse spawner rune data {}: {}", id, it))
      .ifPresent(result -> data.put(id, result));
  }

  public List<ResourceLocation> getIds() {
    return List.copyOf(data.keySet());
  }
}

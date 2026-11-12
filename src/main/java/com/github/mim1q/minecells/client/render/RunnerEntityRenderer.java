package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.feature.GlowFeatureRenderer;
import com.github.mim1q.minecells.client.render.model.RunnerEntityModel;
import com.github.mim1q.minecells.entity.RunnerEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class RunnerEntityRenderer extends MineCellsEntityRenderer<RunnerEntity, RunnerEntityModel> {

  public static ResourceLocation TEXTURE = MineCells.createId("textures/entity/runner/runner.png");
  public static ResourceLocation GLOW_TEXTURE = MineCells.createId("textures/entity/runner/runner_glow.png");

  public RunnerEntityRenderer(EntityRendererProvider.Context context) {
    super(context, new RunnerEntityModel(context.bakeLayer(MineCellsRenderers.RUNNER_LAYER)), 0.4f);
    addLayer(new GlowFeatureRenderer<>(this, GLOW_TEXTURE));
  }

  @Override
  public ResourceLocation getTextureLocation(RunnerEntity entity) {
    return TEXTURE;
  }
}

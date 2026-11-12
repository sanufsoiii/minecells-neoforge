package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.MineCellsClient;
import com.github.mim1q.minecells.client.render.feature.GlowFeatureRenderer;
import com.github.mim1q.minecells.client.render.model.ProtectorEntityModel;
import com.github.mim1q.minecells.entity.ProtectorEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import com.github.mim1q.minecells.util.RenderUtils;
import com.github.mim1q.minecells.util.RenderUtils.VertexCoordinates;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class ProtectorEntityRenderer extends MineCellsEntityRenderer<ProtectorEntity, ProtectorEntityModel> {

  private static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/protector/protector.png");
  private static final ResourceLocation GLOW_TEXTURE = MineCells.createId("textures/entity/protector/protector_glow.png");
  private static final ResourceLocation CONNECTION_TEXTURE = MineCells.createId("textures/misc/electric_arch.png");
  private static final RenderType CONNECTION_LAYER = RenderType.entityCutout(CONNECTION_TEXTURE);

  public ProtectorEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx, new ProtectorEntityModel(ctx.bakeLayer(MineCellsRenderers.PROTECTOR_LAYER)), 0.35F);
    if (MineCellsClient.CLIENT_CONFIG.rendering().protectorGlow) {
      this.addLayer(new GlowFeatureRenderer<>(this, GLOW_TEXTURE));
    }
  }

  @Override
  public void render(ProtectorEntity mobEntity, float f, float g, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i) {
    super.render(mobEntity, f, g, matrixStack, vertexConsumerProvider, i);
    PoseStack.Pose entry = matrixStack.last();

    if (mobEntity.isActive()) {
      for (Entity e : mobEntity.trackedEntities) {
        renderConnection(
          vertexConsumerProvider.getBuffer(CONNECTION_LAYER),
          entry,
          new Vec3(0.0D, 1.25D, 0.0D),
          e.position().subtract(mobEntity.position()).add(0.0D, e.getBbHeight() * 0.5D, 0.0D),
          (e.tickCount) % 8,
          i
        );
      }
    }
  }

  protected void renderConnection(VertexConsumer vertexConsumer, PoseStack.Pose entry, Vec3 p0, Vec3 p1, int frame, int light) {
    float x0 = (float) p0.x;
    float y0 = (float) p0.y;
    float z0 = (float) p0.z;
    float x1 = (float) p1.x;
    float y1 = (float) p1.y;
    float z1 = (float) p1.z;

    float dx = x1 - x0;
    float dy = y1 - y0;
    float dz = z1 - z0;

    dx = dx == 0 ? 0.001F : dx;

    float dHorizontal = Mth.sqrt(dx * dx + dz * dz);
    float length = Mth.sqrt(dHorizontal * dHorizontal + dy * dy);

    float offset = 0.5F;

    float yOffset = offset * (dHorizontal / length);
    float xOffset = offset * (dy / length) * (dx / dHorizontal);
    float zOffset = offset * (dy / length) * (dz / dHorizontal);

    float v0 = frame * 0.125F;
    float v1 = v0 + 0.125F;

    VertexCoordinates[] vertices = {
      new VertexCoordinates(x0 + xOffset, y0 - yOffset, z0 + zOffset, 0.0F, v1),
      new VertexCoordinates(x1 + xOffset, y1 - yOffset, z1 + zOffset, 1.0F, v1),
      new VertexCoordinates(x1 - xOffset, y1 + yOffset, z1 - zOffset, 1.0F, v0),
      new VertexCoordinates(x0 - xOffset, y0 + yOffset, z0 - zOffset, 0.0F, v0),
    };

    int[] indices = {0, 1, 2, 3, 3, 2, 1, 0};
    for (int i : indices) {
      RenderUtils.produceVertex(vertexConsumer, entry, 0xF0, vertices[i].x, vertices[i].y, vertices[i].z, vertices[i].u, vertices[i].v, 255);
    }
  }

  @Override
  public ResourceLocation getTextureLocation(ProtectorEntity entity) {
    return TEXTURE;
  }
}

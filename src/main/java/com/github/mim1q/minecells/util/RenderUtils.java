package com.github.mim1q.minecells.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;

public class RenderUtils {
  public static void produceVertex(VertexConsumer vertexConsumer, PoseStack.Pose entry, int light, float x, float y, float z, float textureU, float textureV, int alpha) {
    vertexConsumer.addVertex(entry, x, y, z).setColor(255, 255, 255, alpha).setUv(textureU, textureV).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(entry, 0.0F, 1.0F, 0.0F);
  }

  public static void produceVertex(VertexConsumer vertexConsumer, PoseStack.Pose entry, int light, int argb, float x, float y, float z, float textureU, float textureV, int overlay) {
    vertexConsumer.addVertex(entry, x, y, z).setColor(argb).setUv(textureU, textureV).setOverlay(overlay).setLight(light).setNormal(entry, 0.0F, 1.0F, 0.0F);
  }

  public static void drawBillboard(VertexConsumer consumer, PoseStack matrices, int light, float width, float height, int argb) {
    drawBillboard(consumer, matrices, light, width, height, argb, OverlayTexture.NO_OVERLAY);
  }

  public static void drawBillboard(VertexConsumer consumer, PoseStack matrices, int light, float width, float height, int argb, int overlay) {
    drawBillboard(consumer, matrices, light, width, height, 0.0F, 1.0F, 0.0F, 1.0F, argb, overlay);
  }

  public static void drawBillboard(VertexConsumer consumer, PoseStack matrices, int light, float width, float height, float minU, float maxU, float minV, float maxV, int argb) {
    drawBillboard(consumer, matrices, light, width, height, minU, maxU, minV, maxV, argb, OverlayTexture.NO_OVERLAY);
  }

  public static void drawBillboard(VertexConsumer consumer, PoseStack matrices, int light, float width, float height, float minU, float maxU, float minV, float maxV, int argb, int overlay) {
    float dx = width / 2F;
    float dy = height / 2F;

    drawBillboard(consumer, matrices, light, -dx, dx, -dy, dy, minU, maxU, minV, maxV, argb, overlay);
  }

  public static float getGlobalAnimationProgress() {
    return Minecraft.getInstance().gui.getGuiTicks() + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
  }

  public static void drawBillboard(VertexConsumer consumer, PoseStack matrices, int light, float minX, float maxX, float minY, float maxY, float minU, float maxU, float minV, float maxV, int argb, int overlay) {
    var entry = matrices.last();

    RenderUtils.produceVertex(consumer, entry, light, argb, minX, maxY, 0F, minU, minV, overlay);
    RenderUtils.produceVertex(consumer, entry, light, argb, maxX, maxY, 0F, maxU, minV, overlay);
    RenderUtils.produceVertex(consumer, entry, light, argb, maxX, minY, 0F, maxU, maxV, overlay);
    RenderUtils.produceVertex(consumer, entry, light, argb, minX, minY, 0F, minU, maxV, overlay);
  }

  public static void renderBakedModel(
    BakedModel model,
    RandomSource random,
    int light,
    PoseStack matrices,
    VertexConsumer buffer
  ) {
    for (var direction : Direction.values()) {
      var quads = model.getQuads(null, direction, random);
      renderBakedQuads(quads, matrices, buffer, light);
    }

    var noDirectionQuads = model.getQuads(null, null, random);
    renderBakedQuads(noDirectionQuads, matrices, buffer, light);
  }

  private static void renderBakedQuads(
    List<BakedQuad> quads,
    PoseStack matrices,
    VertexConsumer buffer,
    int light
  ) {
    for (var quad : quads) {
      buffer.putBulkData(
        matrices.last(),
        quad,
        new float[]{1.0F, 1.0F, 1.0F, 1.0F},
        1f, 1f, 1f, 1f,
        new int[]{light, light, light, light},
        OverlayTexture.NO_OVERLAY,
        false
      );
    }
  }


  public static class VertexCoordinates {
    public float x;
    public float y;
    public float z;
    public float u;
    public float v;

    public VertexCoordinates(float x, float y, float z, float u, float v) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.u = u;
      this.v = v;
    }
  }
}

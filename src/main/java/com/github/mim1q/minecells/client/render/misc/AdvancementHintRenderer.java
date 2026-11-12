package com.github.mim1q.minecells.client.render.misc;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.util.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.ItemLike;

public class AdvancementHintRenderer {
  private static final ConcurrentMap<ResourceLocation, Boolean> RENDER_ADVANCEMENT_MAP = new ConcurrentHashMap<>();
  private static final ResourceLocation TEXTURE = MineCells.createId("textures/misc/hint_marker.png");

  private final ResourceLocation advancementId;
  private final ItemRenderer itemRenderer;
  private final int color;
  private final Item item;

  public AdvancementHintRenderer(
    ResourceLocation advancementId,
    ItemRenderer itemRenderer,
    int argb,
    @Nullable ItemLike item
  ) {
    this.advancementId = advancementId;
    this.itemRenderer = itemRenderer;
    this.color = argb;
    this.item = item == null ? null : item.asItem();

    if (advancementId != null) {
      RENDER_ADVANCEMENT_MAP.putIfAbsent(advancementId, true);
    }
  }

  public void render(PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, float animationProgress) {
    var shouldRender = advancementId == null || RENDER_ADVANCEMENT_MAP.getOrDefault(advancementId, true);
    if (!shouldRender) return;
    matrixStack.pushPose();
    {
      var vertices = vertexConsumerProvider.getBuffer(RenderType.entityCutout(TEXTURE));

      var rotationAngle = Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation()
        .getEulerAnglesYXZ(new Vector3f())
        .y;

      matrixStack.mulPose(new Quaternionf().rotationY(Mth.PI + rotationAngle));

      matrixStack.translate(-1 / 16f, 0.25f, 0f);
      var yOffset = Math.sin(animationProgress * 0.33f) * 0.05;
      matrixStack.translate(0f, yOffset, 0f);
      RenderUtils.drawBillboard(vertices, matrixStack, 0xF000F0, 1f, 1f, color);

      if (item != null) {
        matrixStack.translate(1 / 16f, 0.5f - yOffset * 0.25f, 0.0f);
        matrixStack.scale(0.5f, 0.5f, 0.5f);
        itemRenderer.renderStatic(item.getDefaultInstance(), ItemDisplayContext.FIXED, 0xF000F0, 0xFFFFFFFF,
          matrixStack, vertexConsumerProvider, null, 0
        );
      }
    }
    matrixStack.popPose();
  }

  public static void resetAdvancements() {
    RENDER_ADVANCEMENT_MAP.replaceAll((id, b) -> true);
  }

  public static void setAdvancementRendered(ResourceLocation advancementId, boolean rendered) {
    RENDER_ADVANCEMENT_MAP.replace(advancementId, rendered);
  }

  public static boolean isAdvancementRendered(ResourceLocation advancementId) {
    return RENDER_ADVANCEMENT_MAP.getOrDefault(advancementId, true);
  }
}

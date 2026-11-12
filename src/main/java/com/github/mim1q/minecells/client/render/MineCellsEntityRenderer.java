package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.entity.MineCellsEntity;
import com.github.mim1q.minecells.util.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

import static com.github.mim1q.minecells.util.MathUtils.radians;


public abstract class MineCellsEntityRenderer<T extends MineCellsEntity, M extends EntityModel<T>> extends MobRenderer<T, M> {
  private static final ResourceLocation RED_STAR_TEXTURE = MineCells.createId("textures/entity/effect/red_star.png");
  private static final String ELITE_KEY = "entity.minecells.elite";

  public MineCellsEntityRenderer(EntityRendererProvider.Context context, M entityModel, float f) {
    super(context, entityModel, f);
  }

  @Override
  public void render(T mobEntity, float f, float g, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i) {
    super.render(mobEntity, f, g, matrixStack, vertexConsumerProvider, i);
    if (mobEntity.isElite()) {
      renderEliteLabel(mobEntity, matrixStack, vertexConsumerProvider);
    }
  }

  private void renderEliteLabel(T entity, PoseStack matrices, MultiBufferSource vertexConsumers) {
    matrices.pushPose();
    {
      final var vertices = vertexConsumers.getBuffer(RenderType.entityCutout(RED_STAR_TEXTURE));
      final var text = Component.translatable(ELITE_KEY);

      matrices.translate(0.0D, entity.getBbHeight() + 0.66D, 0.0D);
      final var textScale = 1 / 48F;
      matrices.scale(textScale, -textScale, -textScale);
      matrices.translate(0.0D, -1.5D, 0.0D);
      final var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
      matrices.mulPose(new Quaternionf()
        .rotationY(radians(180F + camera.getYRot()))
        .rotateX(-radians(camera.getXRot()))
      );

      matrices.pushPose();
      {
        matrices.translate(-1.0, -6.0, 0.1D);
        matrices.scale(-1.0F, -1.0F, 1.0F);
        RenderUtils.drawBillboard(vertices, matrices, 0xF000F0, 24F, 24F, 0xFFFFFFFF);
      }
      matrices.popPose();

      getFont().drawInBatch8xOutline(
        text.getVisualOrderText(),
        -getFont().width(text) / 2.0F,
        0.0F,
        0xffc755,
        0x6d3100,
        matrices.last().pose(),
        vertexConsumers,
        0xF000F0
      );
    }
    matrices.popPose();
  }

  @Override
  protected void scale(T entity, PoseStack matrices, float amount) {
    super.scale(entity, matrices, amount);
    if (entity.isElite()) {
      final var scale = MineCellsEntity.ELITE_SCALE;
      matrices.scale(scale, scale, scale);
    }
  }
}

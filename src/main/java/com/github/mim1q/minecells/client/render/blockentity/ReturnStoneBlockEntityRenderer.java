package com.github.mim1q.minecells.client.render.blockentity;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.ReturnStoneBlock;
import com.github.mim1q.minecells.block.blockentity.ReturnStoneBlockEntity;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class ReturnStoneBlockEntityRenderer implements BlockEntityRenderer<ReturnStoneBlockEntity> {
  private static final String TEXT_KEY = "block.minecells.return_stone.title";
  private static final ResourceLocation TEXTURE = MineCells.createId("textures/block/return_stone.png");
  private final Font textRenderer;
  private final EntityRenderDispatcher dispatcher;

  public ReturnStoneBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
    textRenderer = ctx.getFont();
    dispatcher = ctx.getEntityRenderer();
  }

  @Override
  public void render(ReturnStoneBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
    matrices.pushPose();
    matrices.scale(-1.0F, -1.0F, 1.0F);
    matrices.translate(-0.5F, -0.5F, 0.5F);
    renderArrow(matrices, vertexConsumers, entity.getBlockState().getValue(ReturnStoneBlock.FACING).toYRot());
    renderBall(matrices, vertexConsumers);
    renderLabel(matrices, vertexConsumers);
    matrices.popPose();
  }

  private void renderArrow(PoseStack matrices, MultiBufferSource vertexConsumers, float rotation) {
    matrices.pushPose();
    matrices.mulPose(new Quaternionf().rotationY(MathUtils.radians(rotation)));
    VertexConsumer consumer = vertexConsumers.getBuffer(RenderType.entityShadow(TEXTURE));
    matrices.translate(0.0F, 0.5F / 16F, 5.01F / 16F);
    var entry = matrices.last();

    float dx = 5.0F / 16.0F;
    float dy = 3.5F / 16.0F;
    RenderUtils.produceVertex(consumer, entry, 0xF000F0, -dx, -dy, 0F, 19 / 32F, 17 / 32F, 255);
    RenderUtils.produceVertex(consumer, entry, 0xF000F0, dx, -dy, 0F, 9 / 32F, 17 / 32F, 255);
    RenderUtils.produceVertex(consumer, entry, 0xF000F0, dx, dy, 0F, 9 / 32F, 24 / 32F, 255);
    RenderUtils.produceVertex(consumer, entry, 0xF000F0, -dx, dy, 0F, 19 / 32F, 24 / 32F, 255);
    matrices.popPose();
  }

  private void renderBall(PoseStack matrices, MultiBufferSource vertexConsumers) {
    matrices.pushPose();
    matrices.scale(-1F, -1F, 1F);
    matrices.translate(0.0F, 0.75F, 0.0F);
    matrices.mulPose(dispatcher.cameraOrientation());
    VertexConsumer consumer = vertexConsumers.getBuffer(RenderType.entityTranslucent(TEXTURE));
    float d = 7.0F / 16F;
    RenderUtils.drawBillboard(consumer, matrices, 0xF000F0, d, d, 1 / 32F, 8 / 32F, 17 / 32F, 24 / 32F, 0xFFFFFFFF);
    matrices.popPose();
  }

  private void renderLabel(PoseStack matrices, MultiBufferSource vertexConsumers) {
    matrices.pushPose();
    matrices.scale(-1F, -1F, 1F);
    matrices.translate(0.0F, 1.25F, 0.0F);
    matrices.mulPose(dispatcher.cameraOrientation());
    matrices.scale(-0.02F, -0.02F, 0.02F);
    Component text = Component.translatable(TEXT_KEY);
    float width = textRenderer.width(text);
    textRenderer.drawInBatch(
      Component.translatable(TEXT_KEY),
      -width / 2.0F,
      0.0F,
      0xFFFFFF,
      false,
      matrices.last().pose(),
      vertexConsumers,
      Font.DisplayMode.NORMAL,
      0x80000000,
      LightTexture.FULL_BRIGHT
    );
    matrices.popPose();
  }
}

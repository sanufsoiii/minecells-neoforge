package com.github.mim1q.minecells.client.render.blockentity.portal;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.blockentity.RiftBlockEntity;
import com.github.mim1q.minecells.util.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import static com.github.mim1q.minecells.util.MathUtils.radians;
import static org.joml.Math.clamp;
import static org.joml.Math.sin;


public class RiftBlockEntityRenderer implements BlockEntityRenderer<RiftBlockEntity> {
  private static final ResourceLocation BASE_TEXTURE = MineCells.createId("textures/blockentity/rift/base.png");
  private static final ResourceLocation BACKGROUND_TEXTURE = MineCells.createId("textures/blockentity/rift/background.png");
  private static final String DESCRIPTION_KEY = "block.minecells.rift.description";

  private final Font textRenderer;

  public RiftBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
    this.textRenderer = ctx.getFont();
  }

  @Override
  public void render(RiftBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
    var player = Minecraft.getInstance().player;
    if (player == null) return;

    matrices.pushPose();
    matrices.translate(0.5f, 0.5f, 0.5f);
    matrices.mulPose(new Quaternionf().rotationY(radians(entity.getRotation(tickDelta))));

    matrices.pushPose();
    matrices.translate(0.0f, 0.0f, 0.001f);

    var frameConsumer = vertexConsumers.getBuffer(RenderType.entityTranslucentEmissive(BASE_TEXTURE));
    RenderUtils.drawBillboard(frameConsumer, matrices, 0xf000f0, 1f, 2f, 0.0f, 0.5f, 0f, 1f, 0x80FFFFFF);
    matrices.translate(0.0f, 0.0f, -0.002f);
    RenderUtils.drawBillboard(frameConsumer, matrices, 0xf000f0, 1f, 2f, 0.0f, 0.5f, 0f, 1f, 0xFFFFFFFF);

    matrices.popPose();

    var direction = new Vector3f(0, 0, 1f).rotateY(Mth.HALF_PI + radians(entity.getRotation(tickDelta)));
    var blockPos = Vec3.atCenterOf(entity.getBlockPos());
    var playerVector = player.getPosition(tickDelta).subtract(blockPos).normalize();
    var dot = direction.dot(playerVector.toVector3f());
    var backgroundConsumer = vertexConsumers.getBuffer(RenderType.entityTranslucent(BACKGROUND_TEXTURE));
    var uOffset = sin(dot) * -8f;
    var yOffset = clamp(-5f, 5f, 1 + player.getPosition(tickDelta).toVector3f().y - (float) blockPos.y) * 2f;
    var scale = 0.33f;

    drawPartialPortal(backgroundConsumer, matrices, 2, 22, 5, uOffset, yOffset, scale);
    drawPartialPortal(backgroundConsumer, matrices, 3, 28, 2, uOffset, yOffset, scale);
    drawPartialPortal(backgroundConsumer, matrices, 4, 30, -2, uOffset, yOffset, scale);
    drawPartialPortal(backgroundConsumer, matrices, 3, 28, -5, uOffset, yOffset, scale);
    drawPartialPortal(backgroundConsumer, matrices, 2, 22, -7, uOffset, yOffset, scale);

    matrices.popPose();

    matrices.pushPose();
    var text = Component.translatable(DESCRIPTION_KEY);
    matrices.translate(0.5, 2.0, 0.5);
    matrices.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
    matrices.scale(-0.025f, -0.025f, 0.025f);
    textRenderer.drawInBatch(text, -textRenderer.width(text) / 2f, 0.0F, 0xFFFFFF, false, matrices.last().pose(), vertexConsumers, DisplayMode.NORMAL, 0x80000000, 0xF000F0);
    matrices.popPose();
  }

  private void drawPartialPortal(VertexConsumer consumer, PoseStack matrices, int width, int height, int x, float uOffset, float vOffset, float scale) {
    var y = -height / 2;
    var startU = 0.5f + (x + uOffset) * scale / 16f;
    var startV = 0.5f + (y + vOffset) * scale / 16f;
    RenderUtils.drawBillboard(
      consumer,
      matrices,
      0xf000f0,
      x / 16f,
      (x + width) / 16f,
      -height / 32.0f,
      height / 32.0f,
      startU,
      startU + width * scale / 16f,
      startV,
      startV + height * scale / 16f,
      0xFFFFFFFF,
      OverlayTexture.NO_OVERLAY
    );
  }
}

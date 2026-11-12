package com.github.mim1q.minecells.client.render.nonliving.projectile;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.entity.nonliving.projectile.MagicOrbEntity;
import com.github.mim1q.minecells.util.MathUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

public class MagicOrbEntityRenderer extends EntityRenderer<MagicOrbEntity> {

  public static final ResourceLocation TEXTURE = MineCells.createId("textures/misc/magic_orb.png");
  public static final RenderType LAYER = RenderType.entityCutout(TEXTURE);

  public MagicOrbEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx);
  }

  @Override
  public void render(MagicOrbEntity entity, float yaw, float tickDelta, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int light) {
    matrixStack.pushPose();
    matrixStack.translate(0.0F, 0.25F, 0.0F);
    matrixStack.scale(0.5F, 0.5F, 0.5F);
    matrixStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
    PoseStack.Pose entry = matrixStack.last();
    VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(LAYER);
    produceVertex(vertexConsumer, entry, 0xF0, 0.0F, 0, 0, 1);
    produceVertex(vertexConsumer, entry, 0xF0, 1.0F, 0, 1, 1);
    produceVertex(vertexConsumer, entry, 0xF0, 1.0F, 1, 1, 0);
    produceVertex(vertexConsumer, entry, 0xF0, 0.0F, 1, 0, 0);
    matrixStack.popPose();
  }

  public static void produceVertex(VertexConsumer vertexConsumer, PoseStack.Pose entry, int light, float x, int y, int textureU, int textureV) {
    vertexConsumer.addVertex(entry, x - 0.5F, (float) y - 0.25F, 0.0F).setColor(255, 255, 255, 255).setUv((float) textureU, (float) textureV).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(entry, 0.0F, 1.0F, 0.0F);
  }

  @Override
  public ResourceLocation getTextureLocation(MagicOrbEntity entity) {
    return null;
  }

}

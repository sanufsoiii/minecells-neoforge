package com.github.mim1q.minecells.client.render.nonliving.projectile;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.entity.nonliving.projectile.ScorpionSpitEntity;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class ScorpionSpitEntityRenderer extends EntityRenderer<ScorpionSpitEntity> {

  public static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/scorpion/spit.png");
  public static final RenderType LAYER = RenderType.entityCutout(TEXTURE);

  public ScorpionSpitEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx);
  }

  @Override
  public void render(ScorpionSpitEntity entity, float yaw, float tickDelta, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int light) {
    matrixStack.pushPose();
    matrixStack.translate(0.0F, 0.25F, 0.0F);
    matrixStack.scale(0.5F, 0.5F, 0.5F);
    matrixStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
    matrixStack.mulPose(new Quaternionf().rotationY(MathUtils.radians(180F)));
    PoseStack.Pose entry = matrixStack.last();
    VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(LAYER);
    RenderUtils.produceVertex(vertexConsumer, entry, light, -0.5F, -0.5F, 0.0F, 0.0F, 1.0F, 0xFF);
    RenderUtils.produceVertex(vertexConsumer, entry, light, 0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 0xFF);
    RenderUtils.produceVertex(vertexConsumer, entry, light, 0.5F, 0.5F, 0.0F, 1.0F, 0.0F, 0xFF);
    RenderUtils.produceVertex(vertexConsumer, entry, light, -0.5F, 0.5F, 0.0F, 0.0F, 0.0F, 0xFF);
    matrixStack.popPose();
  }

  @Override
  public ResourceLocation getTextureLocation(ScorpionSpitEntity entity) {
    return TEXTURE;
  }
}

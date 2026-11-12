package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.model.InquisitorEntityModel;
import com.github.mim1q.minecells.entity.InquisitorEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class InquisitorEntityRenderer extends MineCellsEntityRenderer<InquisitorEntity, InquisitorEntityModel> {

  public static final ResourceLocation ORB_TEXTURE = MineCells.createId("textures/misc/magic_orb.png");
  public static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/inquisitor.png");
  public static final RenderType ORB_LAYER = RenderType.entityCutout(ORB_TEXTURE);

  public InquisitorEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx, new InquisitorEntityModel(ctx.bakeLayer(MineCellsRenderers.INQUISITOR_LAYER)), 0.35F);
  }

  @Override
  public void render(InquisitorEntity entity, float entityYaw, float partialTicks, PoseStack stack, MultiBufferSource bufferIn, int packedLightIn) {
    super.render(entity, entityYaw, partialTicks, stack, bufferIn, packedLightIn);

    if (entity.isAlive()) {
      float offset = entity.armUpProgress.getValue() * 0.3F;
      VertexConsumer vertexConsumer = bufferIn.getBuffer(ORB_LAYER);
      var forDisplay = entity.isForDisplay();
      var progress = (entity.tickCount + partialTicks) * 0.2F;
      renderOrb(stack, vertexConsumer, entity.yHeadRot, progress, new Vector3f(-0.25F, 2.25F, 0.0F), forDisplay);
      renderOrb(stack, vertexConsumer, entity.yBodyRot, progress, new Vector3f(0.6F, 1.0F + offset, 0.4F + offset), forDisplay);
      renderOrb(stack, vertexConsumer, entity.yBodyRot, progress, new Vector3f(0.6F, 1.0F + offset, -0.4F - offset), forDisplay);
    }
  }

  public void renderOrb(PoseStack matrixStack, VertexConsumer vertexConsumer, float yaw, float age, Vector3f offset, boolean forDisplay) {
    matrixStack.pushPose();
    offset = MathUtils.vectorRotateY(offset, yaw * Mth.PI / 180.0F);
    matrixStack.translate(offset.x(), offset.y() + Math.sin(age) * 0.1F, offset.z());
    matrixStack.scale(0.375F, 0.375F, 0.375F);
    if (forDisplay) {
      matrixStack.mulPose(new Quaternionf().rotationZ(MathUtils.radians(1F)));
      matrixStack.mulPose(new Quaternionf().rotationY(MathUtils.radians(30F)));
    } else {
      matrixStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
//      matrixStack.multiply(new Quaternionf().rotationY(MathUtils.radians(180F)));
    }
    PoseStack.Pose entry = matrixStack.last();
    RenderUtils.produceVertex(vertexConsumer, entry, 0xF000F0, -0.5F, -0.5F, 0.0F, 0.0F, 1.0F, 255);
    RenderUtils.produceVertex(vertexConsumer, entry, 0xF000F0, 0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 255);
    RenderUtils.produceVertex(vertexConsumer, entry, 0xF000F0, 0.5F, 0.5F, 0.0F, 1.0F, 0.0F, 255);
    RenderUtils.produceVertex(vertexConsumer, entry, 0xF000F0, -0.5F, 0.5F, 0.0F, 0.0F, 0.0F, 255);
    matrixStack.popPose();
  }

  @Override
  public ResourceLocation getTextureLocation(InquisitorEntity entity) {
    return TEXTURE;
  }
}

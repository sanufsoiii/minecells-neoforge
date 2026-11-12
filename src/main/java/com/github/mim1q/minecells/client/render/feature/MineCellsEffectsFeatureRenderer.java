package com.github.mim1q.minecells.client.render.feature;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.accessor.LivingEntityAccessor;
import com.github.mim1q.minecells.effect.MineCellsEffectFlags;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class MineCellsEffectsFeatureRenderer<E extends LivingEntity, M extends EntityModel<E>> extends RenderLayer<E, M> {
  public static final ResourceLocation STUNNED_STAR = MineCells.createId("textures/entity/effect/stunned.png");

  public MineCellsEffectsFeatureRenderer(RenderLayerParent<E, M> context) {
    super(context);
  }

  @Override
  public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, E entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
    LivingEntityAccessor entityAccessor = (LivingEntityAccessor) entity;
//    M model = this.getContextModel();
//    if (entityAccessor.getMineCellsFlag(MineCellsEffectFlags.PROTECTED)) {
//      matrices.push();
//      VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityGlint());
//      model.render(matrices, vertexConsumer, light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
//      matrices.pop();
//    }
//    if (entityAccessor.getMineCellsFlag(MineCellsEffectFlags.FROZEN)) {
//      matrices.push();
//      VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(getTexture(entity)));
//      model.render(matrices, vertexConsumer, light, OverlayTexture.getUv(0.5F, false), 0.0F, 1.0F, 1.0F, 0.5F);
//      matrices.pop();
//    }
    if (entityAccessor.getMineCellsFlag(MineCellsEffectFlags.STUNNED)) {
      VertexConsumer consumer = vertexConsumers.getBuffer(RenderType.entityCutout(STUNNED_STAR));
      float theta = animationProgress * 20F;
      matrices.pushPose();
      for (int i = 0; i < 3; i++) {
        float dy = Mth.sin(MathUtils.radians(-theta));
        float dx = Mth.cos(MathUtils.radians(-theta));
        drawBillboard(entity, consumer, matrices, new Vec3(dx * 0.2, dy * 0.2, 0));
        theta += 120.0F;
      }
      matrices.popPose();
    }
  }

  private void drawBillboard(E entity, VertexConsumer consumer, PoseStack matrices, Vec3 offset) {
    matrices.pushPose();
    var yaw = MathUtils.lerp(entity.yBodyRotO, entity.yBodyRot, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
    matrices.mulPose(new Quaternionf().rotationY(MathUtils.radians(180F - yaw)));
    matrices.translate(0.0D, 1.0D - entity.getBbHeight(), 0.0D);
    matrices.scale(-1F, -1F, 1F);
    matrices.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
    matrices.translate(offset.x(), offset.y(), offset.z());
    RenderUtils.drawBillboard(consumer, matrices, 0xF000F0, 0.5F, 0.5F, 0xFFFFFFFF);
    matrices.popPose();
  }
}
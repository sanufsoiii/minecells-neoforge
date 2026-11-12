package com.github.mim1q.minecells.client.render.nonliving;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.model.nonliving.TentacleWeaponEntityModel;
import com.github.mim1q.minecells.entity.nonliving.TentacleWeaponEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import com.github.mim1q.minecells.util.MathUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class TentacleWeaponEntityRenderer extends EntityRenderer<TentacleWeaponEntity> {
  private static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/tentacle_weapon.png");
  private final TentacleWeaponEntityModel model;

  public TentacleWeaponEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx);
    this.model = new TentacleWeaponEntityModel(ctx.bakeLayer(MineCellsRenderers.TENTACLE_WEAPON_LAYER));
  }

  @Override
  public void render(TentacleWeaponEntity entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
    if (entity.tickCount < 2 || entity.getLength(tickDelta) < 0.01F) {
      return;
    }
    matrices.pushPose();
    {
      matrices.scale(-1.0F, -1.0F, 1.0F);
      float length = entity.getLength(tickDelta);
      Vector3f normalized = entity.getEndPos(1f).subtract(entity.getPosition(tickDelta)).normalize().toVector3f();
      float xRot = (float) Math.asin(-normalized.y());
      float yRot = (float) Math.atan2(normalized.x(), normalized.z());

      matrices.mulPose(new Quaternionf().rotationYXZ(-yRot, -xRot, 0.0F));
      renderTentacle(matrices, vertexConsumers, light, length * 0.25F, 1F);

      matrices.translate(0.0, 0.0, 0.01);
      renderTentacle(matrices, vertexConsumers, light, length * 0.5F, 0.8F);

      matrices.translate(0.0, 0.0, 0.01);
      renderTentacle(matrices, vertexConsumers, light, length * 0.75F, 0.6F);

      matrices.translate(0.0, 0.0, 0.01);
      renderTentacle(matrices, vertexConsumers, light, length, 0.4F);
    }
    matrices.popPose();

    super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
  }

  public void renderTentacle(PoseStack matrices, MultiBufferSource vertexConsumers, int light, float length, float scale) {
    matrices.pushPose();
    var size = MathUtils.easeInOutQuad(1.1F, 0.5F, length) * scale;
    matrices.scale(size, size, length * 16F);
    this.model.renderToBuffer(matrices, vertexConsumers.getBuffer(this.model.renderType(TEXTURE)), light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
    matrices.popPose();
  }

  @Override
  public ResourceLocation getTextureLocation(TentacleWeaponEntity entity) {
    return TEXTURE;
  }
}

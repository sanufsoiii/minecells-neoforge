package com.github.mim1q.minecells.client.render.nonliving;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.misc.AdvancementHintRenderer;
import com.github.mim1q.minecells.client.render.model.nonliving.ObeliskEntityModel;
import com.github.mim1q.minecells.entity.nonliving.obelisk.ObeliskEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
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

public class ObeliskEntityRenderer extends EntityRenderer<ObeliskEntity> {
  private final ResourceLocation texture;
  private final ObeliskEntityModel model;
  private final AdvancementHintRenderer hintRenderer;

  public ObeliskEntityRenderer(EntityRendererProvider.Context ctx, String texture) {
    super(ctx);
    this.model = new ObeliskEntityModel(ctx.bakeLayer(MineCellsRenderers.OBELISK_LAYER));
    this.texture = MineCells.createId("textures/entity/obelisk/" + texture + ".png");
    this.hintRenderer = new AdvancementHintRenderer(MineCells.createId("elite"), ctx.getItemRenderer(), 0xFFFF4E3A, null);
  }

  @Override
  public void render(ObeliskEntity entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
    super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    matrices.pushPose();
    {
      matrices.scale(1.0F, -1.0F, -1.0F);
      matrices.translate(0.0F, -1.5F, 0.0F);
      matrices.mulPose(new Quaternionf().rotationY(MathUtils.radians(yaw)));
      float animationProgress = entity.tickCount + tickDelta;
      this.model.setupAnim(entity, 0.0F, 0.0F, animationProgress, 0.0F, 0.0F);
      VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderType.entityCutout(texture));
      this.model.renderToBuffer(matrices, vertexConsumer, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
      VertexConsumer glowVertexConsumer = vertexConsumers.getBuffer(RenderType.entityTranslucentEmissive(texture));
      var glow = entity.glow.update(animationProgress);
      this.model.renderGlow(matrices, glowVertexConsumer, light, OverlayTexture.NO_OVERLAY, 0xFFFFFF | ((int)(glow * 255) << 24));
    }
    matrices.popPose();
    if (entity.bury.getValue() < 0.1F) {
      matrices.pushPose();
      {
        matrices.translate(0.0, 2.75, 0.0);
        hintRenderer.render(matrices, vertexConsumers, entity.tickCount + tickDelta);
      }
      matrices.popPose();
    }
  }

  @Override
  public ResourceLocation getTextureLocation(ObeliskEntity entity) {
    return texture;
  }
}

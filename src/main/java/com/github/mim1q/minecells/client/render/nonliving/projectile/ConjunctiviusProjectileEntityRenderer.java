package com.github.mim1q.minecells.client.render.nonliving.projectile;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.model.nonliving.projectile.ConjunctiviusProjectileEntityModel;
import com.github.mim1q.minecells.entity.nonliving.projectile.ConjunctiviusProjectileEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class ConjunctiviusProjectileEntityRenderer extends EntityRenderer<ConjunctiviusProjectileEntity> {
  private static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/conjunctivius/projectile.png");
  private static final RenderType LAYER = RenderType.eyes(TEXTURE);
  private final EntityModel<ConjunctiviusProjectileEntity> model;

  public ConjunctiviusProjectileEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx);
    this.model = new ConjunctiviusProjectileEntityModel(ctx.bakeLayer(MineCellsRenderers.CONJUNCTIVIUS_PROJECTILE_LAYER));
  }

  @Override
  public void render(ConjunctiviusProjectileEntity entity, float entityYaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
    final RenderType LAYER = RenderType.entityTranslucentEmissive(TEXTURE);
    VertexConsumer vertices = vertexConsumers.getBuffer(LAYER);
    //

    matrices.pushPose();
    this.model.setupAnim(entity, 0.0F, 0.0F, entity.tickCount + tickDelta, 0.0F, 0.0F);
    this.model.renderToBuffer(matrices, vertices, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
    matrices.popPose();
  }

  @Override
  public ResourceLocation getTextureLocation(ConjunctiviusProjectileEntity entity) {
    return TEXTURE;
  }
}

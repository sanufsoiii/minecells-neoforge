package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.client.render.model.ShieldbearerEntityModel;
import com.github.mim1q.minecells.entity.ShieldbearerEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class ShieldbearerEntityRenderer extends MineCellsEntityRenderer<ShieldbearerEntity, ShieldbearerEntityModel> {

  public static final ResourceLocation TEXTURE = ResourceLocation.parse("minecells:textures/entity/shieldbearer.png");

  public ShieldbearerEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx, new ShieldbearerEntityModel(ctx.bakeLayer(MineCellsRenderers.SHIELDBEARER_LAYER)), 0.35f);
    this.addLayer(new ItemInHandLayer<>(this, ctx.getItemInHandRenderer()));
  }

  @Override
  public ResourceLocation getTextureLocation(ShieldbearerEntity entity) {
    return TEXTURE;
  }

  @Override
  public void render(ShieldbearerEntity entity, float f, float g, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i) {
    super.render(entity, f, g, matrixStack, vertexConsumerProvider, i);
  }
}

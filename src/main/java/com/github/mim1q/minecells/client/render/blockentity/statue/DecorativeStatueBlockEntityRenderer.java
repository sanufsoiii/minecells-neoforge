package com.github.mim1q.minecells.client.render.blockentity.statue;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.DecorativeStatueBlock;
import com.github.mim1q.minecells.block.blockentity.DecorativeStatueBlockEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import com.github.mim1q.minecells.util.MathUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

public class DecorativeStatueBlockEntityRenderer implements BlockEntityRenderer<DecorativeStatueBlockEntity> {
  private static final ResourceLocation TEXTURE = MineCells.createId("textures/blockentity/statue/king.png");
  private final KingStatueModel model;

  public DecorativeStatueBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
    EntityModelSet loader = ctx.getModelSet();
    this.model = new KingStatueModel(loader.bakeLayer(MineCellsRenderers.KING_STATUE_LAYER));
  }

  @Override
  public void render(DecorativeStatueBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
    float rotation = entity.getBlockState().getValue(DecorativeStatueBlock.ROTATION) * 22.5F;
    VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderType.entityCutout(TEXTURE));
    matrices.pushPose();
    matrices.scale(1.0F, -1.0F, -1.0F);
    matrices.translate(0.5F, -1.5F, -0.5F);
    matrices.mulPose(new Quaternionf().rotationY(MathUtils.radians(180.0F + rotation)));
    this.model.setPose(entity.getBlockState().getValue(DecorativeStatueBlock.POSE));
    this.model.renderToBuffer(matrices, vertexConsumer, light, overlay, 0xFFFFFFFF);
    matrices.popPose();
  }
}

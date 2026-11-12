package com.github.mim1q.minecells.client.render;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.model.SewersTentacleEntityModel;
import com.github.mim1q.minecells.entity.SewersTentacleEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class SewersTentacleEntityRenderer extends MineCellsEntityRenderer<SewersTentacleEntity, SewersTentacleEntityModel> {

  private static final ResourceLocation TEXTURE_BLUE = MineCells.createId("textures/entity/sewers_tentacle/blue.png");
  private static final ResourceLocation TEXTURE_RED = MineCells.createId("textures/entity/sewers_tentacle/red.png");
  private static final ResourceLocation TEXTURE_PURPLE = MineCells.createId("textures/entity/sewers_tentacle/purple.png");

  public SewersTentacleEntityRenderer(EntityRendererProvider.Context context) {
    super(context, new SewersTentacleEntityModel(context.bakeLayer(MineCellsRenderers.SEWERS_TENTACLE_LAYER)), 0.0F);
  }

  @Override
  public ResourceLocation getTextureLocation(SewersTentacleEntity entity) {
    return switch (entity.getVariant()) {
      default -> TEXTURE_BLUE;
      case 1 -> TEXTURE_RED;
      case 2 -> TEXTURE_PURPLE;
    };
  }

  @Override
  public void render(SewersTentacleEntity mobEntity, float f, float tickDelta, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i) {
    mobEntity.wobble.update(mobEntity.tickCount + tickDelta);
    mobEntity.belowGround.update(mobEntity.tickCount + tickDelta);
    mobEntity.wobbleOffset.update(mobEntity.tickCount + tickDelta);
    if (mobEntity.isInvisible()) {
      return;
    }
    super.render(mobEntity, f, tickDelta, matrixStack, vertexConsumerProvider, i);
  }

  @Override
  protected float getFlipDegrees(SewersTentacleEntity entity) {
    return 0.0F;
  }
}

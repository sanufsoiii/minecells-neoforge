package com.github.mim1q.minecells.client.render.item;

import com.github.mim1q.minecells.block.FlagBlock;
import com.github.mim1q.minecells.client.render.blockentity.FlagBlockEntityRenderer.BiomeBannerBlockEntityModel;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// Fabric: BuiltinItemRendererRegistry.DynamicItemRenderer; NeoForge: BEWLR via IClientItemExtensions
public class BiomeBannerItemRenderer extends BlockEntityWithoutLevelRenderer {
  private final BiomeBannerBlockEntityModel model;
  private final FlagBlock flagBlock;

  public BiomeBannerItemRenderer(EntityModelSet loader, FlagBlock flagBlock) {
    super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), loader);
    this.flagBlock = flagBlock;
    this.model = new BiomeBannerBlockEntityModel(
      loader.bakeLayer(flagBlock.large ? MineCellsRenderers.FLAG_LARGE_LAYER : MineCellsRenderers.FLAG_LAYER)
    );
  }

  @Override
  public void renderByItem(ItemStack stack, ItemDisplayContext mode, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
    VertexConsumer consumer = vertexConsumers.getBuffer(model.renderType(flagBlock.texture));

    matrices.pushPose();

    float scale = 0.4F;
    float x = 1.2F;
    float y = -2.5F;
    float z = -1.0F;

    if (mode == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || mode == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
      y = -1.25F;
    }

    matrices.scale(scale, -scale, -scale);
    matrices.translate(x, y, z);
    model.setupLargeItemModel();
    model.renderToBuffer(matrices, consumer, light, overlay, 0xFFFFFFFF);
    model.resetSegments();
    matrices.popPose();
  }
}

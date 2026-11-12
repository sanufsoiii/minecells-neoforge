package com.github.mim1q.minecells.client.render.blockentity;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.RunicVinePlantBlock;
import com.github.mim1q.minecells.block.blockentity.RunicVinePlantBlockEntity;
import com.github.mim1q.minecells.client.render.misc.AdvancementHintRenderer;
import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.registry.MineCellsItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Math;

import static com.github.mim1q.minecells.block.RunicVineBlock.TOP;
import static com.github.mim1q.minecells.util.RenderUtils.getGlobalAnimationProgress;

public class RunicVinePlantBlockEntityRenderer implements BlockEntityRenderer<RunicVinePlantBlockEntity> {
  private static final BlockState BLOCK = MineCellsBlocks.RUNIC_VINE_PLANT.defaultBlockState();
  private static final BlockState VINE_BLOCK = MineCellsBlocks.RUNIC_VINE.defaultBlockState().setValue(TOP, false);
  private final BakedModel model;
  private final BakedModel vineModel;
  private final ModelBlockRenderer blockRenderer;
  private final AdvancementHintRenderer hintRenderer;

  public RunicVinePlantBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
    blockRenderer = ctx.getBlockRenderDispatcher().getModelRenderer();
    model = ctx.getBlockRenderDispatcher().getBlockModel(BLOCK);
    vineModel = ctx.getBlockRenderDispatcher().getBlockModel(VINE_BLOCK);

    this.hintRenderer = new AdvancementHintRenderer(
      MineCells.createId("vine_rune"),
      ctx.getItemRenderer(),
      0xFFF0FFD0,
      MineCellsItems.VINE_RUNE
    );
  }

  @Override
  public void render(RunicVinePlantBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
    if (entity.getLevel() == null) return;

    float time = getGlobalAnimationProgress();

    matrices.pushPose();
    {
      var consumer = vertexConsumers.getBuffer(ItemBlockRenderTypes.getChunkRenderType(VINE_BLOCK));
      if (entity.getBlockState().getValue(RunicVinePlantBlock.ACTIVATED)) {
        blockRenderer.renderModel(matrices.last(), consumer, VINE_BLOCK, vineModel, 1.0F, 1.0F, 1.0F, light, overlay);
      }
      float wobble = entity.wobble.update(time) * 0.2F;
      float vScale = 1.25F + Math.sin(time * 0.2F) * 0.075F;
      float hScale = 1.25F + Math.cos(time * 0.2F) * 0.05F;
      matrices.translate(0.5D, 0.0D, 0.5D);
      matrices.scale(hScale - wobble, vScale + wobble, hScale - wobble);
      matrices.translate(-0.51D, 0.0D, -0.5D);
      var consumer2 = vertexConsumers.getBuffer(ItemBlockRenderTypes.getChunkRenderType(BLOCK));
      blockRenderer.renderModel(matrices.last(), consumer2, BLOCK, model, 1.0F, 1.0F, 1.0F, light, overlay);
    }
    matrices.popPose();

    matrices.pushPose();
    {
      matrices.translate(0.5f, 1f, 0.5f);
      hintRenderer.render(matrices, vertexConsumers, time);
    }
    matrices.popPose();
  }
}

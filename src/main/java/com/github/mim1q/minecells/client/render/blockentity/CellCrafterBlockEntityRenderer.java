package com.github.mim1q.minecells.client.render.blockentity;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.blockentity.CellCrafterBlockEntity;
import com.github.mim1q.minecells.client.render.misc.AdvancementHintRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;

public class CellCrafterBlockEntityRenderer implements BlockEntityRenderer<CellCrafterBlockEntity> {
  private final AdvancementHintRenderer advancementHintRenderer = new AdvancementHintRenderer(
    MineCells.createId("cell_crafter"),
    null,
    0xCCEFFF,
    null
  );

  @Override
  public void render(CellCrafterBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
    matrices.pushPose();
    {
      matrices.translate(0.5, 1.5, 0.5);
      var time = entity.getLevel() == null ? 0 : entity.getLevel().getGameTime() + tickDelta;
      advancementHintRenderer.render(matrices, vertexConsumers, time);
    }
    matrices.popPose();
  }
}

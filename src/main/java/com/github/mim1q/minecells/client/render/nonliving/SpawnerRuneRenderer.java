package com.github.mim1q.minecells.client.render.nonliving;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.blockentity.SpawnerRuneBlockEntity;
import com.github.mim1q.minecells.data.spawner_runes.SpawnerRuneController;
import com.github.mim1q.minecells.entity.nonliving.SpawnerRuneEntity;
import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.util.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface SpawnerRuneRenderer {
  ResourceLocation TEXTURE = MineCells.createId("textures/block/spawner_rune.png");

  private static void render(
    SpawnerRuneController controller,
    BlockState state,
    BlockPos pos,
    PoseStack matrices,
    MultiBufferSource vertices
  ) {
    if (!controller.isVisible()) return;

    matrices.pushPose();
    var age = RenderUtils.getGlobalAnimationProgress();
    var yOffset = 0.5 + Math.sin(0.1F * age) * 0.15F;
    matrices.scale(0.75f, 0.75f, 0.75f);
    matrices.translate(0.0, yOffset, 0.0);
    matrices.mulPose(Axis.YP.rotationDegrees(age + pos.hashCode()));
    matrices.translate(-0.5, 0.0, -0.5);

    var world = Minecraft.getInstance().level;
    if (world == null) {
      matrices.popPose();
      return;
    }

    var blockRenderer = Minecraft.getInstance().getBlockRenderer();
    var model = blockRenderer.getBlockModel(state);
    blockRenderer.getModelRenderer().tesselateBlock(
      world, model, state, pos, matrices, vertices.getBuffer(RenderType.translucent()), true, world.getRandom().fork(), 0, OverlayTexture.NO_OVERLAY
    );
    matrices.popPose();
  }

  final class Entity extends EntityRenderer<SpawnerRuneEntity> implements SpawnerRuneRenderer {
    public Entity(EntityRendererProvider.Context ctx) {
      super(ctx);
    }

    @Override
    public void render(SpawnerRuneEntity entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
      if (!entity.controller.isVisible()) return;
      SpawnerRuneRenderer.render(entity.controller, MineCellsBlocks.SPAWNER_RUNE.defaultBlockState(), entity.blockPosition(), matrices, vertexConsumers);
    }

    @Override
    public ResourceLocation getTextureLocation(SpawnerRuneEntity entity) {
      return TEXTURE;
    }
  }

  final class BlockEntity implements SpawnerRuneRenderer, BlockEntityRenderer<SpawnerRuneBlockEntity> {
    public BlockEntity(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public void render(SpawnerRuneBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      var world = entity.getLevel();
      if (world == null || !entity.controller.isVisible()) return;
      matrices.pushPose();
      matrices.translate(0.5, 0.0, 0.5);
      SpawnerRuneRenderer.render(entity.controller, entity.getBlockState(), entity.getBlockPos(), matrices, vertexConsumers);
      matrices.popPose();
    }
  }
}

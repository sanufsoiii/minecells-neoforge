package com.github.mim1q.minecells.client.render.blockentity.portal;

import com.github.mim1q.minecells.block.portal.DoorwayPortalBlock;
import com.github.mim1q.minecells.block.portal.DoorwayPortalBlockEntity;
import com.github.mim1q.minecells.registry.MineCellsBlocks;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import static java.lang.Math.*;
import static org.joml.Math.clamp;


public class DoorwayPortalBlockEntityRenderer implements BlockEntityRenderer<DoorwayPortalBlockEntity> {
  private final Font textRenderer;

  public DoorwayPortalBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
    textRenderer = ctx.getFont();
  }

  @Override
  public void render(DoorwayPortalBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
    matrices.pushPose();
    matrices.translate(0.5, 0.25, 0.5);
    matrices.mulPose(new Quaternionf().rotationY(MathUtils.radians(180F - entity.getRotation())));

    var backgroundVertices = vertexConsumers.getBuffer(RenderType.entityCutout(entity.getBackgroundTexture()));
    matrices.translate(0.0, 0.0, 0.49);
    renderBackground(matrices, backgroundVertices, entity);

    var foregroundVertices = vertexConsumers.getBuffer(RenderType.entityTranslucent(entity.getTexture()));
    matrices.translate(0.0, 0.0, -0.01);
    RenderUtils.drawBillboard(foregroundVertices, matrices, 0xF000F0, 1.5F, 2.5F, 104F / 128, 1F, 0, 40F / 128, 0xFFFFFFFF);

    var barsProgress = 0.25f + entity.closedBarsAnimation.update(entity.getLevel().getGameTime() + tickDelta) * 0.75f;
    var minY = 1.25F - barsProgress * 2.5F;
    var minV = (40 - 40F * barsProgress) / 128;

    var barsVertices = vertexConsumers.getBuffer(RenderType.entityCutout(entity.getTexture()));
    matrices.translate(0.0, 0.01, -0.25);
    RenderUtils.drawBillboard(barsVertices, matrices, light, -0.75F, 0.75F, minY, 1.25F, 80F / 128, 104F / 128, minV, 40F / 128, 0xFFFFFFFF, OverlayTexture.NO_OVERLAY);

    var text = entity.getLabel();
    renderLabel(text, matrices, vertexConsumers, true);
    matrices.popPose();
  }

  private void renderBackground(PoseStack matrices, VertexConsumer vertexConsumers, DoorwayPortalBlockEntity entity) {
    var player = Minecraft.getInstance().player;

    var bgCenterV = 0.5f;
    var bgCenterU = 0.5f;

    if (player != null) {
      var pos = Vec3.atCenterOf(entity.getBlockPos());
      var direction = new Vec3(0, 0, 1).yRot(MathUtils.radians(90F - entity.getRotation()));
      var playerPos = player.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
      var playerVector = playerPos.subtract(pos);
      var playerVectorLength = playerVector.length();
      playerVector = playerVector.normalize().scale(min(playerVectorLength * 0.33F, 1.0));

      var dot = (float) direction.dot(playerVector) * 1 / 8F;
      var bgCenterUOffset = MathUtils.easeInOutQuad(-1, 1, (float) (sin(dot) + 1) / 2f);

      bgCenterU += clamp(-40 / 128f, 40 / 128f, bgCenterUOffset);

      var playerHeightDiff = (float) (playerPos.y - pos.y) + 1.5f;
      playerVectorLength = max(playerVectorLength, 0.9);
      bgCenterV += clamp(-24 / 128f, 24 / 128f, playerHeightDiff * 0.1F * 1 / (float) playerVectorLength);
    }

    RenderUtils.drawBillboard(
      vertexConsumers,
      matrices,
      0xF000F0,
      1.5F, 2.5F,
      bgCenterU - 24 / 128f, bgCenterU + 24 / 128f,
      bgCenterV - 40 / 128f, bgCenterV + 40 / 128f,
      0xFFFFFFFF
    );
  }

  private boolean shouldShowPosition(Level world, BlockPos doorwayPos, Block block) {
    if (world == null) return false;
    if (block == MineCellsBlocks.OVERWORLD_DOORWAY) return false;
    if (Minecraft.getInstance().hitResult instanceof BlockHitResult blockHit && blockHit.getType() != HitResult.Type.MISS) {
      var blockHitPos = blockHit.getBlockPos();
      var state = world.getBlockState(blockHit.getBlockPos());
      if (!(state.getBlock() instanceof DoorwayPortalBlock.Frame || state.is(block))) return false;
      return
        abs(blockHitPos.getX() - doorwayPos.getX()) <= 1
          && abs(blockHitPos.getY() - doorwayPos.getY()) <= 1
          && abs(blockHitPos.getZ() - doorwayPos.getZ()) <= 1;
    }
    return false;
  }

  protected void renderLabel(
    List<MutableComponent> text,
    PoseStack matrices,
    MultiBufferSource vertexConsumers,
    boolean showPosition
  ) {
    matrices.pushPose();
    matrices.translate(0.0, 2.5F, 0.0);
    matrices.scale(-0.025f, -0.025f, 0.025f);
    Matrix4f matrix4f = matrices.last().pose();
    var y = 15;
    var length = text.size();
    for (var i = length - 1; i >= 0; --i) {
      if (i < length - 1 || showPosition) {
        var line = text.get(i);
        float h = -textRenderer.width(line) / 2.0F;
        int color = 0xFFFFFFFF;
        int background = 0x80000000;
        textRenderer.drawInBatch(line, h, y, color, false, matrix4f, vertexConsumers, Font.DisplayMode.NORMAL, background, 0xF000F0);
      }
      y -= 10;
    }
    matrices.popPose();
  }
}

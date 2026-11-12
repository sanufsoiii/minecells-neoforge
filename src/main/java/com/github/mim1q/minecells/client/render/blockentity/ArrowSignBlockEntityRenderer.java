package com.github.mim1q.minecells.client.render.blockentity;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.ArrowSignBlock;
import com.github.mim1q.minecells.block.blockentity.ArrowSignBlockEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import com.github.mim1q.minecells.util.MathUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;

public class ArrowSignBlockEntityRenderer implements BlockEntityRenderer<ArrowSignBlockEntity> {
  private static final ResourceLocation TEXTURE = MineCells.createId("textures/blockentity/arrow_sign.png");
  private final ModelPart root;
  private final ItemRenderer itemRenderer;
  private final BlockRenderDispatcher blockRenderer;

  public ArrowSignBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
    root = ctx.bakeLayer(MineCellsRenderers.ARROW_SIGN_LAYER);
    itemRenderer = ctx.getItemRenderer();
    blockRenderer = ctx.getBlockRenderDispatcher();
  }

  @Override
  public void render(ArrowSignBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
    var state = entity.getBlockState();
    var chainState = entity.getChainState();
    matrices.pushPose();
    {
      blockRenderer.renderBreakingTexture(chainState, entity.getBlockPos(), entity.getLevel(), matrices, vertexConsumers.getBuffer(RenderType.cutout()));

      matrices.scale(1F, -1F, -1F);
      matrices.translate(0.5F, -1.5F, -0.5F);

      var rotation = state.getValue(ArrowSignBlock.ROTATION) * 22.5F;
      matrices.mulPose(new Quaternionf().rotationY(MathUtils.radians(rotation)));
      var vertices = vertexConsumers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
      if (state.getValue(ArrowSignBlock.MIDDLE)) {
        matrices.translate(0F, -3 / 16f, -6 / 16f);
      }

      matrices.translate(0f, 1f, 0f);
      var verticalRotation = entity.getVerticalRotation();
      var verticalRotationDegrees = verticalRotation * 22.5F;
      var flipRotation = (verticalRotation >= 4 && verticalRotation <= 11);
      if (flipRotation) verticalRotationDegrees -= 180F;

      matrices.pushPose();
      {
        matrices.mulPose(new Quaternionf().rotationZ(MathUtils.radians(verticalRotationDegrees)));
        matrices.translate(0f, -1f, 0f);
        if (flipRotation) {
          matrices.translate(0f, 0f, 6 / 16f);
          matrices.mulPose(new Quaternionf().rotationY(MathUtils.radians(180F)));
          matrices.translate(0f, 0f, -6 / 16f);
        }
        root.render(matrices, vertices, light, overlay);
      }
      matrices.popPose();

      matrices.pushPose();
      {
        matrices.translate(0F, 1.125F, 3.99f / 16f);
        renderIcon(entity, matrices, vertexConsumers, light, overlay);
        matrices.mulPose(new Quaternionf().rotationY(MathUtils.radians(180F)));
        matrices.translate(0F, 0F, -4.02 / 16f);
        renderIcon(entity, matrices, vertexConsumers, light, overlay);
      }
      matrices.popPose();
    }
    matrices.popPose();
  }

  private void renderIcon(ArrowSignBlockEntity entity, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
    var itemStack = entity.getItemStack();
    if (!itemStack.isEmpty()) {
      matrices.pushPose();
      matrices.scale(-0.45F, -0.45F, 0.45F);
      matrices.translate(0.0F, 2.5F, 0.0F);
      itemRenderer.renderStatic(itemStack, ItemDisplayContext.FIXED, 0xF000F0, overlay, matrices, vertexConsumers, null, 0);
      matrices.popPose();
    }
  }

  public static LayerDefinition getTexturedModelData() {
    var modelData = new MeshDefinition();
    var modelPartData = modelData.getRoot();
    var main = modelPartData.addOrReplaceChild("bb_main", CubeListBuilder.create().texOffs(0, 0).addBox(-15.5F, -13.0F, 4.0F, 27.0F, 10.0F, 4.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 24.0F, 0.0F));
    main.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 14).addBox(-5.275F, -5.275F, -3.0F, 7.0F, 7.0F, 4.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-8.0F, -8.0F, 7.0F, 0.0F, 0.0F, -0.7854F));
    return LayerDefinition.create(modelData, 64, 64);
  }
}

package com.github.mim1q.minecells.client.render.blockentity;

import net.minecraft.client.model.Model;

import com.github.mim1q.minecells.block.BarrierControllerBlock;
import com.github.mim1q.minecells.block.blockentity.BarrierControllerBlockEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
import com.github.mim1q.minecells.util.MathUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

public class BarrierControllerRenderer implements BlockEntityRenderer<BarrierControllerBlockEntity> {
  private final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("minecells", "textures/blockentity/big_door.png");
  private final BarrierControllerModel model;

  public BarrierControllerRenderer(BlockEntityRendererProvider.Context ctx) {
    var loader = ctx.getModelSet();
    this.model = new BarrierControllerModel(loader.bakeLayer(MineCellsRenderers.BIG_DOOR_BARRIER_LAYER));
  }

  @Override
  public void render(BarrierControllerBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
    var vertices = vertexConsumers.getBuffer(model.renderType(TEXTURE));
    var dir = entity.getBlockState().getValue(BarrierControllerBlock.FACING);
    entity.openProgress.update(entity.getLevel() == null ? 0 : entity.getLevel().getGameTime() + tickDelta);
    matrices.pushPose();
    matrices.translate(0.5F, 0F, 0.5F);
    matrices.mulPose(new Quaternionf().rotationY(MathUtils.radians(dir.toYRot())));
    model.setAngles(entity.openProgress.getValue());
    model.renderToBuffer(matrices, vertices, light, overlay, 0xFFFFFFFF);
    matrices.popPose();
  }

  public static class BarrierControllerModel extends Model {
    private final ModelPart root;

    public BarrierControllerModel(ModelPart root) {
      super(RenderType::entityCutout);
      this.root = root.getChild("root");
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
      matrices.pushPose();
      matrices.scale(-1F, -1F, 1F);
      matrices.translate(0F, -1.5F, 0F);
      root.render(matrices, vertices, light, overlay, color);
      matrices.popPose();
    }

    public void setAngles(float openProgress) {
      root.setRotation(0F, MathUtils.radians(-85F) * openProgress, 0F);
    }

    public static LayerDefinition getBigDoorTexturedModelData() {
      MeshDefinition modelData = new MeshDefinition();
      PartDefinition modelPartData = modelData.getRoot();
      modelPartData.addOrReplaceChild("root", CubeListBuilder.create()
        .texOffs(0, 0).addBox(0.0F, -44.0F, -5.0F, 32.0F, 18.0F, 4.0F)
        .texOffs(0, 54).addBox(0.0F, -4.0F, -6.0F, 32.0F, 4.0F, 6.0F)
        .texOffs(0, 64).addBox(0.0F, -26.0F, -6.0F, 32.0F, 4.0F, 6.0F)
        .texOffs(72, 0).addBox(14.0F, -28.0F, -7.0F, 4.0F, 8.0F, 8.0F)
        .texOffs(96, 0).addBox(12.0F, -22.0F, 0.0F, 8.0F, 8.0F, 0.0F)
        .texOffs(96, 0).addBox(12.0F, -22.0F, -6.0F, 8.0F, 8.0F, 0.0F)
        .texOffs(0, 44).addBox(0.0F, -48.0F, -6.0F, 32.0F, 4.0F, 6.0F)
        .texOffs(0, 22).addBox(0.0F, -22.0F, -5.0F, 32.0F, 18.0F, 4.0F),
        PartPose.offset(-8.0F, 24.0F, 3.0F));
      return LayerDefinition.create(modelData, 128, 128);
    }
  }
}

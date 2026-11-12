package com.github.mim1q.minecells.client.render.blockentity;

import net.minecraft.client.model.Model;

import com.github.mim1q.minecells.block.FlagBlock;
import com.github.mim1q.minecells.block.FlagBlock.Placement;
import com.github.mim1q.minecells.block.blockentity.FlagBlockEntity;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.joml.Math;
import org.joml.Quaternionf;

import java.util.ArrayList;

import static com.github.mim1q.minecells.util.RenderUtils.getGlobalAnimationProgress;


public class FlagBlockEntityRenderer implements BlockEntityRenderer<FlagBlockEntity> {
  private final BiomeBannerBlockEntityModel model;
  private final BiomeBannerBlockEntityModel largeModel;

  public FlagBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
    EntityModelSet loader = ctx.getModelSet();
    this.model = new BiomeBannerBlockEntityModel(loader.bakeLayer(MineCellsRenderers.FLAG_LAYER));
    this.largeModel = new BiomeBannerBlockEntityModel(loader.bakeLayer(MineCellsRenderers.FLAG_LARGE_LAYER));
  }

  @Override
  public int getViewDistance() {
    return 256;
  }

  @Override
  public void render(FlagBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
    var block = entity.getBlockState().getBlock();
    if (!(block instanceof FlagBlock)) {
      return;
    }
    var dir = entity.getBlockState().getValue(FlagBlock.FACING);
    var placement = entity.getBlockState().getValue(FlagBlock.PLACEMENT);
    var world = entity.getLevel();
    var timeOffset = entity.getBlockPos().hashCode();
    var offset = entity.getBlockState().getOffset(world, entity.getBlockPos());
    var large = ((FlagBlock) block).large;
    var usedModel = large ? largeModel : model;
    var strength = (placement == Placement.HORIZONTAL ? 0.2F : 0.125F) * (large ? 0.3F : 1.0F);

    if (world != null && entity.getBlockState().getValue(FlagBlock.WAVING)) {
      float time = getGlobalAnimationProgress();
      usedModel.wave(
        time * (large ? 0.15F : 0.1F),
        timeOffset % 100,
        strength * (1.0F + 0.15F * Math.cos(time * 0.13F)),
        true
      );
    } else {
      usedModel.resetSegments();
    }

    matrices.pushPose();
    var offsetZ = 0F;
    matrices.translate(offset.x(), offset.y(), offset.z());
    switch (placement) {
      case SIDE:
        offsetZ = 7 / 16F;
      case CENTERED:
        matrices.translate(0.5F, 15 / 16F, 0.5F);
        matrices.scale(1F, -1F, -1F);
        matrices.mulPose(new Quaternionf().rotationY(MathUtils.radians(dir.toYRot())));
        matrices.translate(0F, 0F, offsetZ);
        break;
      case HORIZONTAL:
        matrices.translate(0.5F, 0.5F, 0.5F);
        matrices.scale(1F, -1F, -1F);
        matrices.mulPose(new Quaternionf().rotationZ(MathUtils.radians(90F)));
        matrices.mulPose(new Quaternionf().rotationX(MathUtils.radians(-90F + dir.toYRot())));
        matrices.translate(0F, -13 / 16F, 0F);
    }

    ResourceLocation texture = ((FlagBlock) block).texture;
    usedModel.renderToBuffer(matrices, vertexConsumers.getBuffer(usedModel.renderType(texture)), light, overlay, 0xFFFFFFFF);
    matrices.popPose();
  }

  @Override
  public boolean rendersOutsideBoundingBox(FlagBlockEntity blockEntity) {
    return true;
  }

  public static class BiomeBannerBlockEntityModel extends Model {
    private final ModelPart main;

    private final ModelPart[] segments;

    public BiomeBannerBlockEntityModel(ModelPart root) {
      super(RenderType::entityCutout);
      this.main = root.getChild("main");
      var segments = new ArrayList<ModelPart>();
      var parent = this.main;
      for (int i = 0; parent.hasChild("segment" + i); ++i) {
        segments.add(parent.getChild("segment" + i));
        parent = segments.get(i);
      }
      this.segments = segments.toArray(new ModelPart[0]);
    }

    public static LayerDefinition getTexturedModelData(boolean large) {
      MeshDefinition modelData = new MeshDefinition();
      PartDefinition modelPartData = modelData.getRoot();

      var width = large ? 24 : 16;
      var height = 8;
      var segmentCount = large ? 14 : 6;
      var segmentDatas = new PartDefinition[segmentCount];

      PartDefinition dMain = modelPartData.addOrReplaceChild("main",
        CubeListBuilder.create()
          .texOffs(0, 0)
          .addBox(-width / 2F, -1.0F, -1.0F, width, 2.0F, 2.0F),
        PartPose.ZERO
      );

      for (int i = 0; i < segmentCount; i++) {
        var parent = i == 0 ? dMain : segmentDatas[i - 1];
        segmentDatas[i] = parent.addOrReplaceChild("segment" + i,
          CubeListBuilder.create()
            .texOffs(0, 16 + i * height)
            .addBox(-width / 2F, 0F, 0F, width, height, 0F),
          PartPose.offset(0F, i == 0 ? 0F : height, 0F)
        );
      }

      return LayerDefinition.create(modelData, 64, large ? 128 : 64);
    }

    public void setupLargeItemModel() {
      for (int i = 5; i < segments.length; ++i) {
        segments[i].skipDraw = true;
      }
    }

    public void wave(float animationProgress, float offset, float strength, boolean tapered) {
      for (int i = 0; i < this.segments.length; i++) {
        this.segments[i].xRot = Math.sin(animationProgress - i + offset) * strength * (tapered ? i : 1.0F);
      }
    }

    public void resetSegments() {
      for (ModelPart part : segments) {
        part.xRot = 0.0F;
        part.skipDraw = false;
      }
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
      this.main.render(matrices, vertices, light, overlay, color);
    }
  }
}

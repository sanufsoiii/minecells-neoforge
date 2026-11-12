package com.github.mim1q.minecells.client.render.blockentity.portal;

import net.minecraft.client.model.Model;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.block.portal.TeleporterBlock;
import com.github.mim1q.minecells.block.portal.TeleporterBlockEntity;
import com.github.mim1q.minecells.registry.MineCellsRenderers;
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
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class TeleporterBlockEntityRenderer implements BlockEntityRenderer<TeleporterBlockEntity> {
  private static final ResourceLocation TEXTURE = MineCells.createId("textures/blockentity/teleporter_core.png");
  private final TeleporterModel model;

  public TeleporterBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
    model = new TeleporterModel(ctx.bakeLayer(MineCellsRenderers.TELEPORTER_LAYER));
  }

  @Override
  public void render(TeleporterBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
    var vertices = vertexConsumers.getBuffer(RenderType.entityCutout(TEXTURE));
    var dir = entity.getBlockState().getValue(TeleporterBlock.FACING);
    matrices.pushPose();
    matrices.scale(-1.0F, -1.0F, 1.0F);
    matrices.translate(-0.5F, -0.5F, 0.5F);
    matrices.mulPose(dir.getRotation());
    matrices.translate(-0.5F, -1.5F, 0.0F);
    model.render(matrices, vertices, light, overlay, 0xFFFBED, 0xFF7C00);
    matrices.popPose();
  }

  public static class TeleporterModel extends Model {
    private final ModelPart runesFill;
    private final ModelPart runesOutline;
    private final ModelPart portalOutline;
    private final ModelPart portalFill;

    public TeleporterModel(ModelPart root) {
      super(RenderType::entityCutout);
      runesFill = root.getChild("runes_fill");
      runesOutline = root.getChild("runes_outline");
      portalOutline = root.getChild("portal_outline");
      portalFill = root.getChild("portal_fill");
    }

    public static LayerDefinition getTexturedModelData() {
      MeshDefinition modelData = new MeshDefinition();
      PartDefinition modelPartData = modelData.getRoot();
      modelPartData.addOrReplaceChild("runes_outline", CubeListBuilder.create()
        .texOffs(112, 0).addBox(-4.0F, -39.0F, -5.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F))
        .texOffs(96, 0).addBox(-26.0F, -28.0F, -5.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F))
        .texOffs(96, 16).addBox(-30.0F, -8.0F, -5.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F))
        .texOffs(112, 16).addBox(25.0F, -8.0F, -5.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F))
        .texOffs(96, 32).addBox(20.0F, -27.0F, -5.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F))
        .texOffs(96, 48).addBox(-5.0F, 16.0F, -5.05F, 10.0F, 5.0F, 0.0F, new CubeDeformation(0.0F))
        .texOffs(96, 48).mirror().addBox(-5.0F, 16.0F, 5.05F, 10.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(112, 0).mirror().addBox(-4.0F, -39.0F, 5.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(96, 0).mirror().addBox(18.0F, -28.0F, 5.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(96, 16).mirror().addBox(22.0F, -8.0F, 5.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(112, 16).mirror().addBox(-33.0F, -8.0F, 5.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(96, 32).mirror().addBox(-28.0F, -27.0F, 5.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 24.0F, 0.0F));
      modelPartData.addOrReplaceChild("runes_fill", CubeListBuilder.create()
        .texOffs(112, 8).addBox(-4.0F, -39.0F, 0.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F))
        .texOffs(96, 56).addBox(-5.0F, 16.0F, 0.05F, 10.0F, 5.0F, 0.0F, new CubeDeformation(0.0F))
        .texOffs(96, 8).addBox(-26.0F, -28.0F, 0.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F))
        .texOffs(96, 24).addBox(-30.0F, -8.0F, 0.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F))
        .texOffs(112, 24).addBox(25.0F, -8.0F, 0.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F))
        .texOffs(96, 40).addBox(20.0F, -27.0F, 0.05F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F))
        .texOffs(96, 40).mirror().addBox(-28.0F, -27.0F, 10.15F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(112, 8).mirror().addBox(-4.0F, -39.0F, 10.15F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(96, 56).mirror().addBox(-5.0F, 16.0F, 10.15F, 10.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(96, 8).mirror().addBox(18.0F, -28.0F, 10.15F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(96, 24).mirror().addBox(22.0F, -8.0F, 10.15F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(112, 24).mirror().addBox(-33.0F, -8.0F, 10.15F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 24.0F, -5.1F));
      modelPartData.addOrReplaceChild("portal_outline", CubeListBuilder.create().texOffs(0, 0).addBox(-20.0F, -28.0F, 0.0F, 40.0F, 40.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));
      modelPartData.addOrReplaceChild("portal_fill", CubeListBuilder.create().texOffs(0, 40).addBox(-20.0F, -27.0F, 0.0F, 40.0F, 38.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));
      return LayerDefinition.create(modelData, 128, 128);
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) { }

    public void render(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int fillColor, int outlineColor) {
      portalFill.setPos(0, 24, 0);

      portalFill.render(matrices, vertices, 0xF000F0, overlay, fillColor);
      portalOutline.render(matrices, vertices, 0xF000D0, overlay, outlineColor);
      runesFill.render(matrices, vertices, 0xF000F0, overlay, fillColor);
      runesOutline.render(matrices, vertices, 0xF000D0, overlay, outlineColor);
    }
  }
}

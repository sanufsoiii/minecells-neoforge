package com.github.mim1q.minecells.client.render.conjunctivius;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.model.conjunctivius.ConjunctiviusEntityModel;
import com.github.mim1q.minecells.entity.boss.ConjunctiviusEntity;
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
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import java.util.ArrayList;
import java.util.List;

public class ConjunctiviusSpikeRenderer extends RenderLayer<ConjunctiviusEntity, ConjunctiviusEntityModel> {

  private final ConjunctiviusSpikeModel model;
  private final List<MathUtils.PosRotScale> posRotScales = new ArrayList<>();

  public static final ResourceLocation TEXTURE = MineCells.createId("textures/entity/conjunctivius/spike.png");

  public ConjunctiviusSpikeRenderer(RenderLayerParent<ConjunctiviusEntity, ConjunctiviusEntityModel> context, ModelPart spikeRoot) {
    super(context);
    this.model = new ConjunctiviusSpikeModel(spikeRoot);
  }

  public void addPosRotScale(float px, float py, float pz, float rx, float ry, float rz, float s) {
    this.posRotScales.add(MathUtils.PosRotScale.ofDegrees(px, py, pz, rx, ry, rz, s, s, s));
  }

  @Override
  public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, ConjunctiviusEntity entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
    for (MathUtils.PosRotScale posRotScale : this.posRotScales) {
      matrices.pushPose();
      posRotScale.apply(matrices);
      this.model.setupAnim(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
      boolean hurt = entity.hurtTime > 0;
      this.model.renderToBuffer(matrices, vertexConsumers.getBuffer(model.renderType(TEXTURE)), light, OverlayTexture.pack(0.0F, hurt), 0xFFFFFFFF);
      matrices.popPose();
    }
  }

  public static class ConjunctiviusSpikeModel extends EntityModel<ConjunctiviusEntity> {

    private final ModelPart base;
    private final ModelPart spike;

    public ConjunctiviusSpikeModel(ModelPart root) {
      super(RenderType::entityCutout);
      this.base = root.getChild("base");
      this.spike = this.base.getChild("spike");
    }

    public static LayerDefinition getTexturedModelData() {
      MeshDefinition modelData = new MeshDefinition();
      PartDefinition modelPartData = modelData.getRoot();

      PartDefinition dBase = modelPartData.addOrReplaceChild("base",
        CubeListBuilder.create()
          .texOffs(0, 0)
          .addBox(-2.5F, -2.0F, -2.5F, 5, 6, 5, new CubeDeformation(0.05F)),
        PartPose.ZERO
      );

      dBase.addOrReplaceChild("spike",
        CubeListBuilder.create()
          .texOffs(0, 11)
          .addBox(-2.5F, -10.0F, 0.0F, 5, 8, 0)
          .texOffs(0, 6)
          .addBox(0.0F, -10.0F, -2.5F, 0, 8, 5),
        PartPose.ZERO
      );

      return LayerDefinition.create(modelData, 32, 32);
    }

    @Override
    public void setupAnim(ConjunctiviusEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
      entity.spikeOffset.update(animationProgress);
      this.spike.y = entity.spikeOffset.getValue();
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
      this.base.render(matrices, vertices, light, overlay, color);
    }
  }
}

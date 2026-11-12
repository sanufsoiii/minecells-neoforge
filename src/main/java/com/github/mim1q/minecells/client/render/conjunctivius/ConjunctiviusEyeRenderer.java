package com.github.mim1q.minecells.client.render.conjunctivius;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.model.conjunctivius.ConjunctiviusEntityModel;
import com.github.mim1q.minecells.entity.boss.ConjunctiviusEntity;
import com.github.mim1q.minecells.util.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class ConjunctiviusEyeRenderer extends RenderLayer<ConjunctiviusEntity, ConjunctiviusEntityModel> {

  private final static ResourceLocation[] TEXTURES = {
    MineCells.createId("textures/entity/conjunctivius/eye_pink.png"),
    MineCells.createId("textures/entity/conjunctivius/eye_yellow.png"),
    MineCells.createId("textures/entity/conjunctivius/eye_green.png"),
    MineCells.createId("textures/entity/conjunctivius/eye_blue.png")
  };

  private static final ResourceLocation EYELID_TEXTURE = MineCells.createId("textures/entity/conjunctivius/eyelid.png");

  private final ConjunctiviusEyeModel model;

  public ConjunctiviusEyeRenderer(RenderLayerParent<ConjunctiviusEntity, ConjunctiviusEntityModel> context, ModelPart eyeRoot) {
    super(context);
    this.model = new ConjunctiviusEyeModel(eyeRoot);
  }

  @Override
  public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, ConjunctiviusEntity entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {

    renderEyelid(matrices, vertexConsumers, light, entity, animationProgress);

    matrices.pushPose();
    {
      matrices.translate(0.0F, 0.2F, -15.5F / 16.0F);
      this.model.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
      RenderType renderLayer = RenderType.entityCutout(this.getTexture(entity));
      VertexConsumer vertexConsumer = vertexConsumers.getBuffer(renderLayer);
      this.model.renderToBuffer(matrices, vertexConsumer, 0xF000F0, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
    }
    matrices.popPose();
  }

  public ResourceLocation getTexture(ConjunctiviusEntity entity) {
    ConjunctiviusEntity.EyeState state = entity.getEyeState();
    if (state == ConjunctiviusEntity.EyeState.SHAKING) {
      return TEXTURES[(entity.tickCount / 2) % TEXTURES.length];
    }
    return TEXTURES[state.index];
  }

  private void renderEyelid(
    PoseStack matrices,
    MultiBufferSource vertexConsumers,
    int light,
    ConjunctiviusEntity entity,
    float animationProgress
  ) {
    matrices.pushPose();
    {
      matrices.translate(0.0f, 0.25f, -1.0f);
      matrices.mulPose(Axis.ZP.rotationDegrees(180.0F));

      var frame = entity.getEyelidFrame(animationProgress);
      var minV = frame * 0.2f;
      var maxV = minV + 0.2f;

      var buffer = vertexConsumers.getBuffer(RenderType.entityCutoutNoCull(EYELID_TEXTURE));
      var overlay = OverlayTexture.pack(0.0f, entity.hurtTime > 0);

      RenderUtils.drawBillboard(
        buffer,
        matrices,
        light,
        2.0f,
        2.0f,
        0.0f,
        1.0f,
        minV,
        maxV,
        0xFFFFFFFF,
        overlay
      );
    }
    matrices.popPose();
  }

  public static class ConjunctiviusEyeModel extends EntityModel<ConjunctiviusEntity> {

    private final ModelPart eye;
    private final ModelPart highlight;

    public ConjunctiviusEyeModel(ModelPart root) {
      super(RenderType::eyes);
      this.eye = root.getChild("eye");
      this.highlight = root.getChild("highlight");
    }

    public static LayerDefinition getTexturedModelData() {
      MeshDefinition modelData = new MeshDefinition();
      PartDefinition modelPartData = modelData.getRoot();

      modelPartData.addOrReplaceChild("eye",
        CubeListBuilder.create()
          .texOffs(0, 0)
          .addBox(-5.5F, -5.5F, 0.0F, 11, 11, 0),
        PartPose.ZERO
      );

      modelPartData.addOrReplaceChild("highlight",
        CubeListBuilder.create()
          .texOffs(0, 11)
          .addBox(0.0F, 0.0F, 0.0F, 5, 4, 0),
        PartPose.offset(1.0F, -5.0F, -0.25F)
      );

      return LayerDefinition.create(modelData, 32, 16);
    }

    @Override
    public void setAngles(ConjunctiviusEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
      if (entity.isForDisplay()) {
        this.eye.setPos(2.5F, 0.0F, -0.01F);
        this.highlight.setPos(1.0F, -5.0F, -0.25F);
        return;
      }

      Entity player = Minecraft.getInstance().getCameraEntity();
      if (player != null) {
        Vec3 rotatedDiff = entity.getEyeOffset(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));

        this.eye.x = (float) rotatedDiff.x;
        this.eye.y = (float) rotatedDiff.y;
        this.highlight.z = -0.25F;
      }
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
      matrices.pushPose();
      this.eye.render(matrices, vertices, light, overlay, color);
      this.highlight.render(matrices, vertices, light, overlay, color);
      matrices.popPose();
    }
  }
}

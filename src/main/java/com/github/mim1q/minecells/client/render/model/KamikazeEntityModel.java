package com.github.mim1q.minecells.client.render.model;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.KamikazeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

import static net.minecraft.util.Mth.DEG_TO_RAD;

public class KamikazeEntityModel extends EntityModel<KamikazeEntity> {

  private final ModelPart root;
  private final ModelPart bulb;
  private final ModelPart lowerLeftWing;
  private final ModelPart upperLeftWing;
  private final ModelPart lowerRightWing;
  private final ModelPart upperRightWing;

  private int fuse = -1;

  public KamikazeEntityModel(ModelPart root) {
    this.root = root.getChild("root");
    this.bulb = root.getChild("bulb");
    this.lowerLeftWing = this.root.getChild("lower_left_wing");
    this.upperLeftWing = this.lowerLeftWing.getChild("upper_left_wing");
    this.lowerRightWing = this.root.getChild("lower_right_wing");
    this.upperRightWing = this.lowerRightWing.getChild("upper_right_wing");
  }

  public static LayerDefinition getTexturedModelData() {
    MeshDefinition modelData = new MeshDefinition();
    PartDefinition modelPartData = modelData.getRoot();

    PartDefinition dRoot = modelPartData.addOrReplaceChild("root",
      CubeListBuilder.create()
        .texOffs(0, 0)
        .addBox(-1.5F, -1.0F, 0.0F, 3, 1, 0, new CubeDeformation(0.01F))
        .texOffs(12, 18)
        .addBox(-1.5F, -5.0F, -1.0F, 3, 4, 2),
      PartPose.offset(0.0F, 18.0F, 0.0F));

    modelPartData.addOrReplaceChild("bulb",
      CubeListBuilder.create()
        .texOffs(0, 0)
        .addBox(-3.0F, 0.0F, -3.0F, 6, 6, 6),
      PartPose.offset(0.0F, 18.0F, 0.0F));

    PartDefinition dLowerLeftWing = dRoot.addOrReplaceChild("lower_left_wing",
      CubeListBuilder.create()
        .texOffs(18, 0)
        .addBox(0.0F, -3.0F, 0.0F, 6, 6, 0, new CubeDeformation(0.01F)),
      PartPose.offsetAndRotation(1.0F, -3.5F, 0.0F, 20.0F * DEG_TO_RAD, 0.0F, 15.0F * DEG_TO_RAD));

    dLowerLeftWing.addOrReplaceChild("upper_left_wing",
      CubeListBuilder.create()
        .texOffs(0, 18)
        .addBox(-1.0F, -6.0F, 0.0F, 6, 6, 0, new CubeDeformation(0.01F)),
      PartPose.offset(1.0F, -2.0F, 0.0F));

    PartDefinition dLowerRightWing = dRoot.addOrReplaceChild("lower_right_wing",
      CubeListBuilder.create()
        .texOffs(12, 12)
        .addBox(-6.0F, -3.0F, 0.0F, 6, 6, 0, new CubeDeformation(0.01F)),
      PartPose.offsetAndRotation(-1.0F, -3.5F, 0.0F, 20.0F * DEG_TO_RAD, 0.0F, -15.0F * DEG_TO_RAD));

    dLowerRightWing.addOrReplaceChild("upper_right_wing",
      CubeListBuilder.create()
        .texOffs(0, 12)
        .addBox(-5.0F, -6.0F, 0.0F, 6, 6, 0, new CubeDeformation(0.01F)),
      PartPose.offset(-1.0F, -2.0F, 0.0F));

    return LayerDefinition.create(modelData, 32, 32);
  }

  @Override
  public void setAngles(KamikazeEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
    if (entity.isSleeping()) {
      this.lowerLeftWing.yRot = 45.0F * DEG_TO_RAD;
      this.upperLeftWing.xRot = 120.0F * DEG_TO_RAD;

    } else {
      this.lowerLeftWing.yRot = Mth.sin(animationProgress * 0.8F) * DEG_TO_RAD * 45.0F;
      this.upperLeftWing.xRot = -Mth.sin(animationProgress * 0.8F + 1.5F) * DEG_TO_RAD * 45.0F;
      this.upperLeftWing.xRot += 45.0F * DEG_TO_RAD;

    }

    entity.rotation.update(animationProgress);
    this.root.xRot = entity.rotation.getValue() * DEG_TO_RAD;
    this.bulb.xRot = this.root.xRot;

    this.lowerRightWing.yRot = -this.lowerLeftWing.yRot;
    this.upperRightWing.xRot = this.upperLeftWing.xRot;

    this.fuse = entity.getFuse();
  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    this.root.render(matrices, vertices, light, overlay, color);

    matrices.pushPose();
    if (this.fuse < 30 && this.fuse >= 0 && this.fuse / 2 % 3 == 0) {
      overlay = OverlayTexture.pack(OverlayTexture.u(1.0F), 10);
    }
    this.bulb.render(matrices, vertices, light, overlay, 0xFFFFFFFF);
    matrices.popPose();
  }
}

package com.github.mim1q.minecells.client.render.model;

import net.minecraft.client.model.EntityModel;

import com.github.mim1q.minecells.entity.FlyEntity;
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
import net.minecraft.client.renderer.RenderType;

public class FlyEntityModel<T extends FlyEntity> extends EntityModel<T> {
  private final ModelPart root;
  private final ModelPart body;
  private final ModelPart[] leftWing = new ModelPart[2];
  private final ModelPart[] rightWing = new ModelPart[2];
  private final ModelPart leftTooth;
  private final ModelPart rightTooth;
  private final ModelPart biteTooth;

  public FlyEntityModel(ModelPart root) {
    super(RenderType::entityCutout);
    this.root = root.getChild("root");
    this.body = this.root.getChild("body");
    this.leftWing[0] = this.body.getChild("left_wing_0");
    this.leftWing[1] = this.leftWing[0].getChild("left_wing_1");
    this.rightWing[0] = this.body.getChild("right_wing_0");
    this.rightWing[1] = this.rightWing[0].getChild("right_wing_1");
    this.leftTooth = this.body.getChild("left_tooth");
    this.rightTooth = this.body.getChild("right_tooth");
    this.biteTooth = this.body.getChild("bite_tooth");
  }

  @Override
  public void setupAnim(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
    leftWing[0].zRot = (float) Math.sin(animationProgress * 0.5F) * 0.75F;
    leftWing[1].zRot = (float) Math.sin(animationProgress * 0.5F - 0.8F);
    body.y = (float) Math.sin(animationProgress * 0.5F + 1.5F) * 2.0F;

    entity.bite.update(animationProgress);
    var bite = entity.bite.getValue();

    biteTooth.yScale = bite;
    biteTooth.zScale = bite;
    biteTooth.xRot = MathUtils.radians((1 - bite) * 160F);
    rightTooth.zRot = MathUtils.radians(bite * 20F);
    leftTooth.zRot = -rightTooth.zRot;
    leftWing[0].zRot = MathUtils.lerp(leftWing[0].zRot, MathUtils.radians(-60F), bite * 0.75F);
    leftWing[1].zRot = MathUtils.lerp(leftWing[0].zRot, MathUtils.radians(-30F), bite * 0.25F);
    body.y = MathUtils.lerp(body.y, (float) Math.sin(animationProgress * 2F), bite * 0.75F);
    body.xRot = bite * -0.5F;

    rightWing[0].zRot = -leftWing[0].zRot;
    rightWing[1].zRot = -leftWing[1].zRot;
  }

  @Override
  public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
    this.root.render(matrices, vertices, light, overlay, color);
  }

  public static LayerDefinition getTexturedModelData() {
    var modelData = new MeshDefinition();
    var modelPartData = modelData.getRoot();
    var root = modelPartData.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 20.0F, 0.0F));
    var body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
    body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 7.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.8727F, 0.0F, 0.0F));
    body.addOrReplaceChild("bite_tooth", CubeListBuilder.create().texOffs(0, 32).addBox(0.0F, -15.0F, -12.0F, 0.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -5.0F));
    body.addOrReplaceChild("left_tooth", CubeListBuilder.create()
      .texOffs(0, 4).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
      .texOffs(4, 4).addBox(-1.0F, 0.0F, -4.0F, 2.0F, 0.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 1.0F, -5.0F, 1.4835F, 0.0F, 0.0F));
    body.addOrReplaceChild("right_tooth", CubeListBuilder.create()
      .texOffs(0, 0).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
      .texOffs(4, 0).addBox(-1.0F, 0.0F, -4.0F, 2.0F, 0.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.25F, 1.0F, -5.0F, 1.4835F, 0.0F, 0.0F));
    var leftWing0 = body.addOrReplaceChild("left_wing_0", CubeListBuilder.create().texOffs(21, 0).addBox(0.0F, 0.0F, -3.0F, 8.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, -2.0F, 1.0F));
    leftWing0.addOrReplaceChild("left_wing_1", CubeListBuilder.create().texOffs(0, 24).addBox(0.0F, 0.0F, -3.0F, 8.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(8.0F, 0.0F, 0.0F));
    var rightWing0 = body.addOrReplaceChild("right_wing_0", CubeListBuilder.create().texOffs(21, 0).mirror().addBox(-8.0F, 0.0F, -3.0F, 8.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-4.0F, -2.0F, 1.0F));
    rightWing0.addOrReplaceChild("right_wing_1", CubeListBuilder.create().texOffs(0, 24).mirror().addBox(-8.0F, 0.0F, -3.0F, 8.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-8.0F, 0.0F, 0.0F));
    return LayerDefinition.create(modelData, 64, 64);
  }
}

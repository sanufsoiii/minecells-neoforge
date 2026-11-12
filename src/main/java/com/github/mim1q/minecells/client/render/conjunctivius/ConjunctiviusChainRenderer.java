package com.github.mim1q.minecells.client.render.conjunctivius;

import net.minecraft.client.resources.model.ModelResourceLocation;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.client.render.model.conjunctivius.ConjunctiviusEntityModel;
import com.github.mim1q.minecells.entity.ai.goal.TimedActionGoal;
import com.github.mim1q.minecells.entity.boss.ConjunctiviusEntity;
import com.github.mim1q.minecells.util.MathUtils;
import com.github.mim1q.minecells.util.MathUtils.PosRotScale;
import com.github.mim1q.minecells.util.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class ConjunctiviusChainRenderer extends RenderLayer<ConjunctiviusEntity, ConjunctiviusEntityModel> {
  private final static ResourceLocation MODEL_ID = MineCells.createId("misc/conjunctivius/chain");
  private final static ResourceLocation DASH_MODEL_ID = MineCells.createId("misc/conjunctivius/dash_chain");

  private final BakedModel model;
  private final BakedModel dashModel;

  public ConjunctiviusChainRenderer(
    RenderLayerParent<ConjunctiviusEntity, ConjunctiviusEntityModel> context,
     ModelManager modelManager
  ) {
    super(context);
    model = modelManager.getModel(ModelResourceLocation.standalone(MODEL_ID));
    dashModel = modelManager.getModel(ModelResourceLocation.standalone(DASH_MODEL_ID));
  }

  @Override
  public void render(
    PoseStack matrices,
    MultiBufferSource vertexConsumers,
    int light,
    ConjunctiviusEntity entity,
    float limbAngle,
    float limbDistance,
    float tickDelta,
    float animationProgress,
    float headYaw,
    float headPitch
  ) {
    if (entity.isForDisplay()) {
      return;
    }

    var startPos = entity.getPosition(tickDelta);

    var vertices = vertexConsumers.getBuffer(RenderType.cutout());
    var stage = entity.getStage();
    if (stage < 2) {
      renderChain(
        entity, matrices, vertices, startPos,
        Vec3.atBottomCenterOf(entity.getRightAnchor()),
        entity.getYRot(), new Vector3f(2.2F, 0.85F, 0.0F), false
      );
    }
    if (stage < 4) {
      renderChain(
        entity, matrices, vertices, startPos,
        Vec3.atBottomCenterOf(entity.getLeftAnchor()),
        entity.getYRot(), new Vector3f(-2.2F, 0.85F, 0.0F), false
      );
    }
    if (stage < 6) {
      renderChain(
        entity, matrices, vertices, startPos,
        Vec3.atBottomCenterOf(entity.getTopAnchor().above()),
        entity.getYRot(), new Vector3f(0.0F, -1.75F, 0.0F), false
      );
    }

    var dashVertices = vertexConsumers.getBuffer(RenderType.translucent());
    if (entity.getDashState() == TimedActionGoal.State.CHARGE) {
      var target = entity.getDashTarget();
      if (!target.equals(Vec3.ZERO)) {
        renderChain(
          entity, matrices, dashVertices, startPos,
          target,
          entity.getYRot(), new Vector3f(0.0F, 0.0F, 0.0F), true
        );
      }
    }
  }

  protected void renderChain(
    ConjunctiviusEntity entity,
    PoseStack matrices,
    VertexConsumer vertices,
    Vec3 startPos,
    Vec3 targetPos,
    float headYaw,
    Vector3f offset,
    boolean isDash
  ) {
    var modelToUse = isDash ? dashModel : model;

    matrices.pushPose();
    matrices.scale(0.75F, 0.75F, 0.75F);
    startPos = startPos.add(0.0D, -offset.y * 2.0D + 3.0D, 0.01 - offset.z * 1.5D);
    var direction = targetPos.subtract(startPos);
    var normDir = direction.normalize().scale(0.75);
    direction = direction.yRot(MathUtils.radians(headYaw));
    direction = direction.add(-offset.x * 1.5D, 0.0D, 0.0);

    var rx = (float) -Math.atan2(direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z));
    var ry = (float) -Math.atan2(direction.x, direction.z);
    var posRotScale = MathUtils.PosRotScale.ofRadians(
      offset,
      new Vector3f(rx, ry, 0.0F),
      new Vector3f(1.0F, 1.0F, 1.0F)
    );
    posRotScale.apply(matrices);
    var count = (int) (direction.length());
    matrices.translate(-0.5, -0.5, -1.25);

    var lightPos = startPos.add(-offset.x * 1.5, 0.0, offset.z);
    var light = 0xF000F0;
    for (int i = 0; i < count; i++) {
      if (!isDash) {
        var lightLevel = entity.level().getMaxLocalRawBrightness(BlockPos.containing(lightPos));
        light = LightTexture.pack(lightLevel, lightLevel);
        lightPos = lightPos.add(normDir);
      }
      RenderUtils.renderBakedModel(modelToUse, entity.getRandom(), light, matrices, vertices);
      matrices.translate(0.0F, 0.0F, -1.0F);
    }
    matrices.popPose();
  }
}

package com.github.mim1q.minecells.client.render.nonliving.projectile;

import net.minecraft.client.resources.model.ModelResourceLocation;

import com.github.mim1q.minecells.MineCells;
import com.github.mim1q.minecells.entity.nonliving.projectile.CustomArrowEntity;
import com.github.mim1q.minecells.item.weapon.bow.CustomArrowType;
import com.github.mim1q.minecells.util.RenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;

public class CustomArrowEntityRenderer extends EntityRenderer<CustomArrowEntity> {
  private final HashMap<CustomArrowType, BakedModel> MODELS = new HashMap<>();

  public CustomArrowEntityRenderer(EntityRendererProvider.Context ctx) {
    super(ctx);
    CustomArrowType.getAllNames().forEach(name -> {
      var model = ctx.getModelManager().getModel(ModelResourceLocation.standalone(MineCells.createId("arrow/" + name)));
      MODELS.put(CustomArrowType.get(name), model);
    });
  }

  @Override
  public void render(CustomArrowEntity entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
    super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    var model = MODELS.get(entity.getArrowType());

    matrices.pushPose();
    {
      matrices.mulPose(Axis.YP.rotationDegrees(180f + entity.getYRot()));
      matrices.mulPose(Axis.XP.rotationDegrees(entity.getXRot()));

      if (entity.getArrowType() == CustomArrowType.FIREBRANDS) {
        var time = (entity.tickCount + tickDelta) * -30f;
        matrices.mulPose(Axis.XP.rotationDegrees(time));
      }

      matrices.translate(-0.5, -0.5, 0.0);
      RenderUtils.renderBakedModel(model, entity.level().getRandom(), light, matrices, vertexConsumers.getBuffer(RenderType.cutout()));
    }
    matrices.popPose();
  }

  @Override
  public ResourceLocation getTextureLocation(CustomArrowEntity entity) {
    return null;
  }
}

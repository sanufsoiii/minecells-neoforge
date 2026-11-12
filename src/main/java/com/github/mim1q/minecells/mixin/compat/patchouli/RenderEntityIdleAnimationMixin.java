package com.github.mim1q.minecells.mixin.compat.patchouli;

import com.github.mim1q.minecells.entity.MineCellsEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.page.PageEntity")
public abstract class RenderEntityIdleAnimationMixin {
  @Inject(
    method = "renderEntity(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/entity/Entity;FFFFF)V",
    at = @At("HEAD"),
    cancellable = true
  )
  private static void minecells$onRenderEntity(GuiGraphics graphics, Entity entity, float x, float y, float rotation, float renderScale, float offset, CallbackInfo ci) {
    if (entity instanceof MineCellsEntity) {
      entity.tickCount = 10;
      var ms = graphics.pose();
      ms.pushPose();
      {
        ms.translate(x, y + 64, 50);
        ms.mulPose(Axis.YP.rotationDegrees(rotation));
        ms.scale(renderScale, -renderScale, renderScale);
        ms.translate(0, offset, 0);

        var erd = Minecraft.getInstance().getEntityRenderDispatcher();

        RenderSystem.disableColorLogicOp();
        erd.setRenderShadow(false);
        erd.render(entity, 0, 0, 0, 0, 0f, ms, graphics.bufferSource(), 0xF000F0);
        graphics.bufferSource().endBatch();
      }
      ms.popPose();
      ci.cancel();
    }
  }
}

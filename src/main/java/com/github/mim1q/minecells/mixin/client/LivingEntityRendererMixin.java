package com.github.mim1q.minecells.mixin.client;

import com.github.mim1q.minecells.client.render.feature.MineCellsEffectsFeatureRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> {

  @Shadow
  protected abstract boolean addFeature(RenderLayer<Entity, EntityModel<Entity>> feature);

  @SuppressWarnings({"rawtypes", "unchecked"})
  @Inject(method = "<init>(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;Lnet/minecraft/client/model/EntityModel;F)V", at = @At("TAIL"))
  public void init(EntityRendererProvider.Context ctx, EntityModel<Entity> model, float shadowRadius, CallbackInfo ci) {
    LivingEntityRenderer<T, M> renderer = (LivingEntityRenderer) (Object) this;
    this.addFeature(new MineCellsEffectsFeatureRenderer(renderer));
  }
}

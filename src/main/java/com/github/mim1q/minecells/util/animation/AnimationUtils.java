package com.github.mim1q.minecells.util.animation;

import org.joml.Math;

import java.util.function.Consumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import static com.github.mim1q.minecells.util.MathUtils.radians;
import static net.minecraft.util.Mth.EPSILON;
import static net.minecraft.util.Mth.DEG_TO_RAD;


public class AnimationUtils {
  public static void bipedWalk(float limbAngle, float limbDistance, ModelPart root, ModelPart rightLeg, ModelPart leftLeg, ModelPart rightArm, ModelPart leftArm, ModelPart lowerTorso, ModelPart upperTorso) {
    float rightLegPitch = Mth.sin(limbAngle * 0.5F) * limbDistance;

    rightLeg.xRot = rightLegPitch;
    leftLeg.xRot = -rightLegPitch;
    leftArm.xRot = -rightLegPitch;
    rightArm.xRot = rightLegPitch;

    root.y = 24.0F - Mth.abs(Mth.sin((limbAngle + Mth.PI) * 0.5F)) * limbDistance;

    float torso = Mth.sin(limbAngle + Mth.PI) * limbDistance * DEG_TO_RAD;
    if (upperTorso != null) {
      upperTorso.xRot = torso;
    }
    if (lowerTorso != null) {
      lowerTorso.xRot = torso;
    }
  }

  public static void rotateHead(float headYaw, float headPitch, ModelPart head) {
    head.yRot = headYaw * DEG_TO_RAD;
    head.xRot = headPitch * DEG_TO_RAD;
  }

  public static void lerpModelPartRotation(ModelPart part, float pitch, float yaw, float roll, float delta) {
    part.xRot = Mth.lerp(delta, part.xRot, pitch * DEG_TO_RAD);
    part.yRot = Mth.lerp(delta, part.yRot, yaw * DEG_TO_RAD);
    part.zRot = Mth.lerp(delta, part.zRot, roll * DEG_TO_RAD);
  }

  public static float wobble(float progress, float speed, float scale, float offset) {
    return Math.sin(radians(offset) + progress * speed) * radians(scale);
  }

  public static float wobble(float progress, float speed, float scale) {
    return wobble(progress, speed, scale, 0);
  }

  public static float wobble(float progress, float speed) {
    return wobble(progress, speed, 1F);
  }

  public static void lerpAngles(ModelPart bone, Float pitchDeg, Float yawDeg, Float rollDeg, float delta) {
    if (pitchDeg != null) bone.xRot = Mth.lerp(delta, bone.xRot, radians(pitchDeg));
    if (yawDeg != null) bone.yRot = Mth.lerp(delta, bone.yRot, radians(yawDeg));
    if (rollDeg != null) bone.zRot = Mth.lerp(delta, bone.zRot, radians(rollDeg));
  }

  public static void lerpAngles(ModelPart bone, float pitchDeg, float yawDeg, float rollDeg, float delta) {
    bone.xRot = Mth.lerp(delta, bone.xRot, radians(pitchDeg));
    bone.yRot = Mth.lerp(delta, bone.yRot, radians(yawDeg));
    bone.zRot = Mth.lerp(delta, bone.zRot, radians(rollDeg));
  }

  public static void animate(AnimationProperty animation, Consumer<Float> animationPlayer, float animationProgress) {
    var delta = animation.update(animationProgress);
    if (delta > EPSILON) animationPlayer.accept(delta);
  }
}

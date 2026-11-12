package dev.mim1q.gimm1q.network;

import net.minecraft.util.profiling.jfr.Environment;

import dev.mim1q.gimm1q.network.s2c.CameraShakeS2CPacket;
import dev.mim1q.gimm1q.network.s2c.ValueCalculatorSyncS2CPacket;
import dev.mim1q.gimm1q.registry.ValueCalculatorResourceReloader;
import dev.mim1q.gimm1q.screenshake.ScreenShakeAccessor;
import dev.mim1q.gimm1q.screenshake.ScreenShakeModifiers;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal

public class Gimm1qClientNetworkHandler {
    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(CameraShakeS2CPacket.ID, (msg, ctx) -> {
            LocalPlayer player = ctx.player();
            if (player == null) return;
            var intensity = msg.intensity();
            if (!msg.modifierName().isBlank()) {
                intensity *= ScreenShakeModifiers.getModifier(msg.modifierName());
            }
            ((ScreenShakeAccessor) player).shakeCamera(intensity, msg.duration());
        });

        ClientPlayNetworking.registerGlobalReceiver(ValueCalculatorSyncS2CPacket.ID, (msg, ctx) ->
            ctx.client().doRunTask(() -> ValueCalculatorResourceReloader.INSTANCE.replaceWith(msg.map()))
        );
    }
}

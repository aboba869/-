package com.gtamod.mixin;

import com.gtamod.client.ClientState;
import com.gtamod.data.Organ;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Скрывает части модели игрока, если соответствующий орган продан. */
@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {

    @Inject(method = "setModelPose", at = @At("TAIL"))
    private void gtamod$hideParts(AbstractClientPlayerEntity player, CallbackInfo ci) {
        int mask = ClientState.ORGANS.getOrDefault(player.getUuid(), 0);
        if (mask == 0) return;
        PlayerEntityModel<AbstractClientPlayerEntity> m = ((PlayerEntityRenderer) (Object) this).getModel();
        if ((mask & Organ.LEFT_ARM.bit()) != 0) {
            m.leftArm.visible = false;
            m.leftSleeve.visible = false;
        }
        if ((mask & Organ.RIGHT_ARM.bit()) != 0) {
            m.rightArm.visible = false;
            m.rightSleeve.visible = false;
        }
        if ((mask & Organ.LEFT_LEG.bit()) != 0) {
            m.leftLeg.visible = false;
            m.leftPants.visible = false;
        }
        if ((mask & Organ.RIGHT_LEG.bit()) != 0) {
            m.rightLeg.visible = false;
            m.rightPants.visible = false;
        }
    }

    @Inject(method = "renderRightArm", at = @At("HEAD"), cancellable = true)
    private void gtamod$noRightArm(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                                   AbstractClientPlayerEntity player, CallbackInfo ci) {
        if ((ClientState.ORGANS.getOrDefault(player.getUuid(), 0) & Organ.RIGHT_ARM.bit()) != 0) ci.cancel();
    }

    @Inject(method = "renderLeftArm", at = @At("HEAD"), cancellable = true)
    private void gtamod$noLeftArm(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                                  AbstractClientPlayerEntity player, CallbackInfo ci) {
        if ((ClientState.ORGANS.getOrDefault(player.getUuid(), 0) & Organ.LEFT_ARM.bit()) != 0) ci.cancel();
    }
}

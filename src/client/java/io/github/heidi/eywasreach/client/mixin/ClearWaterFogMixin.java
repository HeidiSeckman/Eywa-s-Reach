package io.github.heidi.eywasreach.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class ClearWaterFogMixin {
    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void eywasReach$clearWaterFog(Camera camera, BackgroundRenderer.FogType fogType, float viewDistance, boolean thickFog, float tickDelta, CallbackInfo ci) {
        if (camera.getSubmersionType() == CameraSubmersionType.WATER) {
            RenderSystem.setShaderFogStart(96.0f);
            RenderSystem.setShaderFogEnd(192.0f);
        }
    }
}

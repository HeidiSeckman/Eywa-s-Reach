package io.github.heidi.eywasreach.client;

import io.github.heidi.eywasreach.IkranMountManager;
import io.github.heidi.eywasreach.TulkunManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.render.entity.PlayerEntityRenderer;

public class EywaSReachClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EywasReachSkyRenderer.register();
        IkranClientControls.register();
        EntityModelLayerRegistry.registerModelLayer(NeonIkranRenderer.IKRAN_LAYER, IkranModel::getTexturedModelData);
        EntityRendererRegistry.register(IkranMountManager.IKRAN_TYPE, NeonIkranRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(TulkunRenderer.TULKUN_LAYER, TulkunModel::getTexturedModelData);
        EntityRendererRegistry.register(TulkunManager.TULKUN_TYPE, TulkunRenderer::new);

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                registrationHelper.register(new NaviTailFeatureRenderer(playerRenderer));
            }
        });
    }
}

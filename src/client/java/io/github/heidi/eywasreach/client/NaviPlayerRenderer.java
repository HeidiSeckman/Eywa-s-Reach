package io.github.heidi.eywasreach.client;

import io.github.heidi.eywasreach.EywaSReach;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.util.Identifier;

public class NaviPlayerRenderer extends PlayerEntityRenderer {
    private static final Identifier[] NAVI_SKINS = {
        Identifier.of(EywaSReach.MOD_ID, "textures/entity/navi/navi_teal.png"),
        Identifier.of(EywaSReach.MOD_ID, "textures/entity/navi/navi_blue.png"),
        Identifier.of(EywaSReach.MOD_ID, "textures/entity/navi/navi_grey_red.png")
    };

    public NaviPlayerRenderer(EntityRendererFactory.Context ctx) { super(ctx, false); }

    @Override
    public Identifier getTexture(AbstractClientPlayerEntity player) {
        return NAVI_SKINS[Math.abs(player.getUuid().hashCode()) % NAVI_SKINS.length];
    }
}

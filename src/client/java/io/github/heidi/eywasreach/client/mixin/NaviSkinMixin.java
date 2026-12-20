package io.github.heidi.eywasreach.client.mixin;

import io.github.heidi.eywasreach.EywaSReach;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.concurrent.ThreadLocalRandom;

@Mixin(AbstractClientPlayerEntity.class)
public class NaviSkinMixin {
    private static final int SESSION_OFFSET = ThreadLocalRandom.current().nextInt(3);
    private static final Identifier[] NAVI_SKINS = {
        Identifier.of(EywaSReach.MOD_ID, "textures/entity/navi/navi_teal.png"),
        Identifier.of(EywaSReach.MOD_ID, "textures/entity/navi/navi_blue.png"),
        Identifier.of(EywaSReach.MOD_ID, "textures/entity/navi/navi_grey_red.png")
    };

    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void eywasReach$naviSkin(CallbackInfoReturnable<SkinTextures> cir) {
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        SkinTextures orig = cir.getReturnValue();
        int idx = Math.abs(self.getUuid().hashCode() + SESSION_OFFSET) % NAVI_SKINS.length;
        Identifier tex = NAVI_SKINS[idx];
        cir.setReturnValue(new SkinTextures(tex, orig.textureUrl(), orig.capeTexture(), orig.elytraTexture(), orig.model(), orig.secure()));
    }
}

package io.github.heidi.eywasreach.client;

import io.github.heidi.eywasreach.IkranEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;

public class NeonIkranRenderer extends MobEntityRenderer<IkranEntity, IkranModel> {
    public static final EntityModelLayer IKRAN_LAYER = new EntityModelLayer(Identifier.of("eywas-reach", "ikran"), "main");
    private static final Identifier TEXTURE = Identifier.of("eywas-reach", "textures/entity/neon_ikran.png");
    private static final float SCALE = 2.5f;
    private static final int[] TINTS = {
        0xFFFFFFFF, // 0: Original Hot Pink / Purple
        0xFF55FFFF, // 1: Electric Cyan
        0xFFCC66FF, // 2: Biolume Violet
        0xFFFFEE55, // 3: Solar Gold
        0xFF55FF88, // 4: Emerald Green
        0xFFFF7766  // 5: Sunset Coral
    };

    public NeonIkranRenderer(EntityRendererFactory.Context context) {
        super(context, new IkranModel(context.getPart(IKRAN_LAYER)), 1.2f * SCALE);
    }

    @Override
    protected void scale(IkranEntity entity, MatrixStack matrices, float amount) {
        matrices.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public void render(IkranEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        int tint = TINTS[Math.abs(entity.getVariant()) % TINTS.length];
        super.render(entity, yaw, tickDelta, matrices, layer -> {
            var base = vertexConsumers.getBuffer(layer);
            return new net.minecraft.client.render.VertexConsumer() {
                public net.minecraft.client.render.VertexConsumer vertex(float x, float y, float z) { return base.vertex(x, y, z); }
                public net.minecraft.client.render.VertexConsumer color(int r, int g, int b, int a) {
                    return base.color(
                        (r * ColorHelper.Argb.getRed(tint)) / 255,
                        (g * ColorHelper.Argb.getGreen(tint)) / 255,
                        (b * ColorHelper.Argb.getBlue(tint)) / 255,
                        a
                    );
                }
                public net.minecraft.client.render.VertexConsumer texture(float u, float v) { return base.texture(u, v); }
                public net.minecraft.client.render.VertexConsumer overlay(int u, int v) { return base.overlay(u, v); }
                public net.minecraft.client.render.VertexConsumer light(int u, int v) { return base.light(u, v); }
                public net.minecraft.client.render.VertexConsumer normal(float x, float y, float z) { return base.normal(x, y, z); }
            };
        }, light);
    }

    @Override
    public Identifier getTexture(IkranEntity entity) {
        return TEXTURE;
    }
}

package io.github.heidi.eywasreach.client;

import io.github.heidi.eywasreach.TulkunEntity;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import java.util.List;

public class TulkunRenderer extends MobEntityRenderer<TulkunEntity, TulkunModel> {
    public static final EntityModelLayer TULKUN_LAYER = new EntityModelLayer(Identifier.of("eywas-reach", "tulkun"), "main");
    private static final Identifier TEXTURE = Identifier.of("eywas-reach", "textures/entity/tulkun.png");
    private static final List<Integer> TINTS = List.of(0xFFFFFFFF, 0xFFFF77EE, 0xFFBB77FF, 0xFF66FFAA, 0xFFFFDD66, 0xFFDDF5FF);

    public TulkunRenderer(EntityRendererFactory.Context context) {
        super(context, new TulkunModel(context.getPart(TULKUN_LAYER)), 2.8f);
    }

    @Override
    protected void scale(TulkunEntity entity, MatrixStack matrices, float amount) {
        float s = entity.isTulkunBaby() ? 1.1f : 2.8f;
        matrices.scale(s, s, s);
    }

    @Override
    public void render(TulkunEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        int tint = TINTS.get(Math.abs(entity.getVariant()) % TINTS.size());
        super.render(entity, yaw, tickDelta, matrices, layer -> {
            VertexConsumer base = vertexConsumers.getBuffer(layer);
            return new VertexConsumer() {
                public VertexConsumer vertex(float x, float y, float z) { return base.vertex(x, y, z); }
                public VertexConsumer color(int r, int g, int b, int a) {
                    return base.color((r * ColorHelper.Argb.getRed(tint)) / 255, (g * ColorHelper.Argb.getGreen(tint)) / 255, (b * ColorHelper.Argb.getBlue(tint)) / 255, a);
                }
                public VertexConsumer texture(float u, float v) { return base.texture(u, v); }
                public VertexConsumer overlay(int u, int v) { return base.overlay(u, v); }
                public VertexConsumer light(int u, int v) { return base.light(u, v); }
                public VertexConsumer normal(float x, float y, float z) { return base.normal(x, y, z); }
            };
        }, light);
    }

    @Override
    public Identifier getTexture(TulkunEntity entity) { return TEXTURE; }
}

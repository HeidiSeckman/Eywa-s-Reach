package io.github.heidi.eywasreach.client;

import net.minecraft.client.model.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

public class NaviTailFeatureRenderer extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    private final ModelPart tailBase;
    private final ModelPart tailTip;
    private final ModelPart headAnchor;

    public NaviTailFeatureRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
        super(context);
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        // Long swaying Na'vi tail with dark tufted tip
        ModelPartData base = root.addChild("tail_base", ModelPartBuilder.create()
            .uv(20, 20).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 10.0F), ModelTransform.pivot(0.0F, 10.5F, 2.0F));
        base.addChild("tail_tip", ModelPartBuilder.create()
            .uv(20, 20).cuboid(-0.75F, 0.0F, 0.0F, 1.5F, 1.5F, 9.0F)
            .uv(8, 0).cuboid(-1.0F, -0.25F, 8.5F, 2.0F, 2.0F, 3.0F), ModelTransform.pivot(0.0F, 0.25F, 9.5F));

        ModelPartData head = root.addChild("head_anchor", ModelPartBuilder.create(), ModelTransform.NONE);

        // Live Na'vi face plate on front of head (uv(8, 8) maps straight to the 8x8 face)
        head.addChild("face_plate", ModelPartBuilder.create()
            .uv(8, 8).cuboid(-4.0F, -8.0F, -4.08F, 8.0F, 8.0F, 0.1F), ModelTransform.NONE);

        // Sharp, tapered, swept-back pointed Na'vi ears
        head.addChild("left_ear", ModelPartBuilder.create()
            .uv(8, 8).cuboid(0.0F, -2.0F, -0.5F, 1.5F, 3.8F, 2.6F)
            .uv(8, 8).cuboid(0.3F, -4.4F, 1.0F, 1.1F, 3.0F, 2.0F)
            .uv(8, 8).cuboid(0.6F, -6.4F, 2.4F, 0.7F, 2.2F, 1.3F)
            .uv(8, 8).cuboid(0.8F, -8.0F, 3.4F, 0.4F, 1.8F, 0.7F),
            ModelTransform.of(3.8F, -4.2F, -0.5F, -0.38F, -0.48F, 0.48F));
        head.addChild("right_ear", ModelPartBuilder.create()
            .uv(8, 8).cuboid(-1.5F, -2.0F, -0.5F, 1.5F, 3.8F, 2.6F)
            .uv(8, 8).cuboid(-1.4F, -4.4F, 1.0F, 1.1F, 3.0F, 2.0F)
            .uv(8, 8).cuboid(-1.3F, -6.4F, 2.4F, 0.7F, 2.2F, 1.3F)
            .uv(8, 8).cuboid(-1.2F, -8.0F, 3.4F, 0.4F, 1.8F, 0.7F),
            ModelTransform.of(-3.8F, -4.2F, -0.5F, -0.38F, 0.48F, -0.48F));

        ModelPart built = TexturedModelData.of(data, 64, 64).createModel();
        this.tailBase = built.getChild("tail_base");
        this.tailTip = this.tailBase.getChild("tail_tip");
        this.headAnchor = built.getChild("head_anchor");
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, AbstractClientPlayerEntity player, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
        if (player.isInvisible()) return;
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(player.getSkinTextures().texture()));
        int overlay = OverlayTexture.DEFAULT_UV;

        this.headAnchor.copyTransform(this.getContextModel().head);
        this.headAnchor.render(matrices, vc, light, overlay);

        this.tailBase.copyTransform(this.getContextModel().body);
        this.tailBase.pivotY += 10.5F;
        this.tailBase.pivotZ += 2.0F;
        float sway = MathHelper.sin(animationProgress * 0.14f + limbAngle * 0.5f) * (0.22f + limbDistance * 0.35f);
        this.tailBase.pitch = (player.isSneaking() ? -0.35f : -0.65f) + MathHelper.cos(animationProgress * 0.1f) * 0.06f;
        this.tailBase.yaw = sway;
        this.tailTip.yaw = sway * 1.2f;
        this.tailBase.render(matrices, vc, light, overlay);
    }
}

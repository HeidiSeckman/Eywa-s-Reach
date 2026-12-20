package io.github.heidi.eywasreach.client;

import io.github.heidi.eywasreach.TulkunEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

public class TulkunModel extends EntityModel<TulkunEntity> {
    private final ModelPart root;
    private final ModelPart tailMid;
    private final ModelPart tailTip;
    private final ModelPart fluke;
    private final ModelPart leftFin;
    private final ModelPart rightFin;

    public TulkunModel(ModelPart root) {
        this.root = root;
        this.tailMid = root.getChild("tail_mid");
        this.tailTip = this.tailMid.getChild("tail_tip");
        this.fluke = this.tailTip.getChild("fluke");
        this.leftFin = root.getChild("left_fin");
        this.rightFin = root.getChild("right_fin");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        // Streamlined tapered torso & belly
        root.addChild("torso_front", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-11.0F, -8.0F, -22.0F, 22.0F, 14.0F, 24.0F)
            .uv(0, 48).cuboid(-9.5F, 6.0F, -20.0F, 19.0F, 3.0F, 22.0F), ModelTransform.NONE);
        root.addChild("torso_back", ModelPartBuilder.create()
            .uv(0, 16).cuboid(-9.0F, -6.5F, 2.0F, 18.0F, 12.0F, 18.0F)
            .uv(0, 48).cuboid(-7.5F, 5.5F, 2.0F, 15.0F, 2.5F, 16.0F), ModelTransform.NONE);

        // Sculpted Tulkun head with iconic armored side crests
        root.addChild("head", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-8.5F, -5.5F, -38.0F, 17.0F, 10.0F, 16.0F)
            .uv(0, 0).cuboid(-6.0F, -3.5F, -45.0F, 12.0F, 7.0F, 7.0F)
            .uv(0, 48).cuboid(-7.0F, 4.5F, -37.0F, 14.0F, 2.5F, 15.0F)
            .uv(0, 0).cuboid(-12.5F, -3.5F, -35.0F, 4.0F, 7.0F, 13.0F)
            .uv(0, 0).cuboid(8.5F, -3.5F, -35.0F, 4.0F, 7.0F, 13.0F), ModelTransform.NONE);

        // Swept dorsal fin
        root.addChild("dorsal", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-1.5F, -13.0F, 4.0F, 3.0F, 7.0F, 8.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        // Long graceful pectoral fins
        root.addChild("left_fin", ModelPartBuilder.create()
            .uv(0, 0).cuboid(0.0F, -1.0F, -5.0F, 24.0F, 2.0F, 9.0F)
            .uv(0, 0).cuboid(24.0F, -0.8F, -2.0F, 10.0F, 1.5F, 6.0F), ModelTransform.pivot(10.5F, 3.0F, -12.0F));
        root.addChild("right_fin", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-24.0F, -1.0F, -5.0F, 24.0F, 2.0F, 9.0F)
            .uv(0, 0).cuboid(-34.0F, -0.8F, -2.0F, 10.0F, 1.5F, 6.0F), ModelTransform.pivot(-10.5F, 3.0F, -12.0F));

        // Multi-jointed smooth tail & wide crescent fluke
        ModelPartData tailMid = root.addChild("tail_mid", ModelPartBuilder.create()
            .uv(0, 20).cuboid(-6.0F, -4.5F, 0.0F, 12.0F, 9.0F, 14.0F), ModelTransform.pivot(0.0F, -0.5F, 20.0F));
        ModelPartData tailTip = tailMid.addChild("tail_tip", ModelPartBuilder.create()
            .uv(0, 24).cuboid(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 12.0F), ModelTransform.pivot(0.0F, 0.0F, 13.0F));
        tailTip.addChild("fluke", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-18.0F, -1.0F, 0.0F, 36.0F, 2.0F, 10.0F)
            .uv(0, 0).cuboid(-24.0F, -0.8F, 4.0F, 6.0F, 1.5F, 8.0F)
            .uv(0, 0).cuboid(18.0F, -0.8F, 4.0F, 6.0F, 1.5F, 8.0F), ModelTransform.pivot(0.0F, 0.0F, 11.0F));

        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(TulkunEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float wave = MathHelper.sin(animationProgress * 0.12f);
        this.tailMid.pitch = wave * 0.14f;
        this.tailTip.pitch = MathHelper.sin(animationProgress * 0.12f - 0.6f) * 0.18f;
        this.fluke.pitch = MathHelper.sin(animationProgress * 0.12f - 1.2f) * 0.24f;
        this.leftFin.roll = 0.22f + wave * 0.10f;
        this.rightFin.roll = -0.22f - wave * 0.10f;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}

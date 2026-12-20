package io.github.heidi.eywasreach.client;

import io.github.heidi.eywasreach.IkranEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

public class IkranModel extends EntityModel<IkranEntity> {
    private final ModelPart root, body, neck, head, leftWing, leftTip, rightWing, rightTip, hindWings, tail, legs;

    public IkranModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.leftWing = this.body.getChild("left_wing");
        this.leftTip = this.leftWing.getChild("left_tip");
        this.rightWing = this.body.getChild("right_wing");
        this.rightTip = this.rightWing.getChild("right_tip");
        this.hindWings = this.body.getChild("hind_wings");
        this.tail = this.body.getChild("tail");
        this.legs = this.body.getChild("legs");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData md = new ModelData();
        ModelPartData root = md.getRoot();
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-5f, -4f, -14f, 10f, 8f, 28f), ModelTransform.pivot(0f, 12f, 0f));
        ModelPartData neck = body.addChild("neck", ModelPartBuilder.create().uv(0, 36).cuboid(-3f, -3f, -12f, 6f, 6f, 13f), ModelTransform.pivot(0f, -1f, -13f));
        neck.addChild("head", ModelPartBuilder.create().uv(38, 36).cuboid(-3.5f, -3f, -13f, 7f, 5f, 14f)
            .uv(0, 0).cuboid(-3f, -6f, -6f, 1.5f, 4f, 10f).uv(0, 0).cuboid(1.5f, -6f, -6f, 1.5f, 4f, 10f), ModelTransform.pivot(0f, -1f, -11f));
        ModelPartData lw = body.addChild("left_wing", ModelPartBuilder.create().uv(0, 14).cuboid(0f, -0.5f, -10f, 24f, 1f, 20f), ModelTransform.pivot(5f, -2f, -4f));
        lw.addChild("left_tip", ModelPartBuilder.create().uv(10, 18).cuboid(0f, -0.5f, -8f, 22f, 1f, 16f), ModelTransform.pivot(24f, 0f, 0f));
        ModelPartData rw = body.addChild("right_wing", ModelPartBuilder.create().uv(0, 14).cuboid(-24f, -0.5f, -10f, 24f, 1f, 20f), ModelTransform.pivot(-5f, -2f, -4f));
        rw.addChild("right_tip", ModelPartBuilder.create().uv(10, 18).cuboid(-22f, -0.5f, -8f, 22f, 1f, 16f), ModelTransform.pivot(-24f, 0f, 0f));
        body.addChild("hind_wings", ModelPartBuilder.create().uv(20, 22).cuboid(-16f, 0f, 4f, 32f, 1f, 10f), ModelTransform.pivot(0f, 0f, 4f));
        body.addChild("tail", ModelPartBuilder.create().uv(0, 36).cuboid(-1.5f, -1f, 0f, 3f, 2f, 28f).uv(12, 12).cuboid(-6f, -0.5f, 22f, 12f, 1f, 10f), ModelTransform.pivot(0f, 0f, 14f));
        body.addChild("legs", ModelPartBuilder.create().uv(0, 0).cuboid(-4.5f, 0f, 2f, 2.5f, 9f, 3f).uv(0, 0).cuboid(2f, 0f, 2f, 2.5f, 9f, 3f), ModelTransform.pivot(0f, 3f, 2f));
        return TexturedModelData.of(md, 64, 64);
    }

    @Override
    public void setAngles(IkranEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        boolean flying = !entity.isOnGround();
        float flap = flying ? MathHelper.sin(animationProgress * 0.28f) * 0.48f : 0.15f;
        this.leftWing.roll = flap;
        this.rightWing.roll = -flap;
        this.leftTip.roll = flap * 0.65f;
        this.rightTip.roll = -flap * 0.65f;
        this.tail.pitch = MathHelper.cos(animationProgress * 0.22f) * 0.12f;
        this.legs.pitch = flying ? 1.15f : 0.0f;
        this.head.yaw = headYaw * 0.01745f * 0.5f;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}

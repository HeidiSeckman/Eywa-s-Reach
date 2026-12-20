package io.github.heidi.eywasreach.client;

import io.github.heidi.eywasreach.EywasReachBlocks;
import io.github.heidi.eywasreach.EywasReachDimension;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class EywasReachSkyRenderer {
    private static final Identifier PLANET_TEX = Identifier.of(EywasReachBlocks.MOD_ID, "textures/environment/polyphemus.png");

    public static void register() {
        DimensionRenderingRegistry.registerSkyRenderer(EywasReachDimension.PANDORA_KEY, ctx -> {
            MatrixStack matrices = ctx.matrixStack() != null ? ctx.matrixStack() : new MatrixStack();
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-35.0f));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(48.0f));
            Matrix4f mat = matrices.peek().getPositionMatrix();

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionTexProgram);
            RenderSystem.setShaderTexture(0, PLANET_TEX);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 0.96f);

            float size = 46.0f;
            float dist = 100.0f;
            BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
            buf.vertex(mat, -size, dist, -size).texture(0.0f, 0.0f);
            buf.vertex(mat, size, dist, -size).texture(1.0f, 0.0f);
            buf.vertex(mat, size, dist, size).texture(1.0f, 1.0f);
            buf.vertex(mat, -size, dist, size).texture(0.0f, 1.0f);
            BufferRenderer.drawWithGlobalProgram(buf.end());

            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();
            matrices.pop();
        });
    }
}

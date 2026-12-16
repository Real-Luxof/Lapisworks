package com.luxof.lapisworks.blocks.bers;

import com.luxof.lapisworks.blocks.entities.MindEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.util.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import static com.luxof.lapisworks.Lapisworks.id;

public class MindRenderer implements BlockEntityRenderer<MindEntity> {
    private static final Identifier TEXTURE = id("block/mind/mind_juice");
    public MindRenderer(BlockEntityRendererFactory.Context ctx) {}

    private void doVert(
            VertexConsumer vc,
            Matrix4f posMat,
            Matrix3f normMat,
            int overlay,
            float x, float y, float z,
            float u, float v,
            float nx, float ny, float nz
    ) {
        vc.vertex(posMat, x, y, z)
                .color(255, 255, 255, 255)
                .texture(u, v)
                .overlay(overlay)
                .light(LightmapTextureManager.MAX_LIGHT_COORDINATE)
                .normal(normMat, nx, ny, nz).next();
    }


    @Override
    public void render(MindEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
        float progress = Math.max(Math.min(entity.mindCompletion / 100f, 1f), 0f); // clamped just so you dont see the atlas at weird values
        if (progress == 0.0) return;
        float fluidHeight = (2 + 12 * progress) / 16f;

        Sprite sprite = MinecraftClient.getInstance()
                .getSpriteAtlas(PlayerScreenHandler.BLOCK_ATLAS_TEXTURE)
                .apply(TEXTURE);
        float minU = sprite.getMinU();
        float minV = sprite.getMinV();
        float maxU = sprite.getMaxU();
        float maxV = sprite.getMaxV();
        // these should be the same but idk how the atlas works who knows. maybe its weirdly stretched in one direction
        float dU = (maxU - minU)/16f;
        float dV = (maxV - minV)/16f;
        float bottomV = minV + dV * 12f * progress;

        matrices.push();
        Matrix4f posMat = matrices.peek().getPositionMatrix();
        Matrix3f normMat = matrices.peek().getNormalMatrix();

        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getCutout());

        doVert(vc, posMat, normMat, overlay, 1/16f, fluidHeight, 1/16f, minU + dU, minV + dV, 0f, 1f, 0f);
        doVert(vc, posMat, normMat, overlay, 1/16f, fluidHeight, 15/16f, minU + dU, maxV - dV, 0f, 1f, 0f);
        doVert(vc, posMat, normMat, overlay, 15/16f, fluidHeight, 15/16f, maxU - dU, maxV - dV, 0f, 1f, 0f);
        doVert(vc, posMat, normMat, overlay, 15/16f, fluidHeight, 1/16f, maxU - dU, minV + dV, 0f, 1f, 0f);

        doVert(vc, posMat, normMat, overlay, 1/16f, fluidHeight, 1/16f, minU + dU, minV, -1f, 0f, 0f);
        doVert(vc, posMat, normMat, overlay, 1/16f, 1/16f, 1/16f, minU + dU, bottomV, -1f, 0f, 0f);
        doVert(vc, posMat, normMat, overlay, 1/16f, 1/16f, 15/16f, maxU - dU, bottomV, -1f, 0f, 0f);
        doVert(vc, posMat, normMat, overlay, 1/16f, fluidHeight, 15/16f, maxU - dU, minV, -1f, 0f, 0f);

        doVert(vc, posMat, normMat, overlay, 15/16f, fluidHeight, 1/16f, minU + dU, minV, 0f, 0f, -1f);
        doVert(vc, posMat, normMat, overlay, 15/16f, 1/16f, 1/16f, minU + dU, bottomV, 0f, 0f, -1f);
        doVert(vc, posMat, normMat, overlay, 1/16f, 1/16f, 1/16f, maxU - dU, bottomV, 0f, 0f, -1f);
        doVert(vc, posMat, normMat, overlay, 1/16f, fluidHeight, 1/16f, maxU - dU, minV, 0f, 0f, -1f);

        doVert(vc, posMat, normMat, overlay, 15/16f, fluidHeight, 15/16f, minU + dU, minV, 1f, 0f, 0f);
        doVert(vc, posMat, normMat, overlay, 15/16f, 1/16f, 15/16f, minU + dU, bottomV, 1f, 0f, 0f);
        doVert(vc, posMat, normMat, overlay, 15/16f, 1/16f, 1/16f, maxU - dU, bottomV, 1f, 0f, 0f);
        doVert(vc, posMat, normMat, overlay, 15/16f, fluidHeight, 1/16f, maxU - dU, minV, 1f, 0f, 0f);


        doVert(vc, posMat, normMat, overlay, 1/16f, fluidHeight, 15/16f, minU + dU, minV, 0f, 0f, 1f);
        doVert(vc, posMat, normMat, overlay, 1/16f, 1/16f, 15/16f, minU + dU, bottomV, 0f, 0f, 1f);
        doVert(vc, posMat, normMat, overlay, 15/16f, 1/16f, 15/16f, maxU - dU, bottomV, 0f, 0f, 1f);
        doVert(vc, posMat, normMat, overlay, 15/16f, fluidHeight, 15/16f, maxU - dU, minV, 0f, 0f, 1f);

        matrices.pop();
    }
}

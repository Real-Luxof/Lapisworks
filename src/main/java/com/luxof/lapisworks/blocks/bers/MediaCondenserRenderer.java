package com.luxof.lapisworks.blocks.bers;

import com.luxof.lapisworks.blocks.entities.MediaCondenserEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import static com.luxof.lapisworks.Lapisworks.id;

public class MediaCondenserRenderer implements BlockEntityRenderer<MediaCondenserEntity> {
    public MediaCondenserRenderer(BlockEntityRendererFactory.Context ctx) {}

    private static final RenderLayer GAUGE = RenderLayer.getEntityCutout(id("textures/block/media_condenser_unit/gauge.png"));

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
    public void render(MediaCondenserEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
        if (entity.media == 0) return;
        float progress = (float) entity.media / entity.mediaCap;

        float topY = (2 + 12 * progress) / 16f;
        float topV = (14 - 12 * progress) / 16f;
        float nudge = 0.05f/16f;

        matrices.push();
        Matrix4f posMat = matrices.peek().getPositionMatrix();
        Matrix3f normMat = matrices.peek().getNormalMatrix();

        VertexConsumer vc = vertexConsumers.getBuffer(GAUGE);

        doVert(vc, posMat, normMat, overlay, -nudge, topY, 0, 0, topV, -1, 0, 0);
        doVert(vc, posMat, normMat, overlay, -nudge, 0, 0, 0, 1, -1, 0, 0);
        doVert(vc, posMat, normMat, overlay, -nudge, 0, 1, 1, 1, -1, 0, 0);
        doVert(vc, posMat, normMat, overlay, -nudge, topY, 1, 1, topV, -1, 0, 0);

        doVert(vc, posMat, normMat, overlay, 1, topY, -nudge, 0, topV, 0, 0, -1);
        doVert(vc, posMat, normMat, overlay, 1, 0, -nudge, 0, 1, 0, 0, -1);
        doVert(vc, posMat, normMat, overlay, 0, 0, -nudge, 1, 1, 0, 0, -1);
        doVert(vc, posMat, normMat, overlay, 0, topY, -nudge, 1, topV, 0, 0, -1);

        doVert(vc, posMat, normMat, overlay, 1 + nudge, topY, 1, 0, topV, 1, 0, 0);
        doVert(vc, posMat, normMat, overlay, 1 + nudge, 0, 1, 0, 1, 1, 0, 0);
        doVert(vc, posMat, normMat, overlay, 1 + nudge, 0, 0, 1, 1, 1, 0, 0);
        doVert(vc, posMat, normMat, overlay, 1 + nudge, topY, 0, 1, topV, 1, 0, 0);

        doVert(vc, posMat, normMat, overlay, 0, topY, 1 + nudge, 0, topV, 0, 0, 1);
        doVert(vc, posMat, normMat, overlay, 0, 0, 1 + nudge, 0, 1, 0, 0, 1);
        doVert(vc, posMat, normMat, overlay, 1, 0, 1 + nudge, 1, 1, 0, 0, 1);
        doVert(vc, posMat, normMat, overlay, 1, topY, 1 + nudge, 1, topV, 0, 0, 1);

        matrices.pop();
    }
}

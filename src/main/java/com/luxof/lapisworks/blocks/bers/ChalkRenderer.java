package com.luxof.lapisworks.blocks.bers;

import com.luxof.lapisworks.blocks.entities.ChalkEntity;

import static com.luxof.lapisworks.Lapisworks.id;
import static com.luxof.lapisworks.Lapisworks.rotateToBeAttachedTo;

import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** this shit has given me a migraine */
public class ChalkRenderer implements BlockEntityRenderer<ChalkEntity> {
    private static final float y = 0.001f;

    private static final float[] TEXTURE_main_size = {64f, 64f};
    private static final float[] TEXTURE_main_sprite_size = {16f, 16f};
    private static final RenderLayer TEXTURE_POW = RenderLayer.getEntityCutout(id("textures/block/chalk/powered.png"));
    private static final int POWERED_LIGHT = LightmapTextureManager.pack(6, 9); // heehee

    private static final RenderLayer TEXTURE_UNPOW = RenderLayer.getEntityCutout(id("textures/block/chalk/unpowered.png"));

    public ChalkRenderer(BlockEntityRendererFactory.Context ctx) {}

    private int getSpriteIdx(boolean[] cardinals) {
        int idx = 0;
        for (int bit = 0; bit < cardinals.length; bit++) {
            if (cardinals[bit]) idx |= 1 << bit;
        }
        return idx;
    }

    private float[] getUV(boolean[] cardinals) {
        int spriteIdx = getSpriteIdx(cardinals);
        int spritesPerRow = (int)(TEXTURE_main_size[0] / TEXTURE_main_sprite_size[0]);

        int x = (int)TEXTURE_main_sprite_size[0] * (spriteIdx % spritesPerRow);
        int y = (int)TEXTURE_main_sprite_size[1] * (spriteIdx / spritesPerRow);

        float u1 = (float)x / TEXTURE_main_size[0];
        float v1 = (float)y / TEXTURE_main_size[1];

        float u2 = u1 + TEXTURE_main_sprite_size[0] / TEXTURE_main_size[0];
        float v2 = v1 + TEXTURE_main_sprite_size[1] / TEXTURE_main_size[1];

        return new float[] { u1, v1, u2, v2 };
    }

    private void doVert(
        VertexConsumer vc,
        float u, float v,
        int overlay,
        int light,
        Matrix3f normMat
    ) {
        vc.color(255, 255, 255, 255).texture(u, v).overlay(overlay).light(light)
            .normal(normMat, 0f, 1f, 0f).next();
    }

    // +X is East and +Z is South in MC
    // it should be +Z = North bro wtf is that coordinate system eugh
    @Override
    public void render(ChalkEntity chalk, float tickDelta, MatrixStack matrices,
            VertexConsumerProvider vertexConsumers, int light, int overlay) {
        int useLight = chalk.powered ? POWERED_LIGHT : light;
        matrices.push();
        matrices.translate(0.5f, 0.5f, 0.5f);
        matrices.multiply(rotateToBeAttachedTo(chalk.attachedTo));
        matrices.translate(-0.5f, -0.5f, -0.5f);

        VertexConsumer vc = vertexConsumers.getBuffer(chalk.powered ? TEXTURE_POW : TEXTURE_UNPOW);

        Matrix3f normMat = matrices.peek().getNormalMatrix();
        Matrix4f posMat = matrices.peek().getPositionMatrix();

        float[] uv = getUV(chalk.sidesAreChalk);

        doVert(vc.vertex(posMat, 0, y, 0), uv[0], uv[1], overlay, useLight, normMat);
        doVert(vc.vertex(posMat, 0, y, 1), uv[0], uv[3], overlay, useLight, normMat);
        doVert(vc.vertex(posMat, 1, y, 1), uv[2], uv[3], overlay, useLight, normMat);
        doVert(vc.vertex(posMat, 1, y, 0), uv[2], uv[1], overlay, useLight, normMat);

        matrices.pop();
    }
}

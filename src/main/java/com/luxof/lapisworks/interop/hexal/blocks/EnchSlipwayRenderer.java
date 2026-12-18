package com.luxof.lapisworks.interop.hexal.blocks;

import static com.luxof.lapisworks.Lapisworks.id;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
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
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.random.Random;

import net.minecraft.world.World;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class 
EnchSlipwayRenderer implements BlockEntityRenderer<EnchSlipwayEntity> {
    private static final Identifier TEXTURE = id("block/amel_constructs/animated_enchslipway");

    public EnchSlipwayRenderer(BlockEntityRendererFactory.Context ctx) {}

    @Override
    public void render(EnchSlipwayEntity entity, float tickDelta, MatrixStack matrices,
            VertexConsumerProvider vertexConsumers, int light, int overlay) {
        World world = entity.getWorld();
        if (world == null) return;
        Random random = world.getRandom();

        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        matrices.push();
        // magic numbers: fresh from my ass
        // not so magic numbers now...! (1 pixel)
        float dx = random.nextFloat() * 1/16f;
        float dy = random.nextFloat() * 1/16f;
        float dz = random.nextFloat() * 1/16f;
        matrices.translate(0.5 + dx, 0.5 + dy, 0.5 + dz);

        // face the camera
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));

        float scale = 10.0f;
        matrices.scale(scale, scale, scale);

        float time = world.getTime() + tickDelta;
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(time * 5));
        Matrix4f posMat = matrices.peek().getPositionMatrix();
        Matrix3f normMat = matrices.peek().getNormalMatrix();

        Sprite sprite = MinecraftClient.getInstance()
                .getSpriteAtlas(PlayerScreenHandler.BLOCK_ATLAS_TEXTURE)
                .apply(TEXTURE);
        float minU = sprite.getMinU();
        float minV = sprite.getMinV();
        float maxU = sprite.getMaxU();
        float maxV = sprite.getMaxV();

        int bright = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getCutout());
        vc.vertex(posMat, -0.5f, -0.5f, 0.0f).color(255, 255, 255, 255).texture(minU, maxV).overlay(overlay).light(bright).normal(normMat, 0, 1, 0).next();
        vc.vertex(posMat, -0.5f, 0.5f, 0.0f).color(255, 255, 255, 255).texture(minU, minV).overlay(overlay).light(bright).normal(normMat, 0, 1, 0).next();
        vc.vertex(posMat, 0.5f, 0.5f, 0.0f).color(255, 255, 255, 255).texture(maxU, minV).overlay(overlay).light(bright).normal(normMat, 0, 1, 0).next();
        vc.vertex(posMat, 0.5f, -0.5f, 0.0f).color(255, 255, 255, 255).texture(maxU, maxV).overlay(overlay).light(bright).normal(normMat, 0, 1, 0).next();

        matrices.pop();
    }
}

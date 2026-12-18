package com.luxof.lapisworks.client.trinkets;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.client.TrinketRenderer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import static com.luxof.lapisworks.Lapisworks.id;

public class NecklaceTrinketRenderer implements TrinketRenderer {
    private static final RenderLayer NECKLACE = RenderLayer.getEntityCutout(id("textures/item/empty_necklace.png"));
    private final ItemStack DISPLAY;

    public NecklaceTrinketRenderer(ItemStack displayNecklace) {
        this.DISPLAY = displayNecklace;
    }

    private void doVert(
            VertexConsumer vc,
            Matrix4f posMat,
            Matrix3f normMat,
            int light,
            float x, float y, float z,
            float u, float v,
            float nx, float ny, float nz
    ) {
        vc.vertex(posMat, x, y, z)
                .color(255, 255, 255, 255)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(normMat, nx, ny, nz).next();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void render(ItemStack stack, SlotReference slotReference, EntityModel<? extends LivingEntity> contextModel,
            MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, LivingEntity entity,
            float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw,
            float headPitch) {

        if (!(contextModel instanceof PlayerEntityModel playerModel &&
                entity instanceof AbstractClientPlayerEntity player)) return;

        float nudge = 0.05f/16; // z-referee for the z-fighting
        float bottom = (6.25f/6 * 4 - 0.25f)/16; // jacket layer expands by 0.25 pixels, this calculates position of 4 pixels from the top on jacket

        matrices.push();

        TrinketRenderer.translateToChest(matrices, playerModel, player);
        matrices.translate(0.0F, -0.4F, 0.16F); // undo baka trinket transformation; middle of top face of body
        Matrix4f posMat = matrices.peek().getPositionMatrix();
        Matrix3f normMat = matrices.peek().getNormalMatrix();

        VertexConsumer vc = vertexConsumers.getBuffer(NECKLACE);
        doVert(vc, posMat, normMat, light, -4.25f/16, -0.25f/16 - nudge, 2.25f/16, 0, 0, 0, -1, 0);
        doVert(vc, posMat, normMat, light, -4.25f/16, -0.25f/16 - nudge, -2.25f/16 - nudge, 0, 0.5f, 0, -1, 0);
        doVert(vc, posMat, normMat, light, 4.25f/16, -0.25f/16 - nudge, -2.25f/16 - nudge, 1, 0.5f, 0, -1, 0);
        doVert(vc, posMat, normMat, light, 4.25f/16, -0.25f/16 - nudge, 2.25f/16, 1, 0, 0, -1, 0);

        doVert(vc, posMat, normMat, light, -4.25f/16, -0.25f/16 - nudge, -2.25f/16 - nudge, 0, 0.5f, 0, 0, -1);
        doVert(vc, posMat, normMat, light, -4.25f/16, bottom, -2.25f/16 - nudge, 0, 1, 0, 0, -1);
        doVert(vc, posMat, normMat, light, 4.25f/16, bottom, -2.25f/16 - nudge, 1, 1, 0, 0, -1);
        doVert(vc, posMat, normMat, light, 4.25f/16, -0.25f/16 - nudge, -2.25f/16 - nudge, 1, 0.5f, 0, 0, -1);

        matrices.translate(0, 4f/16, -2.25f/16);
        matrices.scale(0.35f, 0.35f, 0.35f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0f));

        MinecraftClient instance = MinecraftClient.getInstance();
        instance.getItemRenderer().renderItem(
            entity,
            DISPLAY,
            ModelTransformationMode.FIXED,
            false,
            matrices,
            vertexConsumers,
            instance.world,
            light,
            OverlayTexture.DEFAULT_UV,
            0
        );
        matrices.pop();
    }
}

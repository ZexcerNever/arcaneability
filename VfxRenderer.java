package com.example.arcaneascension.client;

import com.example.arcaneascension.capability.PlayerPowerCapability;
import com.example.arcaneascension.power.PowerType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;

public class VfxRenderer {

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        PlayerPowerCapability.get(mc.player).ifPresent(cap -> {
            PowerType power = cap.getActivePower();
            if (power == PowerType.NONE) return;

            Vec3 camPos = event.getCamera().getPosition();
            Vec3 playerPos = mc.player.getPosition(event.getPartialTick());
            float time = (mc.level.getGameTime() + event.getPartialTick()) * 0.08f;

            PoseStack poseStack = event.getPoseStack();
            poseStack.pushPose();
            poseStack.translate(playerPos.x - camPos.x, playerPos.y - camPos.y + 0.15, playerPos.z - camPos.z);

            VertexConsumer buffer = mc.renderBuffers().bufferSource().getBuffer(RenderType.lines());
            Matrix4f mat = poseStack.last().pose();

            int r = (power.colorHex >> 16) & 0xFF;
            int g = (power.colorHex >> 8) & 0xFF;
            int b = power.colorHex & 0xFF;

            // Rotating 3D magic circle & tilted aura ring around player
            drawRing(buffer, mat, 1.35f, time, r, g, b, 210, 36);

            poseStack.pushPose();
            poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(35f));
            poseStack.mulPose(com.mojang.math.Axis.ZP.rotation(time * 0.7f));
            drawRing(buffer, poseStack.last().pose(), 1.75f, -time * 1.2f, r, g, b, 150, 28);
            poseStack.popPose();

            mc.renderBuffers().bufferSource().endBatch(RenderType.lines());
            poseStack.popPose();
        });
    }

    private static void drawRing(VertexConsumer consumer, Matrix4f mat, float radius, float phase,
                                 int r, int g, int b, int a, int segments) {
        for (int i = 0; i < segments; i++) {
            double a1 = phase + (Math.PI * 2.0 * i) / segments;
            double a2 = phase + (Math.PI * 2.0 * (i + 1)) / segments;

            float x1 = (float) (Math.cos(a1) * radius);
            float z1 = (float) (Math.sin(a1) * radius);
            float x2 = (float) (Math.cos(a2) * radius);
            float z2 = (float) (Math.sin(a2) * radius);

            consumer.vertex(mat, x1, 0f, z1).color(r, g, b, a).normal(0f, 1f, 0f).endVertex();
            consumer.vertex(mat, x2, 0f, z2).color(r, g, b, a).normal(0f, 1f, 0f).endVertex();
        }
    }
}

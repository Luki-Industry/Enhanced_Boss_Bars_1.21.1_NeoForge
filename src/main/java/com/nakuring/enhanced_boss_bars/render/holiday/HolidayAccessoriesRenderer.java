package com.nakuring.enhanced_boss_bars.render.holiday;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.nakuring.enhanced_boss_bars.config.ConfigManager;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class HolidayAccessoriesRenderer {

    private static final int[] CHRISTMAS_LIGHT_COLORS = {
            0xFFFF3030,
            0xFF35E86A,
            0xFF42B7FF,
            0xFFFFD740,
            0xFFFF55D8
    };

    private static ModelPart wither_hat;
    private static ModelPart dragon_accessories;

    private HolidayAccessoriesRenderer() {}

    public static void initialize(EntityModelSet models) {
        wither_hat = models.bakeLayer(HolidayAccessoriesModel.WITHER_HAT_LAYER);
        dragon_accessories = models.bakeLayer(HolidayAccessoriesModel.DRAGON_ACCESSORIES_LAYER);
    }

    public static void renderWitherHat(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        if (!ConfigManager.generalConfig().wither_christmas_hat || wither_hat == null) {
            return;
        }

        renderPart(
                wither_hat.getChild("hat_brim"),
                poseStack,
                buffer,
                packedLight,
                0xFFFFFFFF
        );
        renderPart(
                wither_hat.getChild("hat_base"),
                poseStack,
                buffer,
                packedLight,
                0xFFD52B2B
        );
        renderPart(
                wither_hat.getChild("hat_middle"),
                poseStack,
                buffer,
                packedLight,
                0xFFC51F26
        );
        renderPart(
                wither_hat.getChild("hat_crown"),
                poseStack,
                buffer,
                packedLight,
                0xFFB91C24
        );
        renderPart(
                wither_hat.getChild("hat_bend"),
                poseStack,
                buffer,
                packedLight,
                0xFFC51F26
        );
        renderPart(
                wither_hat.getChild("hat_pom"),
                poseStack,
                buffer,
                packedLight,
                0xFFFFFFFF
        );
    }

    public static void renderDragonAccessories(
            EnderDragon dragon,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        if (dragon_accessories == null
                || dragon.isInvisible()
                || dragon.dragonDeathTime > 0) {
            return;
        }

        boolean render_hat = ConfigManager.generalConfig().ender_dragon_christmas_hat;
        boolean render_garland = ConfigManager.generalConfig().ender_dragon_christmas_garland;
        if (!render_hat && !render_garland) {
            return;
        }

        poseStack.pushPose();
        double[] yaw_sample = dragon.getLatencyPos(7, partialTick);
        double[] body_sample = dragon.getLatencyPos(5, partialTick);
        double[] tail_sample = dragon.getLatencyPos(10, partialTick);
        poseStack.mulPose(Axis.YP.rotationDegrees((float) -yaw_sample[0]));
        poseStack.mulPose(
                Axis.XP.rotationDegrees(
                        (float) (body_sample[1] - tail_sample[1]) * 10.0F
                )
        );
        poseStack.translate(0.0F, 0.0F, 1.0F);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);

        float flap = Mth.lerp(partialTick, dragon.oFlapTime, dragon.flapTime);
        float flap_bob = (float) (Math.sin(flap * (float) (Math.PI * 2) - 1.0F) + 1.0F);
        flap_bob = (flap_bob * flap_bob + flap_bob * 2.0F) * 0.05F;
        poseStack.translate(0.0F, flap_bob - 2.0F, -3.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(flap_bob * 2.0F));

        float x = 0.0F;
        float y = 20.0F;
        float z = -12.0F;
        double[] spine_sample = dragon.getLatencyPos(6, partialTick);
        float yaw_delta = Mth.wrapDegrees(
                (float) (dragon.getLatencyPos(5, partialTick)[0] - dragon.getLatencyPos(10, partialTick)[0])
        );
        float yaw_midpoint = Mth.wrapDegrees(
                (float) (dragon.getLatencyPos(5, partialTick)[0] + yaw_delta / 2.0F)
        );
        float flap_angle = flap * (float) (Math.PI * 2);
        int bulb_index = 0;

        for (int part = 0; part < 5; part++) {
            double[] part_sample = dragon.getLatencyPos(5 - part, partialTick);
            float sway = (float) Math.cos(part * 0.45F + flap_angle) * 0.15F;
            float neck_y_rot = Mth.wrapDegrees((float) (part_sample[0] - spine_sample[0]))
                    * (float) (Math.PI / 180.0) * 1.5F;
            float neck_x_rot = sway + dragon.getHeadPartYOffset(part, spine_sample, part_sample)
                    * (float) (Math.PI / 180.0) * 1.5F * 5.0F;
            float neck_z_rot = -Mth.wrapDegrees((float) (part_sample[0] - yaw_midpoint))
                    * (float) (Math.PI / 180.0) * 1.5F;

            if (render_garland) {
                poseStack.pushPose();
                translateAndRotate(poseStack, x, y, z, neck_x_rot, neck_y_rot, neck_z_rot);
                renderGarlandWire(
                        poseStack,
                        buffer,
                        packedLight,
                        0.0F,
                        -9.5F,
                        -5.0F,
                        0.0F,
                        -9.5F,
                        5.0F
                );
                if (part % 2 == 0) {
                    poseStack.pushPose();
                    poseStack.translate(0.0F, -11.5F / 16.0F, 0.0F);
                    renderBlinkingBulb(poseStack, buffer, dragon, partialTick, bulb_index++);
                    poseStack.popPose();
                }
                poseStack.popPose();
            }

            y += Mth.sin(neck_x_rot) * 10.0F;
            z -= Mth.cos(neck_y_rot) * Mth.cos(neck_x_rot) * 10.0F;
            x -= Mth.sin(neck_y_rot) * Mth.cos(neck_x_rot) * 10.0F;
        }

        float body_rotation = (float) (
                dragon.getLatencyPos(5, partialTick)[1] - dragon.getLatencyPos(10, partialTick)[1]
        );
        if (render_garland) {
            bulb_index = renderBodyGarlands(
                    poseStack,
                    buffer,
                    packedLight,
                    dragon,
                    partialTick,
                    body_rotation,
                    bulb_index
            );
            renderTailGarlands(
                    poseStack,
                    buffer,
                    packedLight,
                    dragon,
                    partialTick,
                    yaw_midpoint,
                    flap_angle,
                    bulb_index
            );
        }

        if (render_hat) {
            double[] head_sample = dragon.getLatencyPos(0, partialTick);
            float head_yaw = Mth.wrapDegrees((float) (head_sample[0] - spine_sample[0]))
                    * (float) (Math.PI / 180.0);
            float head_pitch = Mth.wrapDegrees(dragon.getHeadPartYOffset(6, spine_sample, head_sample))
                    * (float) (Math.PI / 180.0) * 1.5F * 5.0F;
            float head_roll = -Mth.wrapDegrees((float) (head_sample[0] - yaw_midpoint))
                    * (float) (Math.PI / 180.0);

            poseStack.pushPose();
            translateAndRotate(poseStack, x, y, z, head_pitch, head_yaw, head_roll);
            poseStack.translate(0.0F, -0.2F, 0.0F);
            poseStack.scale(1.2F, 1.2F, 1.2F);
            renderPart(dragon_accessories.getChild("hat_brim"), poseStack, buffer, packedLight, 0xFFFFFFFF);
            renderPart(dragon_accessories.getChild("hat_base"), poseStack, buffer, packedLight, 0xFFD52B2B);
            renderPart(dragon_accessories.getChild("hat_middle"), poseStack, buffer, packedLight, 0xFFC51F26);
            renderPart(dragon_accessories.getChild("hat_crown"), poseStack, buffer, packedLight, 0xFFB91C24);
            renderPart(dragon_accessories.getChild("hat_pom"), poseStack, buffer, packedLight, 0xFFFFFFFF);
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private static int renderBodyGarlands(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            EnderDragon dragon,
            float partialTick,
            float bodyRotation,
            int bulbIndex
    ) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 1.0F, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-bodyRotation * 1.5F));
        poseStack.translate(0.0F, -1.0F, 0.0F);
        poseStack.translate(0.0F, 4.0F / 16.0F, 8.0F / 16.0F);

        float[][] points = {
                {-3.0F, -6.8F, -16.0F},
                {3.0F, -5.2F, -8.0F},
                {-3.0F, -6.8F, 0.0F},
                {3.0F, -5.2F, 8.0F},
                {-3.0F, -6.8F, 16.0F},
                {3.0F, -5.2F, 24.0F},
                {-3.0F, -6.8F, 32.0F},
                {3.0F, -5.2F, 40.0F},
                {-3.0F, -6.8F, 48.0F}
        };
        bulbIndex = renderGarlandPath(
                poseStack,
                buffer,
                packedLight,
                dragon,
                partialTick,
                points,
                bulbIndex,
                2,
                false
        );

        poseStack.popPose();
        return bulbIndex;
    }

    private static int renderGarlandPath(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            EnderDragon dragon,
            float partialTick,
            float[][] points,
            int bulbIndex,
            int bulbSpacing,
            boolean bulbsOnOddPoints
    ) {
        for (int i = 0; i < points.length; i++) {
            boolean render_bulb = bulbsOnOddPoints
                    ? i % 2 == 1
                    : i % bulbSpacing == 0 || i == points.length - 1;
            if (render_bulb) {
                poseStack.pushPose();
                poseStack.translate(
                        points[i][0] / 16.0F,
                        points[i][1] / 16.0F,
                        points[i][2] / 16.0F
                );
                renderBlinkingBulb(poseStack, buffer, dragon, partialTick, bulbIndex++);
                poseStack.popPose();
            }

            if (i + 1 < points.length) {
                renderGarlandWire(
                        poseStack,
                        buffer,
                        packedLight,
                        points[i][0],
                        points[i][1],
                        points[i][2],
                        points[i + 1][0],
                        points[i + 1][1],
                        points[i + 1][2]
                );
            }
        }
        return bulbIndex;
    }

    private static void renderTailGarlands(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            EnderDragon dragon,
            float partialTick,
            float yawMidpoint,
            float flapAngle,
            int bulbIndex
    ) {
        double[] previous_sample = dragon.getLatencyPos(11, partialTick);
        float x = 0.0F;
        float y = 10.0F;
        float z = 60.0F;
        float pitch = 0.0F;
        for (int part = 0; part < 12; part++) {
            double[] sample = dragon.getLatencyPos(12 + part, partialTick);
            pitch += Mth.sin(part * 0.45F + flapAngle) * 0.05F;
            float yaw = (
                    Mth.wrapDegrees((float) (sample[0] - previous_sample[0])) * 1.5F + 180.0F
            ) * (float) (Math.PI / 180.0);
            float x_rot = pitch + (float) (sample[1] - previous_sample[1])
                    * (float) (Math.PI / 180.0) * 1.5F * 5.0F;
            float z_rot = Mth.wrapDegrees((float) (sample[0] - yawMidpoint))
                    * (float) (Math.PI / 180.0) * 1.5F;

            poseStack.pushPose();
            translateAndRotate(poseStack, x, y, z, x_rot, yaw, z_rot);
            renderGarlandWire(
                    poseStack,
                    buffer,
                    packedLight,
                    0.0F,
                    -9.5F,
                    -5.0F,
                    0.0F,
                    -9.5F,
                    5.0F
            );
            if (part % 2 == 0) {
                poseStack.pushPose();
                poseStack.translate(0.0F, -11.5F / 16.0F, 0.0F);
                renderBlinkingBulb(poseStack, buffer, dragon, partialTick, bulbIndex++);
                poseStack.popPose();
            }
            poseStack.popPose();

            y += Mth.sin(x_rot) * 10.0F;
            z -= Mth.cos(yaw) * Mth.cos(x_rot) * 10.0F;
            x -= Mth.sin(yaw) * Mth.cos(x_rot) * 10.0F;
        }
    }

    private static void renderGarlandWire(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            float startX,
            float startY,
            float startZ,
            float endX,
            float endY,
            float endZ
    ) {
        float dx = endX - startX;
        float dy = endY - startY;
        float dz = endZ - startZ;
        float length = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        if (length <= 0.001F) {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(startX / 16.0F, startY / 16.0F, startZ / 16.0F);
        poseStack.mulPose(
                new Quaternionf().rotationTo(
                        new Vector3f(0.0F, 0.0F, 1.0F),
                        new Vector3f(dx / length, dy / length, dz / length)
                )
        );
        poseStack.scale(1.0F, 1.0F, length / 10.0F);
        renderPart(dragon_accessories.getChild("garland_wire"), poseStack, buffer, packedLight, 0xFF238B45);
        poseStack.popPose();
    }

    private static void renderBlinkingBulb(
            PoseStack poseStack,
            MultiBufferSource buffer,
            EnderDragon dragon,
            float partialTick,
            int bulbIndex
    ) {
        int colorIndex = Mth.floor((dragon.tickCount + partialTick) / 8.0F) + bulbIndex * 2;
        int color = CHRISTMAS_LIGHT_COLORS[Math.floorMod(colorIndex, CHRISTMAS_LIGHT_COLORS.length)];
        renderPart(
                dragon_accessories.getChild("garland_bulb"),
                poseStack,
                buffer,
                LightTexture.FULL_BRIGHT,
                color
        );
    }

    private static void translateAndRotate(
            PoseStack poseStack,
            float x,
            float y,
            float z,
            float xRot,
            float yRot,
            float zRot
    ) {
        poseStack.translate(x / 16.0F, y / 16.0F, z / 16.0F);
        poseStack.mulPose(new Quaternionf().rotationZYX(zRot, yRot, xRot));
    }

    private static void renderPart(
            ModelPart part,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int color
    ) {
        VertexConsumer consumer = buffer.getBuffer(
                RenderType.entityCutoutNoCull(HolidayAccessoriesModel.TEXTURE)
        );
        part.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, color);
    }
}

package com.nakuring.enhanced_boss_bars.render.holiday;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nakuring.enhanced_boss_bars.config.ConfigManager;
import net.minecraft.client.model.WitherBossModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.boss.wither.WitherBoss;

public final class WitherChristmasLayer extends RenderLayer<WitherBoss, WitherBossModel<WitherBoss>> {

    public WitherChristmasLayer(RenderLayerParent<WitherBoss, WitherBossModel<WitherBoss>> renderer) {
        super(renderer);
    }

    @Override
    public void render(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            WitherBoss wither,
            float limbSwing,
            float limbSwingAmount,
            float partialTick,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        if (!ConfigManager.generalConfig().wither_christmas_hat || wither.isInvisible()) {
            return;
        }

        poseStack.pushPose();
        getParentModel().root().getChild("center_head").translateAndRotate(poseStack);
        HolidayAccessoriesRenderer.renderWitherHat(poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}

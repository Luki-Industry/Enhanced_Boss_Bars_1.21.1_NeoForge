package com.nakuring.enhanced_boss_bars.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nakuring.enhanced_boss_bars.render.holiday.HolidayAccessoriesRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderDragonRenderer.class)
public abstract class EnderDragonRendererMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void beginAccessoryRender(
            EnderDragon dragon,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            CallbackInfo ci
    ) {
        HolidayAccessoriesRenderer.renderDragonAccessories(
                dragon,
                partialTick,
                poseStack,
                bufferSource,
                packedLight
        );
    }
}

package com.nakuring.enhanced_boss_bars.events;

import com.nakuring.enhanced_boss_bars.BossBarsReloadListener;
import com.nakuring.enhanced_boss_bars.EnhancedBossBars;
import com.nakuring.enhanced_boss_bars.render.holiday.HolidayAccessoriesModel;
import com.nakuring.enhanced_boss_bars.render.holiday.HolidayAccessoriesRenderer;
import com.nakuring.enhanced_boss_bars.render.holiday.WitherChristmasLayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.WitherBossRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

public class NeoForgeModEvents {

    @SubscribeEvent
    public static void registerClientReloadListeners(
            RegisterClientReloadListenersEvent event
    ) {

        EnhancedBossBars.LOGGER.info("Registering BossBarsReloadListener...");

        event.registerReloadListener(new BossBarsReloadListener());
    }

    @SubscribeEvent
    public static void registerHolidayLayerDefinitions(
            EntityRenderersEvent.RegisterLayerDefinitions event
    ) {
        event.registerLayerDefinition(
                HolidayAccessoriesModel.WITHER_HAT_LAYER,
                HolidayAccessoriesModel::createWitherHatLayer
        );
        event.registerLayerDefinition(
                HolidayAccessoriesModel.DRAGON_ACCESSORIES_LAYER,
                HolidayAccessoriesModel::createDragonAccessoriesLayer
        );
    }

    @SubscribeEvent
    public static void addWitherHolidayLayer(EntityRenderersEvent.AddLayers event) {
        HolidayAccessoriesRenderer.initialize(event.getEntityModels());

        EntityRenderer<WitherBoss> renderer = event.getRenderer(EntityType.WITHER);
        if (!(renderer instanceof WitherBossRenderer witherRenderer)) {
            return;
        }

        witherRenderer.addLayer(new WitherChristmasLayer(witherRenderer));
    }
}
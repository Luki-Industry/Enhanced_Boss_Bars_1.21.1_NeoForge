package com.nakuring.enhanced_boss_bars.render;

import com.nakuring.enhanced_boss_bars.config.ConfigManager;
import com.nakuring.enhanced_boss_bars.config.util.BossBarPositionConfig;
import com.nakuring.enhanced_boss_bars.config.util.GeneralConfig;
import com.nakuring.enhanced_boss_bars.render.context.BossBarStackLayout;
import com.nakuring.enhanced_boss_bars.render.interfaces.BossBar;
import com.nakuring.enhanced_boss_bars.render.interfaces.BossBarGraphics;
import com.nakuring.enhanced_boss_bars.render.interfaces.BossBars;
import com.nakuring.enhanced_boss_bars.render.renderer.BossBarRender;
import com.nakuring.enhanced_boss_bars.render.util.*;
import com.nakuring.enhanced_boss_bars.util.BossBarData;
import com.nakuring.enhanced_boss_bars.util.BossBarEntry;
import com.nakuring.enhanced_boss_bars.util.BossBarKey;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class BossBarRenderPipeline {

    private record Position(int x, int y) {}
    private record BossBarBounds(int left, int right, int top, int bottom) {}

    private final BossBarRender render = new BossBarRender();
    private Map<UUID, BossBarBounds> boss_bar_bounds = Map.of();
    private int reported_boss_bar_bottom;

    public void run(
            BossBarGraphics graphics,
            BossBars client_boss_bars
    ) {

        GeneralConfig config = ConfigManager.generalConfig();

        Map<Position, List<PreparedBossBar>> bars_by_position = new LinkedHashMap<>();
        Map<UUID, BossBarBounds> rendered_bounds = new HashMap<>();
        reported_boss_bar_bottom = 0;

        for (BossBar client_boss_bar : client_boss_bars.getBossBars(config.max_boss_bars)) {
            BossBarEntry entry = BossBarMatcher.getBossBarEntry(
                    client_boss_bar.key(),
                    client_boss_bar.color()
            );

            BossBarData boss_bar = entry.data();

            Boolean second_phase = SecondPhaseManager.isSecondPhase(client_boss_bar.uuid(), boss_bar, client_boss_bar.percent());

            BossBarTextures textures = BossBarTextures.resolve(boss_bar, second_phase);

            PreparedBossBar prepared_boss_bar = new PreparedBossBar(
                    client_boss_bar,
                    entry,
                    textures
            );

            Position position = positionFor(entry.key(), config);
            bars_by_position.computeIfAbsent(position, ignored -> new ArrayList<>())
                    .add(prepared_boss_bar);
        }

        for (Map.Entry<Position, List<PreparedBossBar>> group : bars_by_position.entrySet()) {
            Position position = group.getKey();
            List<PreparedBossBar> prepared_boss_bars = group.getValue();
            BossBarStackLayout stack_layout = new BossBarStackLayout(
                    config,
                    graphics.screenWidth(),
                    graphics.screenHeight(),
                    graphics.effectiveScale(config.scale),
                    position.x(),
                    position.y()
            );

            stack_layout.prepare(prepared_boss_bars);
            int scale_origin_y = stack_layout.getCurrentBarY();

            graphics.pushScale(
                    graphics.effectiveScale(config.scale),
                    stack_layout.getAnchorX(),
                    scale_origin_y
            );

            for (PreparedBossBar prepared_boss_bar : prepared_boss_bars) {

                BossBar client_boss_bar = prepared_boss_bar.client_boss_bar();
                BossBarEntry boss_bar_entry = prepared_boss_bar.entry();
                BossBarData boss_bar = boss_bar_entry.data();
                BossBarTextures textures = prepared_boss_bar.textures();

                String name = client_boss_bar.name().getString();
                int name_width = graphics.textWidth(name);

                BossBarLayout layout = BossBarLayout.calculateCoords(stack_layout, boss_bar, textures, name_width, boss_bar_entry.generic());
                rendered_bounds.put(
                        client_boss_bar.uuid(),
                        boundsFor(
                                layout,
                                boss_bar,
                                textures,
                                boss_bar_entry,
                                name_width,
                                name,
                                scale_origin_y,
                                graphics.effectiveScale(config.scale)
                        )
                );

                render.draw(
                        graphics,
                        boss_bar_entry,
                        layout,
                        textures,
                        client_boss_bar.percent(),
                        client_boss_bar.name()
                );

                stack_layout.advanceToNextBar(prepared_boss_bar);
            }

            graphics.popScale();
        }

        boss_bar_bounds = Map.copyOf(rendered_bounds);
        SecondPhaseManager.cleanup(client_boss_bars.uuids());
    }

    public void updateBossBarEvent(CustomizeGuiOverlayEvent.BossEventProgress event) {
        BossBarBounds bounds = boss_bar_bounds.get(event.getBossEvent().getId());
        int screen_center_x = event.getWindow().getGuiScaledWidth() / 2;

        // Jade uses this increment to calculate whether its centered tooltip overlaps a boss bar.
        if (bounds == null
                || bounds.right() <= screen_center_x - 91
                || bounds.left() >= screen_center_x + 91) {
            event.setIncrement(0);
            return;
        }

        reported_boss_bar_bottom = Math.max(
                reported_boss_bar_bottom,
                bounds.bottom()
        );
        event.setIncrement(reported_boss_bar_bottom - event.getY());
    }

    private BossBarBounds boundsFor(
            BossBarLayout layout,
            BossBarData boss_bar,
            BossBarTextures textures,
            BossBarEntry entry,
            int name_width,
            String name,
            int scale_origin_y,
            double scale
    ) {
        int overlay_left = scaledFloor(layout.overlay_x(), layout.x(), scale);
        int overlay_right = scaledCeil(
                layout.overlay_x() + textures.overlay_width(),
                layout.x(),
                scale
        );
        int overlay_top = scaledFloor(layout.overlay_y(), scale_origin_y, scale);
        int overlay_bottom = scaledCeil(
                layout.overlay_y() + textures.overlay_height(),
                scale_origin_y,
                scale
        );
        int health_left = scaledFloor(layout.health_x(), layout.x(), scale);
        int health_right = scaledCeil(
                layout.health_x() + boss_bar.health_bar_width(),
                layout.x(),
                scale
        );
        int health_top = scaledFloor(layout.health_y(), scale_origin_y, scale);
        int health_bottom = scaledCeil(
                layout.health_y() + boss_bar.health_bar_height(),
                scale_origin_y,
                scale
        );

        int left = Math.min(overlay_left, health_left);
        int right = Math.max(overlay_right, health_right);
        int top = Math.min(overlay_top, health_top);
        int bottom = Math.max(overlay_bottom, health_bottom);

        if (entry.generic()) {
            left = Math.min(left, scaledFloor(layout.name_x(), layout.x(), scale));
            right = Math.max(
                    right,
                    scaledCeil(layout.name_x() + name_width, layout.x(), scale)
            );
            top = Math.min(top, scaledFloor(layout.name_y(), scale_origin_y, scale));
            bottom = Math.max(
                    bottom,
                    scaledCeil(layout.name_y() + 9, scale_origin_y, scale)
            );
        } else if (entry.key().value().equals("entity.minecraft.wither")) {
            int name_x = layout.x() - name_width / 2;
            int name_y = layout.overlay_y() + 28;
            left = Math.min(left, scaledFloor(name_x, layout.x(), scale));
            right = Math.max(right, scaledCeil(name_x + name_width, layout.x(), scale));
            top = Math.min(top, scaledFloor(name_y, scale_origin_y, scale));
            bottom = Math.max(bottom, scaledCeil(name_y + 9, scale_origin_y, scale));
        }

        return new BossBarBounds(left, right, top, bottom);
    }

    private int scaledFloor(int value, int origin, double scale) {
        return (int) Math.floor(origin + (value - origin) * scale);
    }

    private int scaledCeil(int value, int origin, double scale) {
        return (int) Math.ceil(origin + (value - origin) * scale);
    }

    private Position positionFor(
            BossBarKey key,
            GeneralConfig general
    ) {
        BossBarPositionConfig override = switch (key.value()) {
            case "entity.minecraft.wither" -> ConfigManager.config().wither_position;
            case "entity.minecraft.ender_dragon" -> ConfigManager.config().ender_dragon_position;
            default -> null;
        };

        if (override != null && override.enabled) {
            return new Position(override.position_x, override.position_y);
        }

        return new Position(general.position_x, general.position_y);
    }
}

package com.nakuring.enhanced_boss_bars.render.renderer;

import com.nakuring.enhanced_boss_bars.render.interfaces.BossBarGraphics;
import com.nakuring.enhanced_boss_bars.render.util.BossBarLayout;
import com.nakuring.enhanced_boss_bars.render.util.BossBarTextures;
import com.nakuring.enhanced_boss_bars.util.BossBarData;
import com.nakuring.enhanced_boss_bars.util.BossBarEntry;
import net.minecraft.network.chat.Component;

import java.util.Map;

public class BossBarRender {

    private static final Map<String, Integer> colors = Map.of(
            "pink",   0xf90cbc,
            "blue",   0x299cbc,
            "red",    0xad2831,
            "green",  0x3ebe6d,
            "yellow", 0xffb300,
            "purple", 0x610cf9,
            "white",  0xebf8ff
    );

    public void draw(
            BossBarGraphics bridge,
            BossBarEntry entry,
            BossBarLayout layout,
            BossBarTextures textures,
            float percent,
            Component name
    ) {

        BossBarData boss_bar = entry.data();

        if (boss_bar.health_bar_before_overlay()){
            drawHealth(bridge, boss_bar, layout, textures, percent);
            drawOverlay(bridge, layout, textures);
        }
        else{
            drawOverlay(bridge, layout, textures);
            drawHealth(bridge, boss_bar, layout, textures, percent);
        }

        if (entry.generic()) {
            drawName(bridge, entry, layout, name, layout.name_x(), layout.name_y());
        } else if (entry.key().value().equals("entity.minecraft.wither")) {
            int name_x = layout.x() - bridge.textWidth(name.getString()) / 2;
            int name_y = layout.overlay_y() + 28;
            drawName(bridge, entry, layout, name, name_x, name_y);
        }
    }

    private void drawHealth(BossBarGraphics bridge, BossBarData boss_bar, BossBarLayout layout, BossBarTextures textures, float percent) {
        bridge.drawTexture(
                textures.background(),
                layout.health_x(),
                layout.health_y(),
                textures.health_background_texture_coord_x(),
                textures.health_background_texture_coord_y(),
                boss_bar.health_bar_width(),
                boss_bar.health_bar_height(),
                textures.health_background_texture_width(),
                textures.health_background_texture_height()
        );

        bridge.drawTexture(
                textures.progress(),
                layout.health_x(),
                layout.health_y(),
                textures.health_color_texture_coord_x(),
                textures.health_color_texture_coord_y(),
                (int) (boss_bar.health_bar_width() * percent),
                boss_bar.health_bar_height(),
                textures.health_color_texture_width(),
                textures.health_color_texture_height()
        );
    }

    private void drawOverlay(BossBarGraphics bridge        , BossBarLayout layout, BossBarTextures textures) {
        bridge.drawTexture(
                textures.overlay(),
                layout.overlay_x(),
                layout.overlay_y(),
                textures.overlay_texture_coord_x(),
                textures.overlay_texture_coord_y(),
                textures.overlay_width(),
                textures.overlay_height(),
                textures.overlay_texture_width(),
                textures.overlay_texture_height()
        );
    }

    private void drawName(
            BossBarGraphics bridge,
            BossBarEntry entry,
            BossBarLayout layout,
            Component name,
            int x,
            int y
    ) {
        int color = colors.getOrDefault(entry.key().value(), 0xFFFFFF);
        String plain_name = name.getString();

        int[][] outline = {
                {-1,0},{1,0},{0,-1},{0,1},
                {-1,-1},{-1,1},{1,-1},{1,1}
        };

        for (int[] o : outline)
            bridge.drawText(Component.literal(plain_name), x + o[0], y + o[1], 0x161616, false
            );

        bridge.drawText(name, x, y, color, false);
    }
}
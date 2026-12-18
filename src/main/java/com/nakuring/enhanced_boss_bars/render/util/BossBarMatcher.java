package com.nakuring.enhanced_boss_bars.render.util;

import com.nakuring.enhanced_boss_bars.BossBarsManager;
import com.nakuring.enhanced_boss_bars.util.BossBarEntry;
import com.nakuring.enhanced_boss_bars.util.BossBarKey;

public class BossBarMatcher {

    public static BossBarEntry getBossBarEntry(BossBarKey name_key, String color) {
        BossBarEntry entry = BossBarsManager.getBossBar(name_key);

        if (entry != null && entry.data() != null && entry.isEnabled()) {
            return entry;
        }

        BossBarKey vanilla_boss_key = name_key.type() == BossBarKey.Type.contains
                ? switch (color) {
                    case "purple" -> new BossBarKey(
                            "entity.minecraft.wither",
                            BossBarKey.Type.translation
                    );
                    case "pink" -> new BossBarKey(
                            "entity.minecraft.ender_dragon",
                            BossBarKey.Type.translation
                    );
                    default -> null;
                }
                : null;

        if (vanilla_boss_key != null) {
            BossBarEntry vanilla_boss = BossBarsManager.getBossBar(vanilla_boss_key);
            if (vanilla_boss != null && vanilla_boss.data() != null && vanilla_boss.isEnabled()) {
                return vanilla_boss;
            }
        }

        return BossBarsManager.getBossBar(
                new BossBarKey(
                        color,
                        BossBarKey.Type.color
                )
        );
    }
}
package com.nakuring.enhanced_boss_bars.config.util;

public class GeneralConfig {

    public boolean enhanced_boss_bars_enabled = true;
    public HorizontalAlignment horizontal_alignment = HorizontalAlignment.Center;
    public VerticalDirection vertical_direction = VerticalDirection.Down;
    public int position_x = 50;
    public int position_y = 1;
    public int scale = 3;
    public boolean bar_preview = false;
    public int max_boss_bars = 3;
    public boolean max_boss_bars_preview = false;
    public boolean wither_christmas_hat = false;
    public boolean ender_dragon_christmas_hat = false;
    public boolean ender_dragon_christmas_garland = false;

    public enum HorizontalAlignment {
        Left,
        Center,
        Right
    }

    public enum VerticalDirection {
        Up,
        Down
    }

}
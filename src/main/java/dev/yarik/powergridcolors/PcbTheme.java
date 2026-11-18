package dev.yarik.powergridcolors;

import net.minecraft.network.chat.Component;

public enum PcbTheme {
    DEFAULT("powergrid_colors.theme.default", 0x00000000, 0xFF3D6FB4),
    GREEN("powergrid_colors.theme.green", 0xF20D3B18, 0xFF1B6B2E),
    BLACK("powergrid_colors.theme.black", 0xF6141416, 0xFF2A2A2E),
    RED("powergrid_colors.theme.red", 0xF2661111, 0xFF9E2424),
    PURPLE("powergrid_colors.theme.purple", 0xF2461864, 0xFF63288C),
    WHITE("powergrid_colors.theme.white", 0xF6DDD9CE, 0xFFECE7DB);

    public final String translationKey;
    public final int baseColor;
    public final int iconColor;

    PcbTheme(String translationKey, int baseColor, int iconColor) {
        this.translationKey = translationKey;
        this.baseColor = baseColor;
        this.iconColor = iconColor;
    }

    public Component getDisplayName() {
        return Component.translatable(translationKey);
    }

    public PcbTheme next() {
        PcbTheme[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

    public PcbTheme prev() {
        PcbTheme[] values = values();
        return values[(ordinal() - 1 + values.length) % values.length];
    }
}

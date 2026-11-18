package dev.yarik.powergridcolors;

import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class TraceColorManager {
    // White is excluded for wires because it is visually identical to "Default" (white traces)
    private static final ComponentColor[] TRACE_COLORS = Arrays.stream(ComponentColor.values())
            .filter(c -> c != ComponentColor.WHITE)
            .toArray(ComponentColor[]::new);

    private static ComponentColor selectedColor = ComponentColor.DEFAULT;

    private TraceColorManager() {}

    public static ComponentColor[] getTraceColors() {
        return TRACE_COLORS;
    }

    public static ComponentColor getSelectedColor() {
        return selectedColor;
    }

    public static void setSelectedColor(ComponentColor color) {
        if (color == null || color == ComponentColor.WHITE) {
            selectedColor = ComponentColor.DEFAULT;
        } else {
            selectedColor = color;
        }
    }

    public static ComponentColor cycleNext() {
        int currentIndex = 0;
        for (int i = 0; i < TRACE_COLORS.length; i++) {
            if (TRACE_COLORS[i] == selectedColor) {
                currentIndex = i;
                break;
            }
        }
        int next = (currentIndex + 1) % TRACE_COLORS.length;
        selectedColor = TRACE_COLORS[next];
        return selectedColor;
    }

    public static ComponentColor cyclePrev() {
        int currentIndex = 0;
        for (int i = 0; i < TRACE_COLORS.length; i++) {
            if (TRACE_COLORS[i] == selectedColor) {
                currentIndex = i;
                break;
            }
        }
        int prev = (currentIndex - 1 + TRACE_COLORS.length) % TRACE_COLORS.length;
        selectedColor = TRACE_COLORS[prev];
        return selectedColor;
    }

    public static int getPreviewColor() {
        if (selectedColor.isDefault()) {
            return 0x80FFFFFF;
        }
        return 0x80000000 | (selectedColor.argb & 0x00FFFFFF);
    }

    public static int getIndicatorColor() {
        if (selectedColor.isDefault()) {
            return 0xFFFFFFFF;
        }
        return selectedColor.argb;
    }

    public static List<Component> getTooltipLines() {
        return List.of(
                Component.translatable("powergrid_colors.gui.trace_tooltip", getColorComponent(selectedColor)),
                Component.translatable("powergrid_colors.gui.trace_controls")
        );
    }

    public static Component getTooltipText() {
        return Component.translatable("powergrid_colors.gui.trace_tooltip", getColorComponent(selectedColor));
    }

    public static Component getColorComponent(ComponentColor color) {
        return Component.translatable("powergrid_colors.color." + color.name().toLowerCase(Locale.ROOT));
    }

    public static String getColorName(ComponentColor color) {
        return getColorComponent(color).getString();
    }
}

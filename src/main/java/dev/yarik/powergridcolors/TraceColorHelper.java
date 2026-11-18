package dev.yarik.powergridcolors;

import net.minecraft.nbt.CompoundTag;

public final class TraceColorHelper {
    public static final String FRONT_COLORS_TAG = "FrontTraceColors";
    public static final String BACK_COLORS_TAG = "BackTraceColors";
    public static final int TRACE_PADDING = 1;

    private TraceColorHelper() {}

    public static boolean hasNonZero(byte[] arr) {
        if (arr == null) return false;
        for (byte b : arr) {
            if (b != 0) return true;
        }
        return false;
    }

    public static void serializeColors(CompoundTag tag, ITraceColorLayer front, ITraceColorLayer back) {
        if (front != null) {
            byte[] colors = front.powergridColors$getColors();
            if (hasNonZero(colors)) {
                tag.putByteArray(FRONT_COLORS_TAG, colors.clone());
            }
        }
        if (back != null) {
            byte[] colors = back.powergridColors$getColors();
            if (hasNonZero(colors)) {
                tag.putByteArray(BACK_COLORS_TAG, colors.clone());
            }
        }
    }

    public static void deserializeColors(CompoundTag tag, ITraceColorLayer front, ITraceColorLayer back) {
        if (front != null) {
            if (tag.contains(FRONT_COLORS_TAG)) {
                front.powergridColors$setColors(tag.getByteArray(FRONT_COLORS_TAG));
            } else {
                front.powergridColors$setColors(null);
            }
        }
        if (back != null) {
            if (tag.contains(BACK_COLORS_TAG)) {
                back.powergridColors$setColors(tag.getByteArray(BACK_COLORS_TAG));
            } else {
                back.powergridColors$setColors(null);
            }
        }
    }

    public static int resolveColor(byte colorId, int defaultColor) {
        if (colorId <= 0 || colorId >= ComponentColor.values().length) {
            return defaultColor;
        }
        ComponentColor compColor = ComponentColor.values()[colorId];
        if (compColor.isDefault()) {
            return defaultColor;
        }
        int alpha = defaultColor & 0xFF000000;
        return alpha | (compColor.argb & 0x00FFFFFF);
    }
}

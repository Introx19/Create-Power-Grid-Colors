package dev.yarik.powergridcolors;

/**
 * Colour choices for a component's outline and pads.
 * DEFAULT keeps Power Grid's original colours.
 */
public enum ComponentColor {
    DEFAULT(0),
    WHITE(0xFFF9FFFE),
    ORANGE(0xFFF9801D),
    MAGENTA(0xFFC74EBD),
    LIGHT_BLUE(0xFF3AB3DA),
    YELLOW(0xFFFED83D),
    LIME(0xFF80C71F),
    PINK(0xFFF38BAA),
    GRAY(0xFF474F52),
    LIGHT_GRAY(0xFF9D9D97),
    CYAN(0xFF169C9C),
    PURPLE(0xFF8932B8),
    BLUE(0xFF3C44AA),
    BROWN(0xFF835432),
    GREEN(0xFF5E7C16),
    RED(0xFFB02E26),
    BLACK(0xFF1D1D21);

    public final int argb;

    ComponentColor(int argb) {
        this.argb = argb;
    }

    public boolean isDefault() {
        return this == DEFAULT;
    }
}

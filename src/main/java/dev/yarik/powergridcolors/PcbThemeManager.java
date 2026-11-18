package dev.yarik.powergridcolors;

public final class PcbThemeManager {
    private static PcbTheme currentTheme = PcbTheme.DEFAULT;

    private PcbThemeManager() {}

    public static PcbTheme getCurrentTheme() {
        return currentTheme;
    }

    public static void setCurrentTheme(PcbTheme theme) {
        currentTheme = (theme != null) ? theme : PcbTheme.DEFAULT;
    }

    public static PcbTheme cycleNext() {
        currentTheme = currentTheme.next();
        return currentTheme;
    }

    public static PcbTheme cyclePrev() {
        currentTheme = currentTheme.prev();
        return currentTheme;
    }
}

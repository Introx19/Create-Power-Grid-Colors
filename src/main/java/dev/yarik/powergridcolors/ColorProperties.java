package dev.yarik.powergridcolors;

import org.patryk3211.powergrid.circuits.components.properties.EnumProperty;

/**
 * Per-component colour properties. They appear in the component's properties window,
 * next to the lamp colour, because they are added to every component.
 */
public final class ColorProperties {
    public static final EnumProperty<ComponentColor> OUTLINE_COLOR = new EnumProperty<>(
            PowergridColors.MOD_ID, "outline_color", ComponentColor.class,
            ComponentColor.values(), ComponentColor.DEFAULT
    );

    public static final EnumProperty<ComponentColor> TERMINAL_COLOR = new EnumProperty<>(
            PowergridColors.MOD_ID, "terminal_color", ComponentColor.class,
            ComponentColor.values(), ComponentColor.DEFAULT
    );

    private ColorProperties() {}
}

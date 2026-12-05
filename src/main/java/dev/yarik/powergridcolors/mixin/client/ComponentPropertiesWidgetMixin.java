package dev.yarik.powergridcolors.mixin.client;

import dev.yarik.powergridcolors.ColorProperties;
import dev.yarik.powergridcolors.ComponentColor;
import dev.yarik.powergridcolors.client.ColorEnumPropertyWidget;
import net.minecraft.client.gui.Font;
import org.patryk3211.powergrid.circuits.components.properties.PropertyEntry;
import org.patryk3211.powergrid.circuits.gui.ComponentPropertiesWidget;
import org.patryk3211.powergrid.circuits.gui.PropertyWidget;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Replaces the read-only {@code ConstantPropertyWidget} with an interactive {@link ColorEnumPropertyWidget}
 * for {@code outline_color} and {@code terminal_color} in PowerGrid 0.5.4.1.
 */
@Mixin(ComponentPropertiesWidget.class)
@SuppressWarnings("all")
public abstract class ComponentPropertiesWidgetMixin {
    @Shadow @Final private Font textRenderer;
    @Shadow private PlacedComponent component;

    @ModifyArg(
            method = "setComponent",
            at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 2),
            index = 0,
            remap = false
    )
    private Object powergridColors$replaceColorConstantWidget(Object widgetObj) {
        if (this.component != null && widgetObj instanceof PropertyWidget<?, ?> pw) {
            // Match by position/property: if it's our color property, wrap in ColorEnumPropertyWidget
            if (this.component.has(ColorProperties.OUTLINE_COLOR)) {
                PropertyEntry<ComponentColor> outline = this.component.getEntry(ColorProperties.OUTLINE_COLOR);
                if (isSameEntry(pw, outline)) {
                    return new ColorEnumPropertyWidget(this.textRenderer, pw.getX(), pw.getY(), outline);
                }
            }
            if (this.component.has(ColorProperties.TERMINAL_COLOR)) {
                PropertyEntry<ComponentColor> terminal = this.component.getEntry(ColorProperties.TERMINAL_COLOR);
                if (isSameEntry(pw, terminal)) {
                    return new ColorEnumPropertyWidget(this.textRenderer, pw.getX(), pw.getY(), terminal);
                }
            }
        }
        return widgetObj;
    }

    private static boolean isSameEntry(PropertyWidget<?, ?> pw, PropertyEntry<?> target) {
        try {
            var field = PropertyWidget.class.getDeclaredField("property");
            field.setAccessible(true);
            return field.get(pw) == target;
        } catch (Throwable ignored) {
            return false;
        }
    }
}

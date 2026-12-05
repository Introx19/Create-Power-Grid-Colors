package dev.yarik.powergridcolors.client;

import dev.yarik.powergridcolors.ComponentColor;
import dev.yarik.powergridcolors.TraceColorManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import org.patryk3211.powergrid.circuits.components.properties.PropertyEntry;
import org.patryk3211.powergrid.circuits.gui.ComponentPropertiesWidget;
import org.patryk3211.powergrid.circuits.gui.PropertyWidget;

/**
 * Interactive color selector widget for {@code outline_color} and {@code terminal_color}
 * in PowerGrid 0.5.4.1 (which does not yet include {@code EnumPropertyWidget}).
 */
public class ColorEnumPropertyWidget extends PropertyWidget<ComponentColor, PropertyEntry<ComponentColor>> {
    private static final ComponentColor[] VALUES = ComponentColor.values();

    public ColorEnumPropertyWidget(Font textRenderer, int x, int y, PropertyEntry<ComponentColor> property) {
        super(textRenderer, x, y, property);
        this.width = 60;
        this.height = 20;
    }

    public PropertyEntry<ComponentColor> getPropertyEntry() {
        return this.property;
    }

    @Override
    protected void doRender(GuiGraphics ctx, int mouseX, int mouseY, float partialTicks) {
        int x = getX();
        int y = getY();
        ctx.blit(ComponentPropertiesWidget.PROPERTIES, x, y, 0, 57, 60, 20);

        ComponentColor current = this.property.get();
        if (current == null) current = ComponentColor.DEFAULT;

        int textStartX = x + 6;
        if (!current.isDefault()) {
            ctx.fill(x + 5, y + 6, x + 13, y + 14, current.argb);
            ctx.renderOutline(x + 5, y + 6, 8, 8, 0xFF000000);
            textStartX = x + 16;
        }

        String label = TraceColorManager.getColorComponent(current).getString();
        int maxWidth = (x + 56) - textStartX;
        if (this.textRenderer.width(label) > maxWidth) {
            label = this.textRenderer.plainSubstrByWidth(label, Math.max(8, maxWidth - 4)) + "..";
        }

        int textColor = isHoveredOrFocused() ? 0xFFFFFF : 0xE0E0E0;
        ctx.drawString(this.textRenderer, label, textStartX, y + 6, textColor, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isMouseOver(mouseX, mouseY)) {
            return false;
        }
        ComponentColor current = this.property.get();
        int idx = current != null ? current.ordinal() : 0;
        if (button == 1) {
            idx = (idx - 1 + VALUES.length) % VALUES.length;
        } else {
            idx = (idx + 1) % VALUES.length;
        }
        this.property.set(VALUES[idx]);
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        return true;
    }
}

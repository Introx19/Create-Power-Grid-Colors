package dev.yarik.powergridcolors.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.yarik.powergridcolors.ColorContext;
import dev.yarik.powergridcolors.TraceColorManager;
import net.minecraft.client.gui.GuiGraphics;
import org.patryk3211.powergrid.circuits.components.Component;
import org.patryk3211.powergrid.circuits.gui.CircuitEditWidget;
import org.patryk3211.powergrid.circuits.schematic.ComponentFootprint;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Handles ghost component coloring and dynamic preview wire coloring while dragging traces.
 */
@Mixin(CircuitEditWidget.class)
@SuppressWarnings("all")
public abstract class CircuitEditWidgetMixin {

    @Shadow
    private PlacedComponent placedComponent;

    @ModifyArg(
            method = "doRender",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"),
            index = 4,
            remap = false
    )
    private int powergridColors$modifyLinePreviewColor(int originalColor) {
        if (originalColor == 0x80FFFFFF) {
            return TraceColorManager.getPreviewColor();
        }
        return originalColor;
    }

    @WrapOperation(
            method = "doRender",
            at = @At(value = "INVOKE",
                    target = "Lorg/patryk3211/powergrid/circuits/schematic/ComponentFootprint;render(Lnet/minecraft/client/gui/GuiGraphics;Lorg/patryk3211/powergrid/circuits/components/Component;IIZ)V",
                    remap = false),
            remap = false
    )
    private void powergridColors$wrapGhostRender(ComponentFootprint footprint, GuiGraphics ctx, Component component,
                                                 int x, int y, boolean hovering,
                                                 Operation<Void> original) {
        ColorContext.enter(this.placedComponent, "ghost");
        try {
            original.call(footprint, ctx, component, x, y, hovering);
        } finally {
            ColorContext.exit();
        }
    }
}

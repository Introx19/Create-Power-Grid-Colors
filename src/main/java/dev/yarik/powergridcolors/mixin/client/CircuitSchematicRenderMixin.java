package dev.yarik.powergridcolors.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.yarik.powergridcolors.ColorContext;
import dev.yarik.powergridcolors.client.TraceColorRenderer;
import net.minecraft.client.gui.GuiGraphics;
import org.patryk3211.powergrid.circuits.components.Component;
import org.patryk3211.powergrid.circuits.schematic.CircuitLayer;
import org.patryk3211.powergrid.circuits.schematic.CircuitSchematicRender;
import org.patryk3211.powergrid.circuits.schematic.ComponentFootprint;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Handles colored footprint rendering for components and colored trace rendering for circuit layers.
 */
@Mixin(CircuitSchematicRender.class)
@SuppressWarnings("all")
public abstract class CircuitSchematicRenderMixin {

    @Inject(
            method = "renderLayer(Lorg/patryk3211/powergrid/circuits/schematic/CircuitLayer;Lnet/minecraft/client/gui/GuiGraphics;IIII)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void powergridColors$renderLayerColored(CircuitLayer layer, GuiGraphics ctx, int xOffset, int yOffset, int scale, int color, CallbackInfo ci) {
        TraceColorRenderer.renderLayerColored(layer, ctx, xOffset, yOffset, scale, color);
        ci.cancel();
    }

    // Overload 1 (5 arguments): used in preview/design table view screen
    @WrapOperation(
            method = "renderComponents(Lorg/patryk3211/powergrid/circuits/schematic/CircuitSchematic;Lnet/minecraft/client/gui/GuiGraphics;III)V",
            at = @At(value = "INVOKE",
                    target = "Lorg/patryk3211/powergrid/circuits/schematic/ComponentFootprint;render(Lnet/minecraft/client/gui/GuiGraphics;Lorg/patryk3211/powergrid/circuits/components/Component;IIZ)V",
                    remap = false),
            remap = false
    )
    private static void powergridColors$wrapFootprintRenderPreview(ComponentFootprint footprint, GuiGraphics ctx, Component component,
                                                                   int x, int y, boolean hovering,
                                                                   Operation<Void> original,
                                                                   @Local PlacedComponent placed) {
        ColorContext.enter(placed, "board_preview");
        try {
            original.call(footprint, ctx, component, x, y, hovering);
        } finally {
            ColorContext.exit();
        }
    }

    // Overload 2 (7 arguments): used in interactive circuit edit screen (with mouse coordinates)
    @WrapOperation(
            method = "renderComponents(Lorg/patryk3211/powergrid/circuits/schematic/CircuitSchematic;Lnet/minecraft/client/gui/GuiGraphics;IIIII)V",
            at = @At(value = "INVOKE",
                    target = "Lorg/patryk3211/powergrid/circuits/schematic/ComponentFootprint;render(Lnet/minecraft/client/gui/GuiGraphics;Lorg/patryk3211/powergrid/circuits/components/Component;IIZ)V",
                    remap = false),
            remap = false
    )
    private static void powergridColors$wrapFootprintRenderEditor(ComponentFootprint footprint, GuiGraphics ctx, Component component,
                                                                   int x, int y, boolean hovering,
                                                                   Operation<Void> original,
                                                                   @Local PlacedComponent placed) {
        ColorContext.enter(placed, "board_editor");
        try {
            original.call(footprint, ctx, component, x, y, hovering);
        } finally {
            ColorContext.exit();
        }
    }
}

package dev.yarik.powergridcolors.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.yarik.powergridcolors.client.TraceColorRenderer;
import net.minecraft.client.gui.GuiGraphics;
import org.patryk3211.powergrid.circuits.editor.CircuitDesignTableScreen;
import org.patryk3211.powergrid.circuits.schematic.CircuitSchematic;
import org.patryk3211.powergrid.circuits.schematic.Line;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * Renders colored wire traces in the Circuit Design Table preview screen on PowerGrid 0.5.4.1.
 */
@Mixin(CircuitDesignTableScreen.class)
@SuppressWarnings("all")
public abstract class CircuitDesignTableScreenMixin {
    @Shadow private CircuitSchematic schematic;
    @Shadow private List<Line> linesFg;
    @Shadow private List<Line> linesBg;

    @WrapOperation(
            method = "renderBg",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/patryk3211/powergrid/circuits/schematic/CircuitSchematicRender;renderLayer(Ljava/util/List;Lnet/minecraft/client/gui/GuiGraphics;IIII)V"
            )
    )
    private void powergridColors$renderPreviewLayerColored(
            List<Line> lines,
            GuiGraphics ctx,
            int xOffset,
            int yOffset,
            int scale,
            int color,
            Operation<Void> original
    ) {
        if (schematic != null) {
            if (lines == this.linesFg) {
                TraceColorRenderer.renderLayerColored(schematic.front(), ctx, xOffset, yOffset, scale, color);
                return;
            }
            if (lines == this.linesBg) {
                TraceColorRenderer.renderLayerColored(schematic.back(), ctx, xOffset, yOffset, scale, color);
                return;
            }
        }
        original.call(lines, ctx, xOffset, yOffset, scale, color);
    }
}

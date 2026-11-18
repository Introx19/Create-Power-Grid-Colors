package dev.yarik.powergridcolors.mixin.client;

import dev.yarik.powergridcolors.ColorContext;
import org.patryk3211.powergrid.circuits.schematic.ComponentFootprint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Replaces the hard-coded outline and terminal colours of a component footprint with the
 * colours chosen on the component being drawn. Only active while ColorContext holds a component.
 */
@Mixin(ComponentFootprint.class)
@SuppressWarnings("all")
public abstract class ComponentFootprintMixin {

    // COLOR_COMPONENT_OUTLINE = 0x80F078EE
    @ModifyConstant(method = "render", constant = @Constant(intValue = 0x80F078EE), remap = false)
    private int powergridColors$outline(int original) {
        return ColorContext.outline(original);
    }

    // COLOR_TERMINAL = 0xFFFCB603
    @ModifyConstant(method = "renderPads", constant = @Constant(intValue = 0xFFFCB603), remap = false)
    private int powergridColors$terminal(int original) {
        return ColorContext.terminal(original);
    }
}

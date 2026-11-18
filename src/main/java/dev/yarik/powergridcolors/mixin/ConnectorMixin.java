package dev.yarik.powergridcolors.mixin;

import com.google.common.collect.ImmutableCollection;
import dev.yarik.powergridcolors.ColorProperties;
import org.patryk3211.powergrid.circuits.components.ConnectorComponent;
import org.patryk3211.powergrid.circuits.components.properties.ComponentProperty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds the terminal colour property to connectors only.
 */
@Mixin(ConnectorComponent.class)
@SuppressWarnings("all")
public abstract class ConnectorMixin {

    @Inject(method = "addProperties", at = @At("TAIL"), remap = false)
    private void powergridColors$addTerminalColor(ImmutableCollection.Builder<ComponentProperty<?>> properties, CallbackInfo ci) {
        properties.add(ColorProperties.TERMINAL_COLOR);
    }
}

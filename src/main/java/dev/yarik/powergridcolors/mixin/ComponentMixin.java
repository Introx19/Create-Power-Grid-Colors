package dev.yarik.powergridcolors.mixin;

import com.google.common.collect.ImmutableCollection;
import dev.yarik.powergridcolors.ColorProperties;
import org.patryk3211.powergrid.circuits.components.Component;
import org.patryk3211.powergrid.circuits.components.properties.ComponentProperty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds the outline colour property to every component.
 */
@Mixin(Component.class)
@SuppressWarnings("all")
public abstract class ComponentMixin {

    @Inject(method = "addProperties", at = @At("TAIL"), remap = false)
    private void powergridColors$addOutlineColor(ImmutableCollection.Builder<ComponentProperty<?>> properties, CallbackInfo ci) {
        properties.add(ColorProperties.OUTLINE_COLOR);
    }
}

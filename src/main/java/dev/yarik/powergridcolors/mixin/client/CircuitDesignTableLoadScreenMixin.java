package dev.yarik.powergridcolors.mixin.client;

import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import dev.yarik.powergridcolors.client.LocalColorCache;
import dev.yarik.powergridcolors.network.ServerPresence;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.patryk3211.powergrid.circuits.editor.AbstractCircuitDesignTableMenu;
import org.patryk3211.powergrid.circuits.editor.CircuitDesignTableLoadScreen;
import org.patryk3211.powergrid.circuits.schematic.CircuitSchematic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Saves colors from a loaded {@code .nbt} circuit schematic file into {@link LocalColorCache}
 * when connected to a server without {@code powergrid_colors}.
 */
@Mixin(CircuitDesignTableLoadScreen.class)
@SuppressWarnings("all")
public abstract class CircuitDesignTableLoadScreenMixin {

    @Redirect(
            method = "load()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/patryk3211/powergrid/circuits/schematic/CircuitSchematic;fromNbt(Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/nbt/CompoundTag;)Lorg/patryk3211/powergrid/circuits/schematic/CircuitSchematic;"
            ),
            remap = false
    )
    private CircuitSchematic powergridColors$cacheLoadedSchematicColors(HolderLookup.Provider provider, CompoundTag tag) {
        CircuitSchematic schematic = CircuitSchematic.fromNbt(provider, tag);
        if (!ServerPresence.isModPresentOnServer() && schematic != null) {
            var menu = ((AbstractSimiContainerScreen<?>) (Object) this).getMenu();
            if (menu instanceof AbstractCircuitDesignTableMenu<?> tableMenu && tableMenu.contentHolder != null) {
                LocalColorCache.saveFrom(schematic, tableMenu.contentHolder.getLevel(), tableMenu.contentHolder.getBlockPos());
            } else {
                LocalColorCache.saveFrom(schematic);
            }
        }
        return schematic;
    }
}

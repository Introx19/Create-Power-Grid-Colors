package dev.yarik.powergridcolors.mixin.client;

import dev.yarik.powergridcolors.PowergridColors;
import dev.yarik.powergridcolors.network.ServerPresence;
import net.minecraft.resources.ResourceLocation;
import org.patryk3211.powergrid.collections.ModdedPackets;
import org.patryk3211.powergrid.network.C2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents sending {@code UpdateComponentBiPacket} for {@code powergrid_colors:*} properties
 * to a server that does not have {@code powergrid_colors} installed (where unknown property IDs
 * would throw an {@code IllegalArgumentException}).
 */
@Mixin(ModdedPackets.class)
@SuppressWarnings("all")
public abstract class ModdedPacketsClientMixin {

    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true, remap = false)
    private static void powergridColors$guardComponentUpdatePacket(C2SPacket packet, CallbackInfo ci) {
        if (!ServerPresence.isModPresentOnServer() && packet instanceof UpdateComponentBiPacketAccessor accessor) {
            ResourceLocation propId = accessor.powergridColors$getPropertyId();
            if (propId != null && PowergridColors.MOD_ID.equals(propId.getNamespace())) {
                ci.cancel();
            }
        }
    }
}

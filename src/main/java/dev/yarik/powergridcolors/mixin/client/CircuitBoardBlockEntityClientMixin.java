package dev.yarik.powergridcolors.mixin.client;

import dev.yarik.powergridcolors.client.LocalColorCache;
import dev.yarik.powergridcolors.network.ServerPresence;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.patryk3211.powergrid.circuits.circuitboard.CircuitBoardBlockEntity;
import org.patryk3211.powergrid.circuits.components.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client-only mixin on CircuitBoardBlockEntity to apply locally cached colors after
 * NBT deserialization when connected to a server without {@code powergrid_colors}.
 */
@Mixin(CircuitBoardBlockEntity.class)
@SuppressWarnings("all")
public abstract class CircuitBoardBlockEntityClientMixin {

    @Inject(method = "read", at = @At("RETURN"), remap = false)
    private void powergridColors$applyCachedColorsOnRead(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        CircuitBoardBlockEntity self = (CircuitBoardBlockEntity) (Object) this;
        if (self.getLevel() != null && self.getLevel().isClientSide && !ServerPresence.isModPresentOnServer()) {
            if (LocalColorCache.applyTo(self.getSchematic(), self.getLevel(), self.getBlockPos())) {
                self.quads = null;
                self.requestModelDataUpdate();
                Component.modelChanged(self.getBlockPos());
            }
        }
    }
}

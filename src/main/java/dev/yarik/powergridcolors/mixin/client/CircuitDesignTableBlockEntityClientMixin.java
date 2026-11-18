package dev.yarik.powergridcolors.mixin.client;

import dev.yarik.powergridcolors.client.LocalColorCache;
import dev.yarik.powergridcolors.network.ServerPresence;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.patryk3211.powergrid.circuits.editor.CircuitDesignTableBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client-only mixin on CircuitDesignTableBlockEntity to apply locally cached colors after
 * NBT deserialization when connected to a server without {@code powergrid_colors}.
 */
@Mixin(CircuitDesignTableBlockEntity.class)
@SuppressWarnings("all")
public abstract class CircuitDesignTableBlockEntityClientMixin {

    @Inject(method = "read", at = @At("RETURN"), remap = false)
    private void powergridColors$applyCachedColorsOnRead(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        CircuitDesignTableBlockEntity self = (CircuitDesignTableBlockEntity) (Object) this;
        if (self.getLevel() != null && self.getLevel().isClientSide && !ServerPresence.isModPresentOnServer()) {
            LocalColorCache.applyTo(self.getSchematic(), self.getLevel(), self.getBlockPos());
        }
    }
}

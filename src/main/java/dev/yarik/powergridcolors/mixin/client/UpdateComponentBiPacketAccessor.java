package dev.yarik.powergridcolors.mixin.client;

import net.minecraft.resources.ResourceLocation;
import org.patryk3211.powergrid.network.packets.UpdateComponentBiPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(UpdateComponentBiPacket.class)
public interface UpdateComponentBiPacketAccessor {
    @Accessor(value = "propertyId", remap = false)
    ResourceLocation powergridColors$getPropertyId();
}

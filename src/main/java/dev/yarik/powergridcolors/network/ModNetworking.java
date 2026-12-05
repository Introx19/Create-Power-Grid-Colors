package dev.yarik.powergridcolors.network;

import dev.yarik.powergridcolors.PowergridColors;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers optional Fabric networking channels for server-presence detection.
 */
public final class ModNetworking {
    public static final ResourceLocation PING_ID = new ResourceLocation(PowergridColors.MOD_ID, "presence_ping");
    public static final ResourceLocation PONG_ID = new ResourceLocation(PowergridColors.MOD_ID, "presence_pong");

    private ModNetworking() {}

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(PING_ID, (server, player, handler, buf, responseSender) ->
                responseSender.sendPacket(PONG_ID, PacketByteBufs.empty())
        );
    }
}

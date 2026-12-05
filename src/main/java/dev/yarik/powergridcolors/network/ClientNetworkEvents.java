package dev.yarik.powergridcolors.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;

/**
 * Client-only network lifecycle handlers for updating {@link ServerPresence} on Fabric.
 */
public final class ClientNetworkEvents {
    private ClientNetworkEvents() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.PONG_ID, (client, handler, buf, responseSender) ->
                client.execute(() -> ServerPresence.setModPresentOnServer(true))
        );

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            ServerPresence.reset();
            if (client.isLocalServer()) {
                ServerPresence.setModPresentOnServer(true);
                return;
            }
            if (ClientPlayNetworking.canSend(ModNetworking.PING_ID)) {
                ServerPresence.setModPresentOnServer(true);
                ClientPlayNetworking.send(ModNetworking.PING_ID, PacketByteBufs.empty());
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ServerPresence.reset());
    }
}

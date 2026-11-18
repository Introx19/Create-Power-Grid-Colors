package dev.yarik.powergridcolors.network;

import dev.yarik.powergridcolors.PowergridColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Client-only network lifecycle handlers for updating {@link ServerPresence}.
 */
@EventBusSubscriber(modid = PowergridColors.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ClientNetworkEvents {
    private ClientNetworkEvents() {}

    @SubscribeEvent
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        ServerPresence.reset();

        Minecraft mc = Minecraft.getInstance();
        if (mc.isLocalServer()) {
            ServerPresence.setModPresentOnServer(true);
            return;
        }

        ClientPacketListener listener = mc.getConnection();
        if (listener == null && event.getPlayer() != null) {
            listener = event.getPlayer().connection;
        }
        if (listener != null && listener.hasChannel(PresencePingC2SPayload.TYPE)) {
            ServerPresence.setModPresentOnServer(true);
            PacketDistributor.sendToServer(PresencePingC2SPayload.INSTANCE);
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ServerPresence.reset();
    }
}

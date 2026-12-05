package dev.yarik.powergridcolors.network;

import dev.yarik.powergridcolors.PowergridColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client-only network lifecycle handlers for updating {@link ServerPresence}.
 */
@Mod.EventBusSubscriber(modid = PowergridColors.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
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
        if (listener != null && ModNetworking.CHANNEL.isRemotePresent(listener.getConnection())) {
            ServerPresence.setModPresentOnServer(true);
            ModNetworking.CHANNEL.sendToServer(new PresencePingPacket());
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ServerPresence.reset();
    }
}

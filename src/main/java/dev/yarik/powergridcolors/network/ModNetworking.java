package dev.yarik.powergridcolors.network;

import dev.yarik.powergridcolors.PowergridColors;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Registers optional network payloads for server-presence detection.
 * <p>
 * Payloads are marked {@link PayloadRegistrar#optional()} so clients can connect to servers
 * without {@code powergrid_colors} installed (and vice versa) without being disconnected.
 */
@EventBusSubscriber(modid = PowergridColors.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class ModNetworking {
    private static final String PROTOCOL_VERSION = "1";

    private ModNetworking() {}

    @SubscribeEvent
    public static void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION).optional();
        registrar.playToServer(
                PresencePingC2SPayload.TYPE,
                PresencePingC2SPayload.STREAM_CODEC,
                PresencePingC2SPayload::handle
        );
        registrar.playToClient(
                PresencePongS2CPayload.TYPE,
                PresencePongS2CPayload.STREAM_CODEC,
                PresencePongS2CPayload::handle
        );
    }
}

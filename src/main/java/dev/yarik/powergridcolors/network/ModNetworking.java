package dev.yarik.powergridcolors.network;

import dev.yarik.powergridcolors.PowergridColors;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

/**
 * Registers an optional Forge {@link SimpleChannel} for server-presence detection.
 * Both client and server accept missing channels so clients can join servers without
 * {@code powergrid_colors} installed (and vice versa).
 */
public final class ModNetworking {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(PowergridColors.MOD_ID, "presence"),
            () -> PROTOCOL_VERSION,
            v -> true,
            v -> true
    );

    private static boolean registered = false;

    private ModNetworking() {}

    public static void register() {
        if (registered) return;
        registered = true;
        int id = 0;
        CHANNEL.registerMessage(
                id++,
                PresencePingPacket.class,
                PresencePingPacket::encode,
                PresencePingPacket::decode,
                PresencePingPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
        CHANNEL.registerMessage(
                id,
                PresencePongPacket.class,
                PresencePongPacket::encode,
                PresencePongPacket::decode,
                PresencePongPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
    }
}

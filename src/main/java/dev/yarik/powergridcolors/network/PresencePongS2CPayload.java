package dev.yarik.powergridcolors.network;

import dev.yarik.powergridcolors.PowergridColors;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server-to-client handshake acknowledgement confirming the server has {@code powergrid_colors} installed.
 */
public record PresencePongS2CPayload() implements CustomPacketPayload {
    public static final PresencePongS2CPayload INSTANCE = new PresencePongS2CPayload();

    public static final CustomPacketPayload.Type<PresencePongS2CPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(PowergridColors.MOD_ID, "presence_pong"));

    public static final StreamCodec<ByteBuf, PresencePongS2CPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PresencePongS2CPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ServerPresence.setModPresentOnServer(true));
    }
}

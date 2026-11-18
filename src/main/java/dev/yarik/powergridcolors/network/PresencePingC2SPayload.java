package dev.yarik.powergridcolors.network;

import dev.yarik.powergridcolors.PowergridColors;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server handshake ping sent on login when the server advertises the optional channel.
 */
public record PresencePingC2SPayload() implements CustomPacketPayload {
    public static final PresencePingC2SPayload INSTANCE = new PresencePingC2SPayload();

    public static final CustomPacketPayload.Type<PresencePingC2SPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(PowergridColors.MOD_ID, "presence_ping"));

    public static final StreamCodec<ByteBuf, PresencePingC2SPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PresencePingC2SPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> context.reply(PresencePongS2CPayload.INSTANCE));
    }
}

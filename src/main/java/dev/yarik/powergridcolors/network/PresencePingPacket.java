package dev.yarik.powergridcolors.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public final class PresencePingPacket {
    public PresencePingPacket() {}

    public static void encode(PresencePingPacket msg, FriendlyByteBuf buf) {}

    public static PresencePingPacket decode(FriendlyByteBuf buf) {
        return new PresencePingPacket();
    }

    public static void handle(PresencePingPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) {
                ModNetworking.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new PresencePongPacket());
            }
        });
        ctx.setPacketHandled(true);
    }
}

package dev.yarik.powergridcolors.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class PresencePongPacket {
    public PresencePongPacket() {}

    public static void encode(PresencePongPacket msg, FriendlyByteBuf buf) {}

    public static PresencePongPacket decode(FriendlyByteBuf buf) {
        return new PresencePongPacket();
    }

    public static void handle(PresencePongPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> ServerPresence.setModPresentOnServer(true));
        ctx.setPacketHandled(true);
    }
}

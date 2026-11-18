package dev.yarik.powergridcolors.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;

public final class ClientLookup {
    private ClientLookup() {}

    public static HolderLookup.Provider getClientRegistryAccess() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            return mc.level.registryAccess();
        }
        if (mc.getConnection() != null) {
            return mc.getConnection().registryAccess();
        }
        return null;
    }
}

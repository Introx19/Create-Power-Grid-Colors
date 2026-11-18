package dev.yarik.powergridcolors;

import dev.yarik.powergridcolors.client.ClientLookup;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

public final class RegistryAccessHelper {
    private RegistryAccessHelper() {}

    public static HolderLookup.Provider findRegistryAccess(@Nullable Level level) {
        if (level != null) {
            return level.registryAccess();
        }
        try {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                return server.registryAccess();
            }
        } catch (Throwable ignored) {
        }

        if (FMLEnvironment.dist.isClient()) {
            try {
                HolderLookup.Provider clientLookup = ClientLookup.getClientRegistryAccess();
                if (clientLookup != null) {
                    return clientLookup;
                }
            } catch (Throwable ignored) {
            }
        }

        try {
            return RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        } catch (Throwable ignored) {
        }

        return RegistryAccess.EMPTY;
    }
}

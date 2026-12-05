package dev.yarik.powergridcolors.client;

import dev.yarik.powergridcolors.network.ClientNetworkEvents;
import net.fabricmc.api.ClientModInitializer;

public class PowergridColorsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientNetworkEvents.register();
    }
}

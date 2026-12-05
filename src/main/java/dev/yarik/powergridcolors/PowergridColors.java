package dev.yarik.powergridcolors;

import com.mojang.logging.LogUtils;
import dev.yarik.powergridcolors.network.ModNetworking;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;

public class PowergridColors implements ModInitializer {
    public static final String MOD_ID = "powergrid_colors";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        ModNetworking.registerServer();
        LOGGER.info("[PowerGrid Colors] Loaded: per-component outline and terminal colours.");
    }
}

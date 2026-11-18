package dev.yarik.powergridcolors;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(PowergridColors.MOD_ID)
public class PowergridColors {
    public static final String MOD_ID = "powergrid_colors";
    public static final Logger LOGGER = LogUtils.getLogger();

    public PowergridColors() {
        LOGGER.info("[PowerGrid Colors] Loaded: per-component outline and terminal colours.");
    }
}

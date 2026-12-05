package dev.yarik.powergridcolors;

import com.mojang.logging.LogUtils;
import dev.yarik.powergridcolors.network.ModNetworking;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(PowergridColors.MOD_ID)
public class PowergridColors {
    public static final String MOD_ID = "powergrid_colors";
    public static final Logger LOGGER = LogUtils.getLogger();

    public PowergridColors() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onCommonSetup);
        LOGGER.info("[PowerGrid Colors] Loaded: per-component outline and terminal colours.");
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetworking::register);
    }
}

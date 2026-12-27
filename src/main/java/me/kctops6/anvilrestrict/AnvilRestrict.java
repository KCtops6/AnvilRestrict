package me.kctops6.anvilrestrict;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * Main entry point for Anvil Restrict.
 */
@Mod(AnvilRestrict.MODID)
public class AnvilRestrict {

    public static final String MODID = "anvil_restrict";

    private static final Logger LOGGER =
            LogUtils.getLogger();

    public AnvilRestrict() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        MinecraftForge.EVENT_BUS.register(new AnvilEventHandler());
        LOGGER.info("Anvil Restrict initialized.");
    }
}
package me.kctops6.anvilrestrict;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * The entry point for the Anvil Restrict mod.
 * This mod provides a configurable way to prevent specific enchantments
 * from being applied to items within an anvil.
 */
@Mod(AnvilRestrict.MODID)
public class AnvilRestrict {

    /**
     * The unique identifier for this mod.
     * Must match the modId defined in the mods.toml and gradle.properties.
     */
    public static final String MODID = "anvil_restrict";

    /**
     * Standard SLF4J logger for printing mod status and debug information.
     */
    private static final Logger LOGGER = LogUtils.getLogger();

    /**
     * Constructor for the mod class.
     * Handles the registration of the common configuration and the
     * event handler responsible for anvil slot monitoring.
     */
    public AnvilRestrict() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        // Manually register the AnvilEventHandler to the Forge Event Bus.
        // This is done manually here to ensure the tick-based logic is
        // correctly attached to the game engine.
        MinecraftForge.EVENT_BUS.register(new AnvilEventHandler());
        LOGGER.info("Anvil Restrict initialized with MODID: " + MODID);
    }
}
package me.kctops6.anvilrestrict;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(AnvilRestrict.MODID)
public class AnvilRestrict {
    public static final String MODID = "anvil_restrict";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AnvilRestrict(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        NeoForge.EVENT_BUS.register(new AnvilEventHandler());
        LOGGER.info("Anvil Restrict initialized.");
    }
}

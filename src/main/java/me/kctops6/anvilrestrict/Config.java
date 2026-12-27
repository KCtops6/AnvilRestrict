package me.kctops6.anvilrestrict;

import net.minecraftforge.common.ForgeConfigSpec;
import java.util.List;

/**
 * Configuration class for the Anvil Restrict mod.
 * Defines the banned enchantments list and handles its registration with Forge.
 */
public class Config {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    /**
     * A list of enchantment registry strings (e.g., ["minecraft:mending"])
     * that are prohibited from being used in the anvil.
     */
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BANNED_ENCHANTMENTS;

    static {
        BUILDER.push("General Settings");
        BANNED_ENCHANTMENTS = BUILDER
                .comment("List of enchantment IDs to block in the anvil (e.g., 'minecraft:mending') in an list separated by commas.")
                .translation("anvil_restrict.config.bannedEnchantments")
                .defineList("bannedEnchantments",
                        List.of("minecraft:mending"),
                        obj -> obj instanceof String);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}
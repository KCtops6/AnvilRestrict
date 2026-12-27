package me.kctops6.anvilrestrict;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Common configuration for Anvil Restrict.
 */
public final class Config {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final ForgeConfigSpec.Builder BUILDER =
            new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec SPEC;

    /**
     * Require an explicit namespace and valid resource path.
     * Examples:
     * minecraft:mending
     * examplemod:custom_enchantment
     */
    private static final Pattern ENCHANTMENT_ID_PATTERN =
            Pattern.compile("[a-z0-9_.-]+:[a-z0-9/._-]+");

    public static final ForgeConfigSpec.ConfigValue<
            List<? extends String>> BANNED_ENCHANTMENTS;

    public static final ForgeConfigSpec.EnumValue<
            RestrictionMode> RESTRICTION_MODE;

    public static final ForgeConfigSpec.BooleanValue
            WARN_UNKNOWN_ENCHANTMENTS;

    static {
        BUILDER.push("General Settings");

        BANNED_ENCHANTMENTS = BUILDER
                .comment(
                        "Enchantment registry IDs restricted by the anvil.",
                        "Use fully qualified IDs, such as minecraft:mending.",
                        "Vanilla and modded enchantments are supported.",
                        "An empty list disables enchantment restrictions."
                )
                .translation(
                        "anvil_restrict.config.bannedEnchantments"
                )
                .defineListAllowEmpty(
                        "bannedEnchantments",
                        List.of("minecraft:mending"),
                        Config::isValidEnchantmentId
                );

        RESTRICTION_MODE = BUILDER
                .comment(
                        "Determines when an anvil operation is blocked.",
                        "SACRIFICE: Block if the right input contains a banned enchantment.",
                        "APPLICATION: Block newly applied banned enchantments.",
                        "APPLICATION_AND_UPGRADE: Also block upgrades to banned enchantments."
                )
                .translation(
                        "anvil_restrict.config.restrictionMode"
                )
                .defineEnum(
                        "restrictionMode",
                        RestrictionMode.APPLICATION_AND_UPGRADE
                );

        WARN_UNKNOWN_ENCHANTMENTS = BUILDER
                .comment(
                        "Log a warning when a configured enchantment",
                        "does not exist in the enchantment registry."
                )
                .define(
                        "warnUnknownEnchantments",
                        true
                );

        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    private Config() {
        // Configuration utility class.
    }

    /**
     * Validate the format of a configured enchantment ID.
     *
     * Registry existence is checked separately after
     * the server has started.
     */
    private static boolean isValidEnchantmentId(Object value) {
        return value instanceof String id
                && ENCHANTMENT_ID_PATTERN.matcher(id).matches()
                && ResourceLocation.tryParse(id) != null;
    }

    /**
     * Check whether a registered enchantment is restricted.
     */
    public static boolean isBanned(ResourceLocation enchantmentId) {
        return enchantmentId != null && BANNED_ENCHANTMENTS.get().contains(enchantmentId.toString());
    }

    /**
     * Report configured IDs that are not present in the
     * registry. This does not remove or rewrite those IDs.
     */
    public static void warnUnknownEnchantments() {
        if (!WARN_UNKNOWN_ENCHANTMENTS.get()) return;

        for (String id : BANNED_ENCHANTMENTS.get()) {
            ResourceLocation key = ResourceLocation.tryParse(id);

            if (key == null || !ForgeRegistries.ENCHANTMENTS.containsKey(key)) {
                LOGGER.warn(
                        "Anvil Restrict: Unknown enchantment ID '{}'. "
                                + "Check the configuration and installed mods.",
                        id
                );
            }
        }
    }
}
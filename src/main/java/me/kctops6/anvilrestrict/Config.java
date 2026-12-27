package me.kctops6.anvilrestrict;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;
import java.util.regex.Pattern;

public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final Pattern ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9/._-]+");

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BANNED_ENCHANTMENTS;
    public static final ModConfigSpec.EnumValue<RestrictionMode> RESTRICTION_MODE;
    public static final ModConfigSpec.BooleanValue WARN_UNKNOWN_ENCHANTMENTS;

    static {
        BUILDER.push("General Settings");
        BANNED_ENCHANTMENTS = BUILDER
                .comment("Fully qualified enchantment IDs to restrict. An empty list disables restrictions.")
                .translation("anvil_restrict.config.bannedEnchantments")
                .defineListAllowEmpty("bannedEnchantments", List.of("minecraft:mending"),
                        Config::isValidEnchantmentId);
        RESTRICTION_MODE = BUILDER
                .comment("SACRIFICE: Block if the right input contains a banned enchantment.",
                        "APPLICATION: Block newly applied banned enchantments.",
                        "APPLICATION_AND_UPGRADE: Also block upgrades to banned enchantments.")
                .translation("anvil_restrict.config.restrictionMode")
                .defineEnum("restrictionMode", RestrictionMode.APPLICATION_AND_UPGRADE);
        WARN_UNKNOWN_ENCHANTMENTS = BUILDER
                .comment("Warn when configured enchantment IDs are absent from the registry.")
                .define("warnUnknownEnchantments", true);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private Config() {}

    private static boolean isValidEnchantmentId(Object value) {
        return value instanceof String id && ID.matcher(id).matches()
                && ResourceLocation.tryParse(id) != null;
    }

    public static boolean isBanned(ResourceLocation id) {
        return id != null && BANNED_ENCHANTMENTS.get().contains(id.toString());
    }

    public static void warnUnknownEnchantments(Registry<Enchantment> registry) {
        if (!WARN_UNKNOWN_ENCHANTMENTS.get()) return;
        for (String id : BANNED_ENCHANTMENTS.get()) {
            ResourceLocation key = ResourceLocation.tryParse(id);
            if (key == null || !registry.containsKey(key)) {
                AnvilRestrict.LOGGER.warn("Anvil Restrict: Unknown enchantment ID '{}'. Check the configuration and installed mods.", id);
            }
        }
    }
}

package me.kctops6.anvilrestrict;

/**
 * Determines how restricted enchantments are handled
 * when an anvil operation is attempted.
 */
public enum RestrictionMode {

    /**
     * Blocks an operation whenever the right input
     * contains a restricted enchantment.
     * This preserves the original mod behavior.
     */
    SACRIFICE,

    /**
     * Blocks an operation when it would introduce
     * a restricted enchantment that the left item
     * does not already possess.
     * Upgrading an existing restricted enchantment
     * remains permitted.
     */
    APPLICATION,

    /**
     * Blocks an operation when it would introduce
     * or increase the level of a restricted enchantment.
     * Existing restricted enchantments may remain
     * on items during other anvil operations.
     */
    APPLICATION_AND_UPGRADE
}
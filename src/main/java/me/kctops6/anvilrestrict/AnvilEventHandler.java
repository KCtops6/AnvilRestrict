package me.kctops6.anvilrestrict;

import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

public class AnvilEventHandler {

    /**
     * Validate configured enchantment IDs once the server
     * has started and the enchantment registry is available.
     */
    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        Config.warnUnknownEnchantments();
    }

    /**
     * Evaluate restrictions whenever an anvil's inputs
     * or requested name change.
     *
     * Canceling this event prevents vanilla from
     * generating an output for the operation.
     */
    @SubscribeEvent
    public void onAnvilUpdate(AnvilUpdateEvent event) {
        if (event.getPlayer().level().isClientSide()) return;
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (left.isEmpty() || right.isEmpty()) return;
        if (Config.BANNED_ENCHANTMENTS.get().isEmpty()) return;
        RestrictionMode mode = Config.RESTRICTION_MODE.get();
        Map<Enchantment, Integer> incoming = EnchantmentHelper.getEnchantments(right);
        if (incoming.isEmpty()) return;
        if (mode == RestrictionMode.SACRIFICE) {
            if (containsBannedEnchantment(incoming)) event.setCanceled(true);
            return;
        }
        if (wouldApplyRestrictedEnchantment(event, incoming, mode)) event.setCanceled(true);
    }

    /**
     * Determine whether any enchantment on the right
     * input is restricted.
     */
    private boolean containsBannedEnchantment(Map<Enchantment, Integer> enchantments) {
        for (Enchantment enchantment : enchantments.keySet()) {
            if (isBanned(enchantment)) return true;
        }
        return false;
    }

    /**
     * Predict the enchantment changes that vanilla would
     * attempt to make to the left input.
     * This method does not create an anvil result or
     * modify either input stack.
     */
    private boolean wouldApplyRestrictedEnchantment(AnvilUpdateEvent event, Map<Enchantment, Integer> incoming, RestrictionMode mode) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        boolean enchantedBook = right.is(Items.ENCHANTED_BOOK) && !EnchantedBookItem.getEnchantments(right).isEmpty();
        if (!enchantedBook && !left.is(right.getItem())) return false;
        Map<Enchantment, Integer> existing = EnchantmentHelper.getEnchantments(left);
        Map<Enchantment, Integer> merged = new HashMap<>(existing);
        for (Map.Entry<Enchantment, Integer> entry : incoming.entrySet()) {
            Enchantment enchantment = entry.getKey();
            int currentLevel = merged.getOrDefault(enchantment, 0);
            int incomingLevel = entry.getValue();
            int proposedLevel = currentLevel == incomingLevel ? incomingLevel + 1 : Math.max(currentLevel, incomingLevel);
            boolean canApply = enchantment.canEnchant(left) || event.getPlayer().getAbilities().instabuild || left.is(Items.ENCHANTED_BOOK);
            for (Enchantment other : merged.keySet()) {
                if (other != enchantment && !enchantment.isCompatibleWith(other)) {
                    canApply = false;
                    break;
                }
            }
            if (!canApply) continue;
            proposedLevel = Math.min(proposedLevel, enchantment.getMaxLevel());
            int originalLevel = existing.getOrDefault(enchantment, 0);
            if (isBanned(enchantment)) {
                boolean newlyApplied = originalLevel == 0 && proposedLevel > 0;
                boolean upgraded = originalLevel > 0 && proposedLevel > originalLevel;
                if (newlyApplied) return true;
                if (mode == RestrictionMode.APPLICATION_AND_UPGRADE && upgraded) return true;
            }
            merged.put(enchantment, proposedLevel);
        }
        return false;
    }

    /**
     * Resolve the enchantment's registry ID and check
     * it against the configured restriction list.
     */
    private boolean isBanned(Enchantment enchantment) {
        return Config.isBanned(ForgeRegistries.ENCHANTMENTS.getKey(enchantment));
    }
}
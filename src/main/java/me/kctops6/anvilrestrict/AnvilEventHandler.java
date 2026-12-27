package me.kctops6.anvilrestrict;

import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.Map;

/**
 * Handles anvil-related events to enforce enchantment restrictions.
 * This class uses a tick-based approach to ensure the output slot remains empty
 * if a banned enchantment is detected, bypassing vanilla re-calculation logic.
 */
public class AnvilEventHandler {

    /**
     * Fired every tick for every player.
     * If the player has an {@link AnvilMenu} open, it inspects the input slots.
     * @param event The player tick event provided by Forge.
     */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side.isServer() && event.phase == TickEvent.Phase.END) {
            if (event.player.containerMenu instanceof AnvilMenu anvil) {
                ItemStack rightSlot = anvil.getSlot(1).getItem();
                if (hasBannedEnchant(rightSlot)) {
                    anvil.getSlot(2).set(ItemStack.EMPTY);
                    anvil.broadcastChanges();
                }
            }
        }
    }

    /**
     * Checks if a given ItemStack contains any enchantments defined in the banned list.
     * Works for both standard enchanted items and Enchanted Books.
     * @param stack The ItemStack to inspect.
     * @return True if the stack contains at least one banned enchantment; false otherwise.
     */
    private boolean hasBannedEnchant(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(stack);
        for (Enchantment enchant : enchants.keySet()) {
            var key = ForgeRegistries.ENCHANTMENTS.getKey(enchant);
            if (key != null) {
                String name = key.toString();
                if (Config.BANNED_ENCHANTMENTS.get().contains(name)) {
                    return true;
                }
            }
        }
        return false;
    }
}
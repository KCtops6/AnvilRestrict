package me.kctops6.anvilrestrict;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.HashMap;
import java.util.Map;

public class AnvilEventHandler {
    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        Config.warnUnknownEnchantments(event.getServer().registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT));
    }

    @SubscribeEvent
    public void onAnvilUpdate(AnvilUpdateEvent event) {
        if (event.getPlayer().level().isClientSide()) return;
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (left.isEmpty() || right.isEmpty() || Config.BANNED_ENCHANTMENTS.get().isEmpty()) return;

        ItemEnchantments incoming = enchantments(right);
        if (incoming.isEmpty()) return;
        RestrictionMode mode = Config.RESTRICTION_MODE.get();

        if (mode == RestrictionMode.SACRIFICE) {
            for (Holder<Enchantment> enchantment : incoming.keySet()) {
                if (isBanned(enchantment)) {
                    event.setCanceled(true);
                    return;
                }
            }
            return;
        }

        if (wouldApplyRestrictedEnchantment(event, incoming, mode)) {
            event.setCanceled(true);
        }
    }

    // Books store enchantments in a different data component from equipment.
    private static ItemEnchantments enchantments(ItemStack stack) {
        return stack.getOrDefault(stack.is(Items.ENCHANTED_BOOK)
                ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS,
                ItemEnchantments.EMPTY);
    }

    private static boolean isBanned(Holder<Enchantment> enchantment) {
        return enchantment.unwrapKey().map(key -> Config.isBanned(key.location())).orElse(false);
    }

    // Predict the enchantment merge without changing either input.
    private boolean wouldApplyRestrictedEnchantment(AnvilUpdateEvent event,
            ItemEnchantments incoming, RestrictionMode mode) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        boolean book = right.is(Items.ENCHANTED_BOOK) && !incoming.isEmpty();
        if (!book && !left.is(right.getItem())) return false;

        ItemEnchantments existing = enchantments(left);
        Map<Holder<Enchantment>, Integer> merged = new HashMap<>();
        for (var entry : existing.entrySet()) {
            merged.put(entry.getKey(), entry.getIntValue());
        }

        for (var entry : incoming.entrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            Enchantment enchantment = holder.value();
            int current = merged.getOrDefault(holder, 0);
            int incomingLevel = entry.getIntValue();
            int proposed = current == incomingLevel ? incomingLevel + 1 : Math.max(current, incomingLevel);

            boolean canApply = enchantment.canEnchant(left)
                    || event.getPlayer().getAbilities().instabuild
                    || left.is(Items.ENCHANTED_BOOK);
            for (Holder<Enchantment> other : merged.keySet()) {
                if (!other.equals(holder) && !Enchantment.areCompatible(holder, other)) {
                    canApply = false;
                    break;
                }
            }
            if (!canApply) continue;

            proposed = Math.min(proposed, enchantment.getMaxLevel());
            int original = existing.getLevel(holder);
            if (isBanned(holder)) {
                if (original == 0 && proposed > 0) return true;
                if (mode == RestrictionMode.APPLICATION_AND_UPGRADE && original > 0 && proposed > original) return true;
            }
            merged.put(holder, proposed);
        }
        return false;
    }
}

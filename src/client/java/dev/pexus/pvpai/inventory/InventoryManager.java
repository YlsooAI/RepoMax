package dev.pexus.pvpai.inventory;

import dev.pexus.pvpai.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Manages weapon selection for the basic sword-PvP controller.
 *
 * <p>The first version searches only the player's hotbar and selects the
 * strongest available vanilla sword. Moving items from the main inventory
 * into the hotbar is intentionally left for a later version.</p>
 */
public final class InventoryManager {

    /**
     * Relative scores for vanilla swords.
     *
     * <p>An identity map is appropriate because vanilla item instances are
     * registered as shared singleton objects.</p>
     */
    private static final Map<Item, Integer> SWORD_SCORES =
            new IdentityHashMap<>();

    static {
        SWORD_SCORES.put(Items.GOLDEN_SWORD, 1);
        SWORD_SCORES.put(Items.WOODEN_SWORD, 2);
        SWORD_SCORES.put(Items.STONE_SWORD, 3);
        SWORD_SCORES.put(Items.IRON_SWORD, 4);
        SWORD_SCORES.put(Items.DIAMOND_SWORD, 5);
        SWORD_SCORES.put(Items.NETHERITE_SWORD, 6);
    }

    private final ModConfig config;

    /**
     * Creates the inventory manager.
     *
     * @param config mod configuration
     */
    public InventoryManager(ModConfig config) {
        this.config = config;
    }

    /**
     * Selects the strongest sword currently available in the hotbar.
     *
     * @param client active Minecraft client
     * @return selected slot, or {@code -1} when no sword was found
     */
    public int selectBestSword(MinecraftClient client) {
        if (!config.combat.autoSelectSword
                || client.player == null) {
            return -1;
        }

        PlayerInventory inventory =
                client.player.getInventory();

        int bestSlot = -1;
        int bestScore = -1;

        for (int slot = 0;
             slot < PlayerInventory.getHotbarSize();
             slot++) {

            ItemStack stack = inventory.getStack(slot);
            int score = getSwordScore(stack);

            if (score <= bestScore) {
                continue;
            }

            bestScore = score;
            bestSlot = slot;
        }

        if (bestSlot >= 0
                && inventory.getSelectedSlot() != bestSlot) {
            inventory.setSelectedSlot(bestSlot);
        }

        return bestSlot;
    }

    /**
     * Checks whether the selected hotbar item is a recognized sword.
     *
     * @param client active Minecraft client
     * @return {@code true} when a vanilla sword is selected
     */
    public boolean isHoldingSword(MinecraftClient client) {
        if (client.player == null) {
            return false;
        }

        ItemStack selectedStack = client.player
                .getInventory()
                .getSelectedStack();

        return getSwordScore(selectedStack) >= 0;
    }

    /**
     * Returns the relative strength score for a sword.
     *
     * @param stack item stack to inspect
     * @return sword score, or {@code -1} for a non-sword item
     */
    private int getSwordScore(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return -1;
        }

        return SWORD_SCORES.getOrDefault(
                stack.getItem(),
                -1
        );
    }
}
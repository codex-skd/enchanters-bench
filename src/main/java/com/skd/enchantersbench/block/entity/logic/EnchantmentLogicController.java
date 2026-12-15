package com.skd.enchantersbench.block.entity.logic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.skd.enchantersbench.Blacklist;
import com.skd.enchantersbench.EnchantmentLogic;
import com.skd.enchantersbench.inventory.EnchantItemStackHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

/**
 * Holds the state of the advanced enchanting table for a single open GUI. This is the port of the original
 * EnchantmentLogicController class.
 */
public class EnchantmentLogicController {

    private final Player player;
    private final Level level;
    private final BlockPos pos;
    private final EnchantItemStackHandler inventory;

    private ItemStack inputStack = ItemStack.EMPTY;

    // All valid enchantments for the current item.
    private List<Enchantment> validEnchantments = new ArrayList<>();

    // The original enchantment map.
    private Map<Enchantment, Integer> initialEnchantments = new HashMap<>();

    // The new enchantments that will go on the item.
    private Map<Enchantment, Integer> itemEnchantments = new HashMap<>();

    private float enchantmentPower;
    private int cost;

    public EnchantmentLogicController(Player player, Level level, BlockPos pos, EnchantItemStackHandler inventory) {

        this.player = player;
        this.level = level;
        this.pos = pos;
        this.inventory = inventory;

        this.onItemUpdated();
    }

    public void onItemUpdated() {

        this.inputStack = this.inventory.getEnchantingStack();

        this.initialEnchantments = readEnchantments(this.inputStack);
        this.itemEnchantments = new HashMap<>(this.initialEnchantments);
        this.validEnchantments = EnchantmentLogic.getValidEnchantments(this.inputStack, this.level, this.pos);
        this.calculateState();
    }

    /**
     * Reads the enchantments of a stack. Enchanted books store them in a separate tag, which is handled by the
     * vanilla helper.
     */
    private static Map<Enchantment, Integer> readEnchantments(ItemStack stack) {

        final Map<Enchantment, Integer> enchantments = new HashMap<>();

        if (!stack.isEmpty()) {

            for (Map.Entry<Enchantment, Integer> entry : EnchantmentHelper.getEnchantments(stack).entrySet()) {

                enchantments.put(entry.getKey(), entry.getValue());
            }
        }

        return enchantments;
    }

    public void calculateState() {

        this.enchantmentPower = EnchantmentLogic.getEnchantingPower(this.level, this.pos);
        this.cost = 0;

        // Calculate cost of new enchantments
        for (Map.Entry<Enchantment, Integer> entry : this.itemEnchantments.entrySet()) {

            final int original = this.initialEnchantments.getOrDefault(entry.getKey(), 0);
            final int newLevels = entry.getValue() - original;

            // If you want to enable giving exp back to the player, this check can be modified.
            if (newLevels > 0) {

                this.cost += EnchantmentLogic.calculateNewEnchCost(entry.getKey(), newLevels);
            }
        }

        // Calculate cost of removed curses
        for (Map.Entry<Enchantment, Integer> existingEnch : this.initialEnchantments.entrySet()) {

            if (existingEnch.getKey().isCurse() && existingEnch.getValue() > 0) {

                final int currentCurseLevel = this.itemEnchantments.getOrDefault(existingEnch.getKey(), 0);

                if (currentCurseLevel < existingEnch.getValue()) {

                    this.cost += EnchantmentLogic.calculateNewEnchCost(existingEnch.getKey(), existingEnch.getValue() - currentCurseLevel);
                }
            }
        }

        // Apply bookshelf discount
        if (this.enchantmentPower > 0) {

            this.cost -= this.cost * this.enchantmentPower / 100F;
        }
    }

    public int getCurrentLevel(Enchantment enchant) {

        return this.itemEnchantments.getOrDefault(enchant, 0);
    }

    /**
     * Updates the level of an enchantment on the item which is being enchanted.
     */
    public void updateEnchantment(Enchantment enchantment, int level) {

        // If the level is set to below 1, remove it from the item.
        if (level < 1) {

            this.itemEnchantments.remove(enchantment);
        }

        // If the enchantment is valid for the item, update it.
        else if (this.validEnchantments.contains(enchantment)) {

            this.itemEnchantments.put(enchantment, level);
        }

        this.calculateState();
    }

    public boolean isValidEnchantment(Enchantment enchantment) {

        return this.validEnchantments.contains(enchantment);
    }

    public List<Enchantment> getValidEnchantments() {

        return this.validEnchantments;
    }

    public Map<Enchantment, Integer> getInitialEnchantments() {

        return this.initialEnchantments;
    }

    public Map<Enchantment, Integer> getCurrentEnchantments() {

        return this.itemEnchantments;
    }

    /**
     * Applies the selected enchantments to the item.
     */
    public void enchantItem() {

        // If the player doesn't have enough exp, ignore them.
        if (!this.player.isCreative() && EnchantmentLogic.getExperience(this.player) < this.cost) {

            return;
        }

        // Only creative players get charged
        if (!this.player.isCreative() && this.cost > 0) {

            EnchantmentLogic.removeExperience(this.player, this.cost);
        }

        // Clear the stored enchantments of enchanted books, since the vanilla helper appends to them.
        if (this.inputStack.is(Items.ENCHANTED_BOOK)) {

            this.inputStack.getOrCreateTag().remove("StoredEnchantments");
        }

        // Replace all existing enchantments with the selected ones.
        final Map<Enchantment, Integer> enchantments = new HashMap<>();

        for (Map.Entry<Enchantment, Integer> entry : this.itemEnchantments.entrySet()) {

            if (entry.getValue() > 0) {

                enchantments.put(entry.getKey(), entry.getValue());
            }
        }

        EnchantmentHelper.setEnchantments(enchantments, this.inputStack);

        // Update the logic.
        this.onItemUpdated();
    }

    public int getCost() {

        return this.cost;
    }

    public float getEnchantmentPower() {

        return Math.min(this.enchantmentPower, 30F);
    }

    public EnchantItemStackHandler getInventory() {

        return this.inventory;
    }

    public BlockPos getPos() {

        return this.pos;
    }

    public Level getWorld() {

        return this.level;
    }

    public Player getPlayer() {

        return this.player;
    }

    /**
     * Checks if the enchantment is blacklisted. Used by the GUI to hide unavailable entries.
     */
    public boolean isBlacklisted(Enchantment enchantment) {

        return Blacklist.isEnchantmentBlacklisted(EnchantmentLogic.enchantmentKey(enchantment));
    }
}

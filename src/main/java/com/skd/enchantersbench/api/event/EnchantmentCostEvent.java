package com.skd.enchantersbench.api.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * This event is fired on the client and the server when the cost of an enchantment is calculated.
 */
public class EnchantmentCostEvent {

    @FunctionalInterface
    public interface Listener {

        void onEnchantmentCost(EnchantmentCostEvent event);
    }

    public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
            listeners -> event -> {

                for (Listener listener : listeners) {

                    listener.onEnchantmentCost(event);
                }
            });

    private final Enchantment enchantment;
    private final int level;
    private final int originalCost;
    private int cost;

    public EnchantmentCostEvent(int cost, Enchantment enchantment, int level) {

        this.cost = cost;
        this.originalCost = cost;
        this.enchantment = enchantment;
        this.level = level;
    }

    public Enchantment getEnchantment() {

        return this.enchantment;
    }

    public int getLevel() {

        return this.level;
    }

    public int getCost() {

        return this.cost;
    }

    public void setCost(int cost) {

        this.cost = cost;
    }

    public int getOriginalCost() {

        return this.originalCost;
    }
}

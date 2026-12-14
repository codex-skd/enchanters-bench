package com.skd.enchantersbench.api.event;

import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.event.MutableEvent;

/**
 * This event is fired on the client and the server when the cost of an enchantment is calculated.
 */
public class EnchantmentCostEvent extends MutableEvent {

    public static final EventBus<EnchantmentCostEvent> BUS = EventBus.create(EnchantmentCostEvent.class);

    private final Holder<Enchantment> enchantment;
    private final int level;
    private final int originalCost;
    private int cost;

    public EnchantmentCostEvent(int cost, Holder<Enchantment> enchantment, int level) {

        this.cost = cost;
        this.originalCost = cost;
        this.enchantment = enchantment;
        this.level = level;
    }

    public Holder<Enchantment> getEnchantment() {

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

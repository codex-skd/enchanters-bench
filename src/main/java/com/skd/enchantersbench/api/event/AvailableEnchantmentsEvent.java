package com.skd.enchantersbench.api.event;

import java.util.List;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * This event is fired on both the client and the server, and is used to determine which enchantments can be applied to
 * an item at the advanced table.
 */
public class AvailableEnchantmentsEvent {

    @FunctionalInterface
    public interface Listener {

        void onAvailableEnchantments(AvailableEnchantmentsEvent event);
    }

    public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
            listeners -> event -> {

                for (Listener listener : listeners) {

                    listener.onAvailableEnchantments(event);
                }
            });

    private final ItemStack stack;
    private List<Holder<Enchantment>> enchantments;

    public AvailableEnchantmentsEvent(ItemStack stack, List<Holder<Enchantment>> enchantments) {

        this.stack = stack;
        this.enchantments = enchantments;
    }

    public List<Holder<Enchantment>> getEnchantments() {

        return this.enchantments;
    }

    public void setEnchantments(List<Holder<Enchantment>> enchantments) {

        this.enchantments = enchantments;
    }

    public ItemStack getStack() {

        return this.stack;
    }
}

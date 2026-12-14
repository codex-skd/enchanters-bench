package com.skd.enchantersbench.inventory;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

/**
 * The slot which shows the item being enchanted by the advanced table.
 */
public class EnchantSlot extends ResourceHandlerSlot {

    public EnchantSlot(EnchantItemStackHandler handler, int index, int xPosition, int yPosition) {

        super(handler, handler::set, index, xPosition, yPosition);
    }

    @Override
    public int getMaxStackSize() {

        return 1;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {

        return 1;
    }
}

package com.skd.enchantersbench.inventory;

import com.skd.enchantersbench.EnchantmentLogic;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

/**
 * The single slot item handler used by the advanced enchanting table.
 */
public class EnchantItemStackHandler extends ItemStacksResourceHandler {

    private final BlockEntity table;

    private Runnable changeListener;

    public EnchantItemStackHandler(BlockEntity table) {

        super(1);

        this.table = table;
    }

    /**
     * Sets a listener which is called whenever the contents of the handler change.
     */
    public void setChangeListener(Runnable listener) {

        this.changeListener = listener;
    }

    /**
     * Gets the stack which is currently being enchanted.
     */
    public ItemStack getEnchantingStack() {

        return this.getStackInSlot(0);
    }

    public ItemStack getStackInSlot(int slot) {

        return this.stacks.get(slot);
    }

    public void setStackInSlot(int slot, ItemStack stack) {

        if (stack.isEmpty()) {

            this.set(slot, ItemResource.EMPTY, 0);
        }

        else {

            this.set(slot, ItemResource.of(stack), stack.getCount());
        }
    }

    public int getSlots() {

        return this.size();
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {

        return EnchantmentLogic.TEST_ENCHANTABILITY.test(resource.toStack());
    }

    @Override
    protected int getCapacity(int index, ItemResource resource) {

        return 1;
    }

    @Override
    protected void onContentsChanged(int index, ItemStack previousContents) {

        this.table.setChanged();

        if (this.changeListener != null) {

            this.changeListener.run();
        }
    }
}

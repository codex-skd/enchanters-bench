package com.skd.enchantersbench.inventory;

import com.skd.enchantersbench.EnchantmentLogic;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * The single slot container used by the advanced enchanting table.
 */
public class EnchantItemStackHandler extends SimpleContainer {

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

        return this.getItem(0);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {

        return EnchantmentLogic.TEST_ENCHANTABILITY.test(stack);
    }

    @Override
    public int getMaxStackSize() {

        return 1;
    }

    @Override
    public void setChanged() {

        super.setChanged();

        if (this.table != null) {

            this.table.setChanged();
        }

        if (this.changeListener != null) {

            this.changeListener.run();
        }
    }

    public int getSlots() {

        return this.getContainerSize();
    }

    public ItemStack getStackInSlot(int slot) {

        return this.getItem(slot);
    }

    public void setStackInSlot(int slot, ItemStack stack) {

        this.setItem(slot, stack);
    }

    public CompoundTag serializeNBT(HolderLookup.Provider registries) {

        final CompoundTag tag = new CompoundTag();
        tag.put("Inventory", this.createTag(registries));
        return tag;
    }

    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {

        this.fromTag(tag.getList("Inventory", Tag.TAG_COMPOUND), registries);
    }
}

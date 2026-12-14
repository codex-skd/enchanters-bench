package com.skd.enchantersbench.block.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.skd.enchantersbench.inventory.EnchantItemStackHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The block entity of the advanced enchanting table. Every player has their own slot inside the table, which is stored
 * in the block entity.
 */
public class AdvancedTableBlockEntity extends BookAnimationBlockEntity {

    private final Map<UUID, EnchantItemStackHandler> inventories = new HashMap<>();

    public AdvancedTableBlockEntity(BlockPos pos, BlockState state) {

        super(com.skd.enchantersbench.ModObjects.ADVANCED_TABLE_BLOCK_ENTITY, pos, state);
    }

    /**
     * Gets the inventory of the given player, creating it if needed.
     */
    public EnchantItemStackHandler getInventory(Player player) {

        final EnchantItemStackHandler inventory = this.inventories.computeIfAbsent(player.getUUID(), id -> new EnchantItemStackHandler(this));
        return inventory;
    }

    /**
     * Drops the contents of every player inventory into the world.
     */
    public void dropInventories() {

        if (!(this.level instanceof ServerLevel serverLevel)) {

            return;
        }

        final List<EnchantItemStackHandler> handlers = new ArrayList<>(this.inventories.values());

        for (EnchantItemStackHandler inventory : handlers) {

            for (int slot = 0; slot < inventory.getSlots(); slot++) {

                Containers.dropItemStack(serverLevel, this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ(), inventory.getStackInSlot(slot));
                inventory.setStackInSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
            }
        }

        this.inventories.clear();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {

        super.preRemoveSideEffects(pos, state);

        this.dropInventories();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {

        super.saveAdditional(output);

        final ValueOutput.ValueOutputList list = output.childrenList("InvList");

        for (Map.Entry<UUID, EnchantItemStackHandler> entry : this.inventories.entrySet()) {

            final ValueOutput inventoryTag = list.addChild();
            inventoryTag.store("Owner", UUIDUtil.CODEC, entry.getKey());
            inventoryTag.store("Inventory", ItemStack.OPTIONAL_CODEC, entry.getValue().getStackInSlot(0));
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {

        super.loadAdditional(input);

        this.inventories.clear();

        input.childrenList("InvList").ifPresent(list -> {

            for (ValueInput inventoryTag : list) {

                final UUID owner = inventoryTag.read("Owner", UUIDUtil.CODEC).orElse(null);

                if (owner != null) {

                    final EnchantItemStackHandler inventory = new EnchantItemStackHandler(this);
                    final ItemStack stack = inventoryTag.read("Inventory", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
                    inventory.setStackInSlot(0, stack);
                    this.inventories.put(owner, inventory);
                }
            }
        });
    }
}

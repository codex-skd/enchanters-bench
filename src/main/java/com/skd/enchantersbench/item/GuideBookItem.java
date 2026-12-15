package com.skd.enchantersbench.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Opens the guide book screen, which explains the mod. The screen itself is client only, so the call is kept behind a
 * client side check to keep dedicated servers from loading any client class.
 */
public class GuideBookItem extends Item {

    public GuideBookItem(Item.Properties properties) {

        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {

        if (level.isClientSide()) {

            com.skd.enchantersbench.client.GuideBookOpener.open();
            return InteractionResultHolder.success(player.getItemInHand(hand));
        }

        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }
}

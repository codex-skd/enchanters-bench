package com.skd.enchantersbench.network;

import com.skd.enchantersbench.inventory.AdvancedTableMenu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * A message sent from the client to the server when the enchant button is pressed.
 */
public record EnchantMessage() {

    public static final EnchantMessage INSTANCE = new EnchantMessage();

    public void encode(FriendlyByteBuf buffer) {

    }

    public static EnchantMessage decode(FriendlyByteBuf buffer) {

        return INSTANCE;
    }

    public static void handle(EnchantMessage message, Supplier<NetworkEvent.Context> contextSupplier) {

        final NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() -> {

            final ServerPlayer player = context.getSender();

            if (player != null && player.containerMenu instanceof AdvancedTableMenu menu) {

                menu.logic.enchantItem();
            }
        });

        context.setPacketHandled(true);
    }
}

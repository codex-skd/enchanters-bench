package com.skd.enchantersbench.network;

import com.skd.enchantersbench.EnchantersBench;
import com.skd.enchantersbench.inventory.AdvancedTableMenu;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/**
 * Registers the network messages of the mod. 1.20.1 uses the channel based Fabric networking API, so every message is
 * sent over its own {@link net.minecraft.resources.ResourceLocation} channel with a {@link net.minecraft.network.FriendlyByteBuf}.
 */
public final class ModNetwork {

    private ModNetwork() {
    }

    public static void register() {

        ServerPlayNetworking.registerGlobalReceiver(EnchantMessage.CHANNEL, (server, player, handler, buffer, responseSender) -> {

            EnchantMessage.decode(buffer);

            server.execute(() -> {

                if (player.containerMenu instanceof AdvancedTableMenu menu) {

                    menu.logic.enchantItem();
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(SliderUpdateMessage.CHANNEL, (server, player, handler, buffer, responseSender) -> {

            final SliderUpdateMessage message = SliderUpdateMessage.decode(buffer);

            server.execute(() -> {

                if (message.enchantment() != null && player.containerMenu instanceof AdvancedTableMenu menu) {

                    menu.logic.updateEnchantment(message.enchantment(), message.level());
                }
            });
        });

        EnchantersBench.LOGGER.debug("Registered the network payloads of Enchanter's Bench.");
    }
}

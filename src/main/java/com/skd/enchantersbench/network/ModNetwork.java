package com.skd.enchantersbench.network;

import com.skd.enchantersbench.EnchantersBench;
import com.skd.enchantersbench.inventory.AdvancedTableMenu;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/**
 * Registers the network messages of the mod.
 */
public final class ModNetwork {

    private ModNetwork() {
    }

    public static void register() {

        PayloadTypeRegistry.serverboundPlay().register(EnchantMessage.TYPE, EnchantMessage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SliderUpdateMessage.TYPE, SliderUpdateMessage.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(EnchantMessage.TYPE, (payload, context) ->
                context.server().execute(() -> {

                    if (context.player().containerMenu instanceof AdvancedTableMenu menu) {

                        menu.logic.enchantItem();
                    }
                }));

        ServerPlayNetworking.registerGlobalReceiver(SliderUpdateMessage.TYPE, (payload, context) ->
                context.server().execute(() -> {

                    if (context.player().containerMenu instanceof AdvancedTableMenu menu) {

                        menu.logic.updateEnchantment(payload.enchantment(), payload.level());
                    }
                }));

        EnchantersBench.LOGGER.debug("Registered the network payloads of Enchanter's Bench.");
    }
}

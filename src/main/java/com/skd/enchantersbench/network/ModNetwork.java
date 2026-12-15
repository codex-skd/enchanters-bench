package com.skd.enchantersbench.network;

import com.skd.enchantersbench.EnchantersBench;
import com.skd.enchantersbench.inventory.AdvancedTableMenu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

/**
 * Registers the network messages of the mod.
 */
public final class ModNetwork {

    private static final String PROTOCOL_VERSION = "1";

    private static SimpleChannel CHANNEL;

    private ModNetwork() {
    }

    public static void register() {

        CHANNEL = NetworkRegistry.newSimpleChannel(
                new net.minecraft.resources.ResourceLocation(EnchantersBench.MODID, "main"),
                () -> PROTOCOL_VERSION,
                PROTOCOL_VERSION::equals,
                PROTOCOL_VERSION::equals);

        int id = 0;

        CHANNEL.messageBuilder(EnchantMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(EnchantMessage::encode)
                .decoder(EnchantMessage::decode)
                .consumerMainThread(EnchantMessage::handle)
                .add();

        CHANNEL.messageBuilder(SliderUpdateMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SliderUpdateMessage::encode)
                .decoder(SliderUpdateMessage::decode)
                .consumerMainThread(SliderUpdateMessage::handle)
                .add();

        EnchantersBench.LOGGER.debug("Registered the network payloads of Enchanter's Bench.");
    }

    /**
     * Sends a message from the client to the server.
     */
    public static <MSG> void sendToServer(MSG payload) {

        CHANNEL.sendToServer(payload);
    }
}

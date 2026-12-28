package com.skd.enchantersbench.network;

import com.skd.enchantersbench.EnchantersBench;

import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkProtocol;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

/**
 * Registers the network messages of the mod.
 */
public final class ModNetwork {

    private static final SimpleChannel CHANNEL = ChannelBuilder
            .named(EnchantersBench.MODID + ":main")
            .networkProtocolVersion(1)
            .simpleChannel();

    private ModNetwork() {
    }

    public static void register() {

        CHANNEL.messageBuilder(EnchantMessage.class, NetworkProtocol.PLAY)
                .codec(EnchantMessage.STREAM_CODEC)
                .direction(PacketFlow.SERVERBOUND)
                .consumerMainThread(EnchantMessage::handleServer)
                .add();

        CHANNEL.messageBuilder(SliderUpdateMessage.class, NetworkProtocol.PLAY)
                .codec(SliderUpdateMessage.STREAM_CODEC)
                .direction(PacketFlow.SERVERBOUND)
                .consumerMainThread(SliderUpdateMessage::handleServer)
                .add();

        EnchantersBench.LOGGER.debug("Registered the network payloads of Enchanter's Bench.");
    }

    /**
     * Sends a message from the client to the server.
     */
    public static void sendToServer(CustomPacketPayload payload) {

        CHANNEL.send(payload, PacketDistributor.SERVER.noArg());
    }
}

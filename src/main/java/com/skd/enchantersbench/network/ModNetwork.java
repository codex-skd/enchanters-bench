package com.skd.enchantersbench.network;

import com.skd.enchantersbench.EnchantersBench;

import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;

/**
 * Registers the network messages of the mod.
 */
public final class ModNetwork {

    private ModNetwork() {
    }

    public static final Channel<CustomPacketPayload> CHANNEL = ChannelBuilder
            .named(Identifier.fromNamespaceAndPath(EnchantersBench.MODID, "main"))
            .networkProtocolVersion(1)
            .payloadChannel()
            .play()
            .flow(PacketFlow.SERVERBOUND)
            .add(EnchantMessage.TYPE, EnchantMessage.STREAM_CODEC, EnchantMessage::handleServer)
            .add(SliderUpdateMessage.TYPE, SliderUpdateMessage.STREAM_CODEC, SliderUpdateMessage::handleServer)
            .build();

    public static void register(BusGroup modBusGroup) {

        // The channel is created when this class is initialised, which happens when the mod is constructed.
        EnchantersBench.LOGGER.debug("Registered the network payloads of Enchanter's Bench.");
    }
}

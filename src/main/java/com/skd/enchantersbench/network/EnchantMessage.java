package com.skd.enchantersbench.network;

import com.skd.enchantersbench.EnchantersBench;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * A message sent from the client to the server when the enchant button is pressed.
 */
public record EnchantMessage() {

    public static final ResourceLocation CHANNEL = new ResourceLocation(EnchantersBench.MODID, "enchant");

    public static final EnchantMessage INSTANCE = new EnchantMessage();

    public void encode(FriendlyByteBuf buffer) {

    }

    public static EnchantMessage decode(FriendlyByteBuf buffer) {

        return INSTANCE;
    }
}

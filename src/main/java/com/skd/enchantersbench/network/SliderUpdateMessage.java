package com.skd.enchantersbench.network;

import com.skd.enchantersbench.EnchantersBench;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * A message sent from the client to the server when the level of an enchantment is changed with a slider.
 */
public record SliderUpdateMessage(Enchantment enchantment, int level) {

    public static final ResourceLocation CHANNEL = new ResourceLocation(EnchantersBench.MODID, "slider_update");

    public void encode(FriendlyByteBuf buffer) {

        buffer.writeResourceLocation(BuiltInRegistries.ENCHANTMENT.getKey(this.enchantment));
        buffer.writeVarInt(this.level);
    }

    public static SliderUpdateMessage decode(FriendlyByteBuf buffer) {

        final ResourceLocation id = buffer.readResourceLocation();
        final Enchantment enchantment = BuiltInRegistries.ENCHANTMENT.get(id);
        final int level = buffer.readVarInt();

        return new SliderUpdateMessage(enchantment, level);
    }
}

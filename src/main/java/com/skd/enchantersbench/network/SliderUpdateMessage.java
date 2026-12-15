package com.skd.enchantersbench.network;

import com.skd.enchantersbench.inventory.AdvancedTableMenu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

/**
 * A message sent from the client to the server when the level of an enchantment is changed with a slider.
 */
public record SliderUpdateMessage(Enchantment enchantment, int level) {

    public void encode(FriendlyByteBuf buffer) {

        buffer.writeResourceLocation(ForgeRegistries.ENCHANTMENTS.getKey(this.enchantment));
        buffer.writeVarInt(this.level);
    }

    public static SliderUpdateMessage decode(FriendlyByteBuf buffer) {

        final ResourceLocation id = buffer.readResourceLocation();
        final Enchantment enchantment = ForgeRegistries.ENCHANTMENTS.getValue(id);
        final int level = buffer.readVarInt();

        return new SliderUpdateMessage(enchantment, level);
    }

    public static void handle(SliderUpdateMessage message, Supplier<NetworkEvent.Context> contextSupplier) {

        final NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() -> {

            final ServerPlayer player = context.getSender();

            if (player != null && message.enchantment() != null && player.containerMenu instanceof AdvancedTableMenu menu) {

                menu.logic.updateEnchantment(message.enchantment(), message.level());
            }
        });

        context.setPacketHandled(true);
    }
}

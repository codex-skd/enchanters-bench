package com.skd.enchantersbench;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import com.skd.enchantersbench.block.AdvancedTableBlock;
import com.skd.enchantersbench.block.DecorativeBookBlock;
import com.skd.enchantersbench.block.DecorativeBookVariant;
import com.skd.enchantersbench.block.entity.AdvancedTableBlockEntity;
import com.skd.enchantersbench.block.entity.DecorativeBookBlockEntity;
import com.skd.enchantersbench.inventory.AdvancedTableMenu;
import com.skd.enchantersbench.item.DecorativeBookItem;
import com.skd.enchantersbench.item.GuideBookItem;
import com.skd.enchantersbench.item.TableUpgradeItem;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Central place for every registry entry of the mod.
 */
public final class ModObjects {

    private ModObjects() {
    }

    // BLOCKS

    public static final Block ADVANCED_TABLE = new AdvancedTableBlock(BlockBehaviour.Properties.of().strength(5.0F, 2000.0F).noOcclusion());
    public static final Block DECORATIVE_BOOK = new DecorativeBookBlock(BlockBehaviour.Properties.of().strength(1.5F).lightLevel(state -> 15).noOcclusion());

    // ITEMS

    public static final BlockItem ADVANCED_TABLE_ITEM = new BlockItem(ADVANCED_TABLE, new Item.Properties());
    public static final TableUpgradeItem TABLE_UPGRADE = new TableUpgradeItem(new Item.Properties().stacksTo(16));
    public static final GuideBookItem GUIDE_BOOK = new GuideBookItem(new Item.Properties().stacksTo(1));

    // BLOCK ENTITIES

    public static final BlockEntityType<AdvancedTableBlockEntity> ADVANCED_TABLE_BLOCK_ENTITY = BlockEntityType.Builder.of(AdvancedTableBlockEntity::new, ADVANCED_TABLE).build(null);
    public static final BlockEntityType<DecorativeBookBlockEntity> DECORATIVE_BOOK_BLOCK_ENTITY = BlockEntityType.Builder.of(DecorativeBookBlockEntity::new, DECORATIVE_BOOK).build(null);

    // MENUS

    public static final ExtendedScreenHandlerType<AdvancedTableMenu, BlockPos> ADVANCED_TABLE_MENU = new ExtendedScreenHandlerType<>(
            (containerId, playerInventory, pos) -> new AdvancedTableMenu(containerId, playerInventory, pos),
            BlockPos.STREAM_CODEC);

    // CREATIVE TAB

    public static final CreativeModeTab CREATIVE_TAB = FabricItemGroup.builder()
            .title(Component.translatable("itemGroup." + EnchantersBench.MODID))
            .icon(() -> new ItemStack(ADVANCED_TABLE))
            .displayItems((parameters, output) -> {

                output.accept(new ItemStack(ADVANCED_TABLE));
                output.accept(new ItemStack(TABLE_UPGRADE));
                output.accept(new ItemStack(GUIDE_BOOK));

                for (DecorativeBookVariant variant : DecorativeBookVariant.values()) {

                    output.accept(new ItemStack(decorativeBookItem(variant)));
                }
            })
            .build();

    private static final Map<DecorativeBookVariant, Item> DECORATIVE_BOOK_ITEMS = new EnumMap<>(DecorativeBookVariant.class);

    static {

        for (DecorativeBookVariant variant : DecorativeBookVariant.values()) {

            DECORATIVE_BOOK_ITEMS.put(variant, new DecorativeBookItem(variant, (DecorativeBookBlock) DECORATIVE_BOOK, new Item.Properties()));
        }
    }

    /**
     * Gets the item that places the decorative book of the given variant.
     */
    public static Item decorativeBookItem(DecorativeBookVariant variant) {

        return DECORATIVE_BOOK_ITEMS.get(variant);
    }

    /**
     * Registers every registry entry of the mod. Called from the mod initializer.
     */
    public static void register() {

        register(BuiltInRegistries.BLOCK, "advanced_table", ADVANCED_TABLE);
        register(BuiltInRegistries.BLOCK, "decorative_book", DECORATIVE_BOOK);

        register(BuiltInRegistries.ITEM, "advanced_table", ADVANCED_TABLE_ITEM);
        register(BuiltInRegistries.ITEM, "table_upgrade", TABLE_UPGRADE);
        register(BuiltInRegistries.ITEM, "guide_book", GUIDE_BOOK);

        for (Map.Entry<DecorativeBookVariant, Item> entry : DECORATIVE_BOOK_ITEMS.entrySet()) {

            register(BuiltInRegistries.ITEM, "decorative_book_" + entry.getKey().name().toLowerCase(Locale.ROOT), entry.getValue());
        }

        register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "advanced_table", ADVANCED_TABLE_BLOCK_ENTITY);
        register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "decorative_book", DECORATIVE_BOOK_BLOCK_ENTITY);

        register(BuiltInRegistries.MENU, "advanced_table", ADVANCED_TABLE_MENU);

        register(BuiltInRegistries.CREATIVE_MODE_TAB, "enchanters_bench", CREATIVE_TAB);
    }

    private static <T> void register(Registry<T> registry, String name, T value) {

        Registry.register(registry, id(name), value);
    }

    private static ResourceLocation id(String name) {

        return ResourceLocation.fromNamespaceAndPath(EnchantersBench.MODID, name);
    }
}

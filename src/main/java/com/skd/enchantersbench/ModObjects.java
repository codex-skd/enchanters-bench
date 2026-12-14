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

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Central place for every registry entry of the mod.
 */
public final class ModObjects {

    private ModObjects() {
    }

    // BLOCKS

    public static final AdvancedTableBlock ADVANCED_TABLE = new AdvancedTableBlock(blockProperties("advanced_table", BlockBehaviour.Properties.of().strength(5.0F, 2000.0F).noOcclusion()));
    public static final DecorativeBookBlock DECORATIVE_BOOK = new DecorativeBookBlock(blockProperties("decorative_book", BlockBehaviour.Properties.of().strength(1.5F).lightLevel(state -> 15).noOcclusion()));

    // ITEMS

    public static final BlockItem ADVANCED_TABLE_ITEM = new BlockItem(ADVANCED_TABLE, itemProperties("advanced_table", new Item.Properties().useBlockDescriptionPrefix()));
    public static final TableUpgradeItem TABLE_UPGRADE = new TableUpgradeItem(itemProperties("table_upgrade", new Item.Properties().stacksTo(16)));
    public static final GuideBookItem GUIDE_BOOK = new GuideBookItem(itemProperties("guide_book", new Item.Properties().stacksTo(1)));

    // BLOCK ENTITIES

    public static final BlockEntityType<AdvancedTableBlockEntity> ADVANCED_TABLE_BLOCK_ENTITY = FabricBlockEntityTypeBuilder.create(AdvancedTableBlockEntity::new, ADVANCED_TABLE).build();
    public static final BlockEntityType<DecorativeBookBlockEntity> DECORATIVE_BOOK_BLOCK_ENTITY = FabricBlockEntityTypeBuilder.create(DecorativeBookBlockEntity::new, DECORATIVE_BOOK).build();

    // MENUS

    public static final ExtendedMenuType<AdvancedTableMenu, BlockPos> ADVANCED_TABLE_MENU = new ExtendedMenuType<>(
            (containerId, playerInventory, pos) -> new AdvancedTableMenu(containerId, playerInventory, pos),
            BlockPos.STREAM_CODEC);

    // CREATIVE TAB

    public static final CreativeModeTab CREATIVE_TAB = FabricCreativeModeTab.builder()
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

            DECORATIVE_BOOK_ITEMS.put(variant, new DecorativeBookItem(variant, DECORATIVE_BOOK, itemProperties("decorative_book_" + variant.name().toLowerCase(Locale.ROOT), new Item.Properties()
                    .overrideDescription("block." + EnchantersBench.MODID + ".decorative_book." + variant.name().toLowerCase(Locale.ROOT) + ".name"))));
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

    private static BlockBehaviour.Properties blockProperties(String name, BlockBehaviour.Properties properties) {

        return properties.setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, id(name)));
    }

    private static Item.Properties itemProperties(String name, Item.Properties properties) {

        return properties.setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id(name)));
    }

    private static Identifier id(String name) {

        return Identifier.fromNamespaceAndPath(EnchantersBench.MODID, name);
    }
}

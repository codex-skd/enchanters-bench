package com.skd.enchantersbench;

import java.util.EnumMap;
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

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Central place for every registry entry of the mod.
 */
public final class ModObjects {

    private ModObjects() {
    }

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, EnchantersBench.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, EnchantersBench.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EnchantersBench.MODID);
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, EnchantersBench.MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EnchantersBench.MODID);

    // BLOCKS

    public static final RegistryObject<AdvancedTableBlock> ADVANCED_TABLE = BLOCKS.register("advanced_table", () -> new AdvancedTableBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().strength(5.0F, 2000.0F).noOcclusion()));
    public static final RegistryObject<DecorativeBookBlock> DECORATIVE_BOOK = BLOCKS.register("decorative_book", () -> new DecorativeBookBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().strength(1.5F).lightLevel(state -> 15).noOcclusion()));

    // ITEMS

    public static final RegistryObject<BlockItem> ADVANCED_TABLE_ITEM = ITEMS.register("advanced_table", () -> new BlockItem(ADVANCED_TABLE.get(), new Item.Properties()));
    public static final RegistryObject<TableUpgradeItem> TABLE_UPGRADE = ITEMS.register("table_upgrade", () -> new TableUpgradeItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<GuideBookItem> GUIDE_BOOK = ITEMS.register("guide_book", () -> new GuideBookItem(new Item.Properties().stacksTo(1)));

    // BLOCK ENTITIES

    public static final RegistryObject<BlockEntityType<AdvancedTableBlockEntity>> ADVANCED_TABLE_BLOCK_ENTITY = BLOCK_ENTITY_TYPES.register("advanced_table", () -> BlockEntityType.Builder.of(AdvancedTableBlockEntity::new, ADVANCED_TABLE.get()).build(null));
    public static final RegistryObject<BlockEntityType<DecorativeBookBlockEntity>> DECORATIVE_BOOK_BLOCK_ENTITY = BLOCK_ENTITY_TYPES.register("decorative_book", () -> BlockEntityType.Builder.of(DecorativeBookBlockEntity::new, DECORATIVE_BOOK.get()).build(null));

    // MENUS

    public static final RegistryObject<MenuType<AdvancedTableMenu>> ADVANCED_TABLE_MENU = MENU_TYPES.register("advanced_table", () -> IForgeMenuType.create(AdvancedTableMenu::new));

    // CREATIVE TAB

    public static final RegistryObject<CreativeModeTab> CREATIVE_TAB = CREATIVE_MODE_TABS.register("enchanters_bench", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + EnchantersBench.MODID))
            .icon(() -> new ItemStack(ADVANCED_TABLE.get()))
            .displayItems((parameters, output) -> {

                output.accept(new ItemStack(ADVANCED_TABLE.get()));
                output.accept(new ItemStack(TABLE_UPGRADE.get()));
                output.accept(new ItemStack(GUIDE_BOOK.get()));

                for (DecorativeBookVariant variant : DecorativeBookVariant.values()) {

                    output.accept(new ItemStack(decorativeBookItem(variant).get()));
                }
            })
            .build());

    private static final Map<DecorativeBookVariant, RegistryObject<DecorativeBookItem>> DECORATIVE_BOOK_ITEMS = new EnumMap<>(DecorativeBookVariant.class);

    static {

        for (DecorativeBookVariant variant : DecorativeBookVariant.values()) {

            DECORATIVE_BOOK_ITEMS.put(variant, ITEMS.register("decorative_book_" + variant.name().toLowerCase(java.util.Locale.ROOT), () -> new DecorativeBookItem(variant, DECORATIVE_BOOK.get(), new Item.Properties())));
        }
    }

    /**
     * Gets the item that places the decorative book of the given variant.
     */
    public static RegistryObject<DecorativeBookItem> decorativeBookItem(DecorativeBookVariant variant) {

        return DECORATIVE_BOOK_ITEMS.get(variant);
    }

    public static void register(IEventBus modEventBus) {

        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);
        MENU_TYPES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}

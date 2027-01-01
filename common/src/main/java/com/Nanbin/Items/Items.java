package com.Nanbin.Items;

import com.Nanbin.Registry.RegItem.ItemStationEnchantedBlock;
import mtr.BrandNewEpicRegistryObject;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import com.Nanbin.Blocks.Blocks;

/**
 * All Nanbin item registry objects, following the {@code mtr.Items} convention.
 *
 * <p>Consolidated from the former {@code StationItems} holder. Field names, registry ids
 * and item properties are unchanged.</p>
 */
public final class Items {

    private Items() {
    }

    public static final BrandNewEpicRegistryObject<Item> CEILING = plain(Blocks.CEILING);
    public static final BrandNewEpicRegistryObject<Item> CEILING_2 = plain(Blocks.CEILING_2);
    public static final BrandNewEpicRegistryObject<Item> CEILING_OVERHEAD = plain(Blocks.CEILING_OVERHEAD);
    public static final BrandNewEpicRegistryObject<Item> CEILING_OVERHEAD_2 = plain(Blocks.CEILING_OVERHEAD_2);
    public static final BrandNewEpicRegistryObject<Item> STATION_COLOR_CEILING = enchanted(Blocks.STATION_COLOR_CEILING, Rarity.UNCOMMON);
    public static final BrandNewEpicRegistryObject<Item> STATION_COLOR_CEILING_2 = enchanted(Blocks.STATION_COLOR_CEILING_2, Rarity.UNCOMMON);
    public static final BrandNewEpicRegistryObject<Item> CEILING_LIGHT = plain(Blocks.CEILING_LIGHT);
    public static final BrandNewEpicRegistryObject<Item> CEILING_LIGHT_2 = plain(Blocks.CEILING_LIGHT_2);
    public static final BrandNewEpicRegistryObject<Item> CRT_PLATFORM = plain(Blocks.CRT_PLATFORM);
    public static final BrandNewEpicRegistryObject<Item> CRT_OLD_WALL_1 = enchanted(Blocks.CRT_OLD_WALL_1, Rarity.EPIC);
    public static final BrandNewEpicRegistryObject<Item> CRT_OLD_WALL_2 = enchanted(Blocks.CRT_OLD_WALL_2, Rarity.EPIC);

    private static BrandNewEpicRegistryObject<Item> plain(BrandNewEpicRegistryObject<Block> block) {
        return new BrandNewEpicRegistryObject<>(key -> new BlockItem(block.get(), blockItemProperties(key)));
    }

    private static BrandNewEpicRegistryObject<Item> enchanted(BrandNewEpicRegistryObject<Block> block, Rarity rarity) {
        return new BrandNewEpicRegistryObject<>(key -> new ItemStationEnchantedBlock(block.get(), blockItemProperties(key).rarity(rarity)));
    }

    private static Item.Properties blockItemProperties(ResourceKey<Item> key) {
        return new Item.Properties()
                .setId(key)
                .useBlockDescriptionPrefix();
    }
}

package com.Nanbin.station;

import mtr.BrandNewEpicRegistryObject;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;

/**
 * Item registry objects for the Nanbin station slice.
 *
 * <p>Upstream ({@code com.Nanbin.Items.Items}) registered plain {@code BlockItem}s for
 * {@code ceiling}, {@code ceiling_2}, {@code ceiling_overhead}, {@code ceiling_overhead_2},
 * {@code ceiling_light}, {@code ceiling_light_2} and {@code crt_platform}. The four
 * station-colour items used {@code mtr.item.ItemBlockEnchanted}:</p>
 * <ul>
 *   <li>{@code crt_old_wall_1}, {@code crt_old_wall_2}: {@code new Item.Settings().rarity(Rarity.EPIC)}</li>
 *   <li>{@code station_color_ceiling}, {@code station_color_ceiling_2}: {@code new Item.Settings().rarity(Rarity.UNCOMMON)}</li>
 * </ul>
 *
 * <p>Unlike upstream, the item properties are created here (the registration bridge only
 * receives an already-built factory): {@code Item.Properties.setId(key)} plus
 * {@code useBlockDescriptionPrefix()} equals the {@code new Item.Settings()} + block-item
 * naming that {@code NanbinRegistry.registerBlockItem} uses for the existing slice.</p>
 */
public final class StationItems {

    private StationItems() {
    }

    public static final BrandNewEpicRegistryObject<Item> CEILING = plain(StationBlocks.CEILING);
    public static final BrandNewEpicRegistryObject<Item> CEILING_2 = plain(StationBlocks.CEILING_2);
    public static final BrandNewEpicRegistryObject<Item> CEILING_OVERHEAD = plain(StationBlocks.CEILING_OVERHEAD);
    public static final BrandNewEpicRegistryObject<Item> CEILING_OVERHEAD_2 = plain(StationBlocks.CEILING_OVERHEAD_2);
    public static final BrandNewEpicRegistryObject<Item> STATION_COLOR_CEILING = enchanted(StationBlocks.STATION_COLOR_CEILING, Rarity.UNCOMMON);
    public static final BrandNewEpicRegistryObject<Item> STATION_COLOR_CEILING_2 = enchanted(StationBlocks.STATION_COLOR_CEILING_2, Rarity.UNCOMMON);
    public static final BrandNewEpicRegistryObject<Item> CEILING_LIGHT = plain(StationBlocks.CEILING_LIGHT);
    public static final BrandNewEpicRegistryObject<Item> CEILING_LIGHT_2 = plain(StationBlocks.CEILING_LIGHT_2);
    public static final BrandNewEpicRegistryObject<Item> CRT_PLATFORM = plain(StationBlocks.CRT_PLATFORM);
    public static final BrandNewEpicRegistryObject<Item> CRT_OLD_WALL_1 = enchanted(StationBlocks.CRT_OLD_WALL_1, Rarity.EPIC);
    public static final BrandNewEpicRegistryObject<Item> CRT_OLD_WALL_2 = enchanted(StationBlocks.CRT_OLD_WALL_2, Rarity.EPIC);

    private static BrandNewEpicRegistryObject<Item> plain(BrandNewEpicRegistryObject<Block> block) {
        return new BrandNewEpicRegistryObject<>(key -> new BlockItem(block.get(), blockItemProperties(key)));
    }

    private static BrandNewEpicRegistryObject<Item> enchanted(BrandNewEpicRegistryObject<Block> block, Rarity rarity) {
        return new BrandNewEpicRegistryObject<>(key -> new StationEnchantedBlockItem(block.get(), blockItemProperties(key).rarity(rarity)));
    }

    private static Item.Properties blockItemProperties(ResourceKey<Item> key) {
        return new Item.Properties()
                .setId(key)
                .useBlockDescriptionPrefix();
    }
}

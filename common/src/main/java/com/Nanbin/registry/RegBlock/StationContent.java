package com.Nanbin.Registry.RegBlock;

import com.Nanbin.Init;
import com.Nanbin.ItemsGroup.ItemsGroup;
import com.Nanbin.Registry.NanbinRegistry;
import com.Nanbin.Blocks.Blocks;
import com.Nanbin.Items.Items;

/**
 * Registry entry point for the Nanbin station slice: all ceilings, the CRT platform and the
 * CRT old-wall series (11 blocks with their 11 block items).
 *
 * <p>Called from common initialisation (the lead wires it into {@code Init.init()} after the
 * existing {@code NanbinContent.register()}). Order matters: every block is registered first
 * (its resource key is assigned and the block instance is created), then every item factory
 * resolves {@code Blocks.*.get()} and registers under the same path.</p>
 *
 * <p>All block items are appended to the existing {@code nanbin:city_building_blocks}
 * creative tab, because upstream's {@code using_station_building_blocks} (ceilings) and
 * {@code crt_building_blocks} (platform, old walls) tabs are not part of this migration slice.
 * The registration goes through the shared {@link NanbinRegistry} bridge
 * ({@code registerBlock} + {@code registerItem}).</p>
 */
public final class StationContent {

    private StationContent() {
    }

    public static void register() {
        NanbinRegistry.registerBlock("ceiling", Blocks.CEILING);
        NanbinRegistry.registerBlock("ceiling_2", Blocks.CEILING_2);
        NanbinRegistry.registerBlock("ceiling_overhead", Blocks.CEILING_OVERHEAD);
        NanbinRegistry.registerBlock("ceiling_overhead_2", Blocks.CEILING_OVERHEAD_2);
        NanbinRegistry.registerBlock("station_color_ceiling", Blocks.STATION_COLOR_CEILING);
        NanbinRegistry.registerBlock("station_color_ceiling_2", Blocks.STATION_COLOR_CEILING_2);
        NanbinRegistry.registerBlock("ceiling_light", Blocks.CEILING_LIGHT);
        NanbinRegistry.registerBlock("ceiling_light_2", Blocks.CEILING_LIGHT_2);
        NanbinRegistry.registerBlock("crt_platform", Blocks.CRT_PLATFORM);
        NanbinRegistry.registerBlock("crt_old_wall_1", Blocks.CRT_OLD_WALL_1);
        NanbinRegistry.registerBlock("crt_old_wall_2", Blocks.CRT_OLD_WALL_2);

        NanbinRegistry.registerItem("ceiling", Items.CEILING, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("ceiling_2", Items.CEILING_2, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("ceiling_overhead", Items.CEILING_OVERHEAD, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("ceiling_overhead_2", Items.CEILING_OVERHEAD_2, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("station_color_ceiling", Items.STATION_COLOR_CEILING, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("station_color_ceiling_2", Items.STATION_COLOR_CEILING_2, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("ceiling_light", Items.CEILING_LIGHT, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("ceiling_light_2", Items.CEILING_LIGHT_2, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("crt_platform", Items.CRT_PLATFORM, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("crt_old_wall_1", Items.CRT_OLD_WALL_1, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("crt_old_wall_2", Items.CRT_OLD_WALL_2, ItemsGroup.CITY_BUILDING_BLOCKS);

        Init.LOGGER.info("Nanbin: registered 11 migrated station blocks (ceilings/platform/old walls) with block items in creative tab nanbin:city_building_blocks");
    }
}

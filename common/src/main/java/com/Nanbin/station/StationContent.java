package com.Nanbin.station;

import com.Nanbin.Init;
import com.Nanbin.registry.NanbinCreativeTabs;
import com.Nanbin.registry.NanbinRegistry;

/**
 * Registry entry point for the Nanbin station slice: all ceilings, the CRT platform and the
 * CRT old-wall series (11 blocks with their 11 block items).
 *
 * <p>Called from common initialisation (the lead wires it into {@code Init.init()} after the
 * existing {@code NanbinContent.register()}). Order matters: every block is registered first
 * (its resource key is assigned and the block instance is created), then every item factory
 * resolves {@code StationBlocks.*.get()} and registers under the same path.</p>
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
        NanbinRegistry.registerBlock("ceiling", StationBlocks.CEILING);
        NanbinRegistry.registerBlock("ceiling_2", StationBlocks.CEILING_2);
        NanbinRegistry.registerBlock("ceiling_overhead", StationBlocks.CEILING_OVERHEAD);
        NanbinRegistry.registerBlock("ceiling_overhead_2", StationBlocks.CEILING_OVERHEAD_2);
        NanbinRegistry.registerBlock("station_color_ceiling", StationBlocks.STATION_COLOR_CEILING);
        NanbinRegistry.registerBlock("station_color_ceiling_2", StationBlocks.STATION_COLOR_CEILING_2);
        NanbinRegistry.registerBlock("ceiling_light", StationBlocks.CEILING_LIGHT);
        NanbinRegistry.registerBlock("ceiling_light_2", StationBlocks.CEILING_LIGHT_2);
        NanbinRegistry.registerBlock("crt_platform", StationBlocks.CRT_PLATFORM);
        NanbinRegistry.registerBlock("crt_old_wall_1", StationBlocks.CRT_OLD_WALL_1);
        NanbinRegistry.registerBlock("crt_old_wall_2", StationBlocks.CRT_OLD_WALL_2);

        NanbinRegistry.registerItem("ceiling", StationItems.CEILING, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("ceiling_2", StationItems.CEILING_2, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("ceiling_overhead", StationItems.CEILING_OVERHEAD, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("ceiling_overhead_2", StationItems.CEILING_OVERHEAD_2, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("station_color_ceiling", StationItems.STATION_COLOR_CEILING, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("station_color_ceiling_2", StationItems.STATION_COLOR_CEILING_2, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("ceiling_light", StationItems.CEILING_LIGHT, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("ceiling_light_2", StationItems.CEILING_LIGHT_2, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("crt_platform", StationItems.CRT_PLATFORM, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("crt_old_wall_1", StationItems.CRT_OLD_WALL_1, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerItem("crt_old_wall_2", StationItems.CRT_OLD_WALL_2, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);

        Init.LOGGER.info("Nanbin: registered 11 migrated station blocks (ceilings/platform/old walls) with block items in creative tab nanbin:city_building_blocks");
    }
}

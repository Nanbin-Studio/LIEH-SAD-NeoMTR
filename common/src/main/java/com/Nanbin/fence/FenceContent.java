package com.Nanbin.fence;

import com.Nanbin.Init;
import com.Nanbin.registry.NanbinCreativeTabs;
import com.Nanbin.registry.NanbinRegistry;

/**
 * Registration entry point for the fence / soundproof-net slice. Called by the mod bootstrap
 * ({@code Init.init()}) after the shared Nanbin registry content has been registered.
 */
public final class FenceContent {

    private FenceContent() {
    }

    public static void register() {
        // Tall fences (lower blocks + top blocks; top blocks are technical blocks without items).
        NanbinRegistry.registerBlock("bluefence", FenceBlocks.BLUEFENCE);
        NanbinRegistry.registerBlock("bluefence_top", FenceBlocks.BLUEFENCE_TOP);
        NanbinRegistry.registerBlock("greenfence", FenceBlocks.GREENFENCE);
        NanbinRegistry.registerBlock("greenfence_top", FenceBlocks.GREENFENCE_TOP);
        NanbinRegistry.registerBlock("metalfence", FenceBlocks.METALFENCE);
        NanbinRegistry.registerBlock("metalfence_top", FenceBlocks.METALFENCE_TOP);

        // Soundproof nets.
        NanbinRegistry.registerBlock("soundproofnet_top", FenceBlocks.SOUNDPROOFNET_TOP);
        NanbinRegistry.registerBlock("soundproofnet_top_2", FenceBlocks.SOUNDPROOFNET_TOP_2);
        NanbinRegistry.registerBlock("soundproofnet_glass", FenceBlocks.SOUNDPROOFNET_GLASS);
        NanbinRegistry.registerBlock("soundproofnet_glass_2", FenceBlocks.SOUNDPROOFNET_GLASS_2);
        NanbinRegistry.registerBlock("soundproofnet_base", FenceBlocks.SOUNDPROOFNET_BASE);
        NanbinRegistry.registerBlock("soundproofnet", FenceBlocks.SOUNDPROOFNET);
        NanbinRegistry.registerBlock("soundproofnet_up", FenceBlocks.SOUNDPROOFNET_UP);

        // CRT fences (the APG "cab" fences are intentionally not part of this slice).
        NanbinRegistry.registerBlock("crt_fence_1", FenceBlocks.CRT_FENCE_1);
        NanbinRegistry.registerBlock("crt_fence_8", FenceBlocks.CRT_FENCE_8);
        NanbinRegistry.registerBlock("crt_fence_9", FenceBlocks.CRT_FENCE_9);
        NanbinRegistry.registerBlock("crt_fence_10", FenceBlocks.CRT_FENCE_10);
        NanbinRegistry.registerBlock("crt_fence_ticket", FenceBlocks.CRT_FENCE_TICKET);
        NanbinRegistry.registerBlock("crt_fence_ticket_flipped", FenceBlocks.CRT_FENCE_TICKET_FLIPPED);
        NanbinRegistry.registerBlock("crt_fence_lift_tips_1", FenceBlocks.CRT_FENCE_LIFT_TIPS_1);
        NanbinRegistry.registerBlock("crt_temp_fence_1", FenceBlocks.CRT_TEMP_FENCE_1);

        // Block items (upstream registers no items for bluefence_top / greenfence_top / metalfence_top).
        NanbinRegistry.registerBlockItem("bluefence", FenceBlocks.BLUEFENCE, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("greenfence", FenceBlocks.GREENFENCE, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("metalfence", FenceBlocks.METALFENCE, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);

        NanbinRegistry.registerBlockItem("soundproofnet_top", FenceBlocks.SOUNDPROOFNET_TOP, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("soundproofnet_top_2", FenceBlocks.SOUNDPROOFNET_TOP_2, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("soundproofnet_glass", FenceBlocks.SOUNDPROOFNET_GLASS, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("soundproofnet_glass_2", FenceBlocks.SOUNDPROOFNET_GLASS_2, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("soundproofnet_base", FenceBlocks.SOUNDPROOFNET_BASE, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("soundproofnet", FenceBlocks.SOUNDPROOFNET, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("soundproofnet_up", FenceBlocks.SOUNDPROOFNET_UP, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);

        NanbinRegistry.registerBlockItem("crt_fence_1", FenceBlocks.CRT_FENCE_1, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_fence_8", FenceBlocks.CRT_FENCE_8, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_fence_9", FenceBlocks.CRT_FENCE_9, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_fence_10", FenceBlocks.CRT_FENCE_10, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_fence_ticket", FenceBlocks.CRT_FENCE_TICKET, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_fence_ticket_flipped", FenceBlocks.CRT_FENCE_TICKET_FLIPPED, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_fence_lift_tips_1", FenceBlocks.CRT_FENCE_LIFT_TIPS_1, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_temp_fence_1", FenceBlocks.CRT_TEMP_FENCE_1, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);

        Init.LOGGER.info("Nanbin: registered 21 migrated fence/soundproof-net blocks and 18 block items in creative tab nanbin:city_building_blocks");
    }
}

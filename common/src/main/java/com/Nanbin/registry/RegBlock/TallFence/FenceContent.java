package com.Nanbin.Registry.RegBlock.TallFence;

import com.Nanbin.Init;
import com.Nanbin.ItemsGroup.ItemsGroup;
import com.Nanbin.Registry.NanbinRegistry;
import com.Nanbin.Blocks.Blocks;

/**
 * Registration entry point for the fence / soundproof-net slice. Called by the mod bootstrap
 * ({@code Init.init()}) after the shared Nanbin registry content has been registered.
 */
public final class FenceContent {

    private FenceContent() {
    }

    public static void register() {
        // Tall fences (lower blocks + top blocks; top blocks are technical blocks without items).
        NanbinRegistry.registerBlock("bluefence", Blocks.BLUEFENCE);
        NanbinRegistry.registerBlock("bluefence_top", Blocks.BLUEFENCE_TOP);
        NanbinRegistry.registerBlock("greenfence", Blocks.GREENFENCE);
        NanbinRegistry.registerBlock("greenfence_top", Blocks.GREENFENCE_TOP);
        NanbinRegistry.registerBlock("metalfence", Blocks.METALFENCE);
        NanbinRegistry.registerBlock("metalfence_top", Blocks.METALFENCE_TOP);

        // Soundproof nets.
        NanbinRegistry.registerBlock("soundproofnet_top", Blocks.SOUNDPROOFNET_TOP);
        NanbinRegistry.registerBlock("soundproofnet_top_2", Blocks.SOUNDPROOFNET_TOP_2);
        NanbinRegistry.registerBlock("soundproofnet_glass", Blocks.SOUNDPROOFNET_GLASS);
        NanbinRegistry.registerBlock("soundproofnet_glass_2", Blocks.SOUNDPROOFNET_GLASS_2);
        NanbinRegistry.registerBlock("soundproofnet_base", Blocks.SOUNDPROOFNET_BASE);
        NanbinRegistry.registerBlock("soundproofnet", Blocks.SOUNDPROOFNET);
        NanbinRegistry.registerBlock("soundproofnet_up", Blocks.SOUNDPROOFNET_UP);

        // CRT fences (the APG "cab" fences are intentionally not part of this slice).
        NanbinRegistry.registerBlock("crt_fence_1", Blocks.CRT_FENCE_1);
        NanbinRegistry.registerBlock("crt_fence_8", Blocks.CRT_FENCE_8);
        NanbinRegistry.registerBlock("crt_fence_9", Blocks.CRT_FENCE_9);
        NanbinRegistry.registerBlock("crt_fence_10", Blocks.CRT_FENCE_10);
        NanbinRegistry.registerBlock("crt_fence_ticket", Blocks.CRT_FENCE_TICKET);
        NanbinRegistry.registerBlock("crt_fence_ticket_flipped", Blocks.CRT_FENCE_TICKET_FLIPPED);
        NanbinRegistry.registerBlock("crt_fence_lift_tips_1", Blocks.CRT_FENCE_LIFT_TIPS_1);
        NanbinRegistry.registerBlock("crt_temp_fence_1", Blocks.CRT_TEMP_FENCE_1);

        // Block items (upstream registers no items for bluefence_top / greenfence_top / metalfence_top).
        NanbinRegistry.registerBlockItem("bluefence", Blocks.BLUEFENCE, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("greenfence", Blocks.GREENFENCE, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("metalfence", Blocks.METALFENCE, ItemsGroup.CITY_BUILDING_BLOCKS);

        NanbinRegistry.registerBlockItem("soundproofnet_top", Blocks.SOUNDPROOFNET_TOP, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("soundproofnet_top_2", Blocks.SOUNDPROOFNET_TOP_2, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("soundproofnet_glass", Blocks.SOUNDPROOFNET_GLASS, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("soundproofnet_glass_2", Blocks.SOUNDPROOFNET_GLASS_2, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("soundproofnet_base", Blocks.SOUNDPROOFNET_BASE, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("soundproofnet", Blocks.SOUNDPROOFNET, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("soundproofnet_up", Blocks.SOUNDPROOFNET_UP, ItemsGroup.CITY_BUILDING_BLOCKS);

        NanbinRegistry.registerBlockItem("crt_fence_1", Blocks.CRT_FENCE_1, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_fence_8", Blocks.CRT_FENCE_8, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_fence_9", Blocks.CRT_FENCE_9, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_fence_10", Blocks.CRT_FENCE_10, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_fence_ticket", Blocks.CRT_FENCE_TICKET, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_fence_ticket_flipped", Blocks.CRT_FENCE_TICKET_FLIPPED, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_fence_lift_tips_1", Blocks.CRT_FENCE_LIFT_TIPS_1, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_temp_fence_1", Blocks.CRT_TEMP_FENCE_1, ItemsGroup.CITY_BUILDING_BLOCKS);

        Init.LOGGER.info("Nanbin: registered 21 migrated fence/soundproof-net blocks and 18 block items in creative tab nanbin:city_building_blocks");
    }
}

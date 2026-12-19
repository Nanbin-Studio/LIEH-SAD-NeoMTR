package com.Nanbin.registry;

import com.Nanbin.Init;

/**
 * Entry point for Nanbin's own registry content, called from {@link Init#init()}.
 *
 * <p>Order matters: every block gets its resource key first, then the block items are registered
 * and appended to the creative tab. The tab icon supplier calls {@code get()} on a registry
 * object, which throws if its key has not been assigned yet.</p>
 *
 * <p>This slice registers the 47 static building blocks (upstream {@code com.Nanbin.Blocks.Blocks},
 * lines 91-137) and their plain {@code BlockItem}s. The order below is upstream's registry order,
 * which is also the order in which upstream {@code ItemsGroup.CITY_BUILDING_BLOCKS} lists them in
 * the {@code city_building_blocks} tab, so the creative tab shows them in the same order.</p>
 */
public final class NanbinContent {

    private NanbinContent() {
    }

    public static void register() {
        // 1. Blocks first: assign every resource key before any block item / tab icon calls get().
        NanbinRegistry.registerBlock("white_block", NanbinBlocks.WHITE_BLOCK);
        NanbinRegistry.registerBlock("red_block", NanbinBlocks.RED_BLOCK);
        NanbinRegistry.registerBlock("yellow_block", NanbinBlocks.YELLOW_BLOCK);
        NanbinRegistry.registerBlock("green_block", NanbinBlocks.GREEN_BLOCK);
        NanbinRegistry.registerBlock("blue_block", NanbinBlocks.BLUE_BLOCK);
        NanbinRegistry.registerBlock("purple_block", NanbinBlocks.PURPLE_BLOCK);
        NanbinRegistry.registerBlock("pink_block", NanbinBlocks.PINK_BLOCK);
        NanbinRegistry.registerBlock("light_red_block", NanbinBlocks.LIGHT_RED_BLOCK);
        NanbinRegistry.registerBlock("light_yellow_block", NanbinBlocks.LIGHT_YELLOW_BLOCK);
        NanbinRegistry.registerBlock("light_green_block", NanbinBlocks.LIGHT_GREEN_BLOCK);
        NanbinRegistry.registerBlock("light_blue_block", NanbinBlocks.LIGHT_BLUE_BLOCK);
        NanbinRegistry.registerBlock("light_purple_block", NanbinBlocks.LIGHT_PURPLE_BLOCK);
        NanbinRegistry.registerBlock("light_pink_block", NanbinBlocks.LIGHT_PINK_BLOCK);
        NanbinRegistry.registerBlock("crt_red_wall_block", NanbinBlocks.CRT_RED_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_yellow_wall_block", NanbinBlocks.CRT_YELLOW_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_green_wall_block", NanbinBlocks.CRT_GREEN_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_blue_wall_block", NanbinBlocks.CRT_BLUE_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_purple_wall_block", NanbinBlocks.CRT_PURPLE_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_pink_wall_block", NanbinBlocks.CRT_PINK_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_gradient_red_wall_block", NanbinBlocks.CRT_GRADIENT_RED_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_gradient_yellow_wall_block", NanbinBlocks.CRT_GRADIENT_YELLOW_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_gradient_green_wall_block", NanbinBlocks.CRT_GRADIENT_GREEN_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_gradient_blue_wall_block", NanbinBlocks.CRT_GRADIENT_BLUE_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_gradient_purple_wall_block", NanbinBlocks.CRT_GRADIENT_PURPLE_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_gradient_pink_wall_block", NanbinBlocks.CRT_GRADIENT_PINK_WALL_BLOCK);
        NanbinRegistry.registerBlock("black_marble", NanbinBlocks.BLACK_MARBLE);
        NanbinRegistry.registerBlock("white_marble", NanbinBlocks.WHITE_MARBLE);
        NanbinRegistry.registerBlock("cement", NanbinBlocks.CEMENT);
        NanbinRegistry.registerBlock("terrazzo", NanbinBlocks.TERRAZZO);
        NanbinRegistry.registerBlock("black_terrazzo", NanbinBlocks.BLACK_TERRAZZO);
        NanbinRegistry.registerBlock("pavement_1", NanbinBlocks.PAVEMENT_1);
        NanbinRegistry.registerBlock("pavement_1_half", NanbinBlocks.PAVEMENT_1_HALF);
        NanbinRegistry.registerBlock("pavement_2", NanbinBlocks.PAVEMENT_2);
        NanbinRegistry.registerBlock("pavement_2_half", NanbinBlocks.PAVEMENT_2_HALF);
        NanbinRegistry.registerBlock("pavement_3", NanbinBlocks.PAVEMENT_3);
        NanbinRegistry.registerBlock("pavement_3_half", NanbinBlocks.PAVEMENT_3_HALF);
        NanbinRegistry.registerBlock("pavement_4", NanbinBlocks.PAVEMENT_4);
        NanbinRegistry.registerBlock("pavement_4_half", NanbinBlocks.PAVEMENT_4_HALF);
        NanbinRegistry.registerBlock("drain_cover", NanbinBlocks.DRAIN_COVER);
        NanbinRegistry.registerBlock("gray_tactile_paving", NanbinBlocks.GRAY_TACTILE_BAVING);
        NanbinRegistry.registerBlock("gray_tactile_paving_half", NanbinBlocks.GRAY_TACTILE_BAVING_HALF);
        NanbinRegistry.registerBlock("gray_tactile_paving_connect", NanbinBlocks.GRAY_TACTILE_BAVING_CONNECT);
        NanbinRegistry.registerBlock("gray_tactile_paving_connect_half", NanbinBlocks.GRAY_TACTILE_BAVING_CONNECT_HALF);
        NanbinRegistry.registerBlock("yellow_tactile_paving", NanbinBlocks.YELLOW_TACTILE_BAVING);
        NanbinRegistry.registerBlock("yellow_tactile_paving_half", NanbinBlocks.YELLOW_TACTILE_BAVING_HALF);
        NanbinRegistry.registerBlock("yellow_tactile_paving_connect", NanbinBlocks.YELLOW_TACTILE_BAVING_CONNECT);
        NanbinRegistry.registerBlock("yellow_tactile_paving_connect_half", NanbinBlocks.YELLOW_TACTILE_BAVING_CONNECT_HALF);

        // 2. Block items: one plain BlockItem per block, appended to the upstream city_building_blocks tab.
        NanbinRegistry.registerBlockItem("white_block", NanbinBlocks.WHITE_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("red_block", NanbinBlocks.RED_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("yellow_block", NanbinBlocks.YELLOW_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("green_block", NanbinBlocks.GREEN_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("blue_block", NanbinBlocks.BLUE_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("purple_block", NanbinBlocks.PURPLE_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pink_block", NanbinBlocks.PINK_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("light_red_block", NanbinBlocks.LIGHT_RED_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("light_yellow_block", NanbinBlocks.LIGHT_YELLOW_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("light_green_block", NanbinBlocks.LIGHT_GREEN_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("light_blue_block", NanbinBlocks.LIGHT_BLUE_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("light_purple_block", NanbinBlocks.LIGHT_PURPLE_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("light_pink_block", NanbinBlocks.LIGHT_PINK_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_red_wall_block", NanbinBlocks.CRT_RED_WALL_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_yellow_wall_block", NanbinBlocks.CRT_YELLOW_WALL_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_green_wall_block", NanbinBlocks.CRT_GREEN_WALL_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_blue_wall_block", NanbinBlocks.CRT_BLUE_WALL_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_purple_wall_block", NanbinBlocks.CRT_PURPLE_WALL_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_pink_wall_block", NanbinBlocks.CRT_PINK_WALL_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_gradient_red_wall_block", NanbinBlocks.CRT_GRADIENT_RED_WALL_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_gradient_yellow_wall_block", NanbinBlocks.CRT_GRADIENT_YELLOW_WALL_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_gradient_green_wall_block", NanbinBlocks.CRT_GRADIENT_GREEN_WALL_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_gradient_blue_wall_block", NanbinBlocks.CRT_GRADIENT_BLUE_WALL_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_gradient_purple_wall_block", NanbinBlocks.CRT_GRADIENT_PURPLE_WALL_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_gradient_pink_wall_block", NanbinBlocks.CRT_GRADIENT_PINK_WALL_BLOCK, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("black_marble", NanbinBlocks.BLACK_MARBLE, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("white_marble", NanbinBlocks.WHITE_MARBLE, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("cement", NanbinBlocks.CEMENT, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("terrazzo", NanbinBlocks.TERRAZZO, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("black_terrazzo", NanbinBlocks.BLACK_TERRAZZO, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_1", NanbinBlocks.PAVEMENT_1, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_1_half", NanbinBlocks.PAVEMENT_1_HALF, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_2", NanbinBlocks.PAVEMENT_2, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_2_half", NanbinBlocks.PAVEMENT_2_HALF, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_3", NanbinBlocks.PAVEMENT_3, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_3_half", NanbinBlocks.PAVEMENT_3_HALF, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_4", NanbinBlocks.PAVEMENT_4, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_4_half", NanbinBlocks.PAVEMENT_4_HALF, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("drain_cover", NanbinBlocks.DRAIN_COVER, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("gray_tactile_paving", NanbinBlocks.GRAY_TACTILE_BAVING, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("gray_tactile_paving_half", NanbinBlocks.GRAY_TACTILE_BAVING_HALF, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("gray_tactile_paving_connect", NanbinBlocks.GRAY_TACTILE_BAVING_CONNECT, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("gray_tactile_paving_connect_half", NanbinBlocks.GRAY_TACTILE_BAVING_CONNECT_HALF, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("yellow_tactile_paving", NanbinBlocks.YELLOW_TACTILE_BAVING, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("yellow_tactile_paving_half", NanbinBlocks.YELLOW_TACTILE_BAVING_HALF, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("yellow_tactile_paving_connect", NanbinBlocks.YELLOW_TACTILE_BAVING_CONNECT, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("yellow_tactile_paving_connect_half", NanbinBlocks.YELLOW_TACTILE_BAVING_CONNECT_HALF, NanbinCreativeTabs.CITY_BUILDING_BLOCKS);

        Init.LOGGER.info("Nanbin: registered 47 migrated static building blocks with block items in creative tab nanbin:city_building_blocks");
    }
}

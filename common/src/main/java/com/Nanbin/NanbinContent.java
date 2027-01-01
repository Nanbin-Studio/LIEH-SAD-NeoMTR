package com.Nanbin;

import com.Nanbin.Init;
import com.Nanbin.Blocks.Blocks;
import com.Nanbin.ItemsGroup.ItemsGroup;
import com.Nanbin.Registry.NanbinRegistry;

/**
 * Entry point for Nanbin's own registry content, called from {@link Init#init()}.
 *
 * <p>Order matters: every block gets its resource key first, then the block items are registered
 * and appended to the creative tab. The tab icon supplier calls {@code get()} on a registry
 * object, which throws if its key has not been assigned yet.</p>
 *
 * <p>This slice registers the 47 static building blocks (upstream {@code com.Nanbin.Blocks.Blocks.Blocks},
 * lines 91-137) and their plain {@code BlockItem}s. The order below is upstream's registry order,
 * which is also the order in which upstream {@code ItemsGroup.CITY_BUILDING_BLOCKS} lists them in
 * the {@code city_building_blocks} tab, so the creative tab shows them in the same order.</p>
 */
public final class NanbinContent {

    private NanbinContent() {
    }

    public static void register() {
        // 1. Blocks first: assign every resource key before any block item / tab icon calls get().
        NanbinRegistry.registerBlock("white_block", Blocks.WHITE_BLOCK);
        NanbinRegistry.registerBlock("red_block", Blocks.RED_BLOCK);
        NanbinRegistry.registerBlock("yellow_block", Blocks.YELLOW_BLOCK);
        NanbinRegistry.registerBlock("green_block", Blocks.GREEN_BLOCK);
        NanbinRegistry.registerBlock("blue_block", Blocks.BLUE_BLOCK);
        NanbinRegistry.registerBlock("purple_block", Blocks.PURPLE_BLOCK);
        NanbinRegistry.registerBlock("pink_block", Blocks.PINK_BLOCK);
        NanbinRegistry.registerBlock("light_red_block", Blocks.LIGHT_RED_BLOCK);
        NanbinRegistry.registerBlock("light_yellow_block", Blocks.LIGHT_YELLOW_BLOCK);
        NanbinRegistry.registerBlock("light_green_block", Blocks.LIGHT_GREEN_BLOCK);
        NanbinRegistry.registerBlock("light_blue_block", Blocks.LIGHT_BLUE_BLOCK);
        NanbinRegistry.registerBlock("light_purple_block", Blocks.LIGHT_PURPLE_BLOCK);
        NanbinRegistry.registerBlock("light_pink_block", Blocks.LIGHT_PINK_BLOCK);
        NanbinRegistry.registerBlock("crt_red_wall_block", Blocks.CRT_RED_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_yellow_wall_block", Blocks.CRT_YELLOW_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_green_wall_block", Blocks.CRT_GREEN_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_blue_wall_block", Blocks.CRT_BLUE_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_purple_wall_block", Blocks.CRT_PURPLE_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_pink_wall_block", Blocks.CRT_PINK_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_gradient_red_wall_block", Blocks.CRT_GRADIENT_RED_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_gradient_yellow_wall_block", Blocks.CRT_GRADIENT_YELLOW_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_gradient_green_wall_block", Blocks.CRT_GRADIENT_GREEN_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_gradient_blue_wall_block", Blocks.CRT_GRADIENT_BLUE_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_gradient_purple_wall_block", Blocks.CRT_GRADIENT_PURPLE_WALL_BLOCK);
        NanbinRegistry.registerBlock("crt_gradient_pink_wall_block", Blocks.CRT_GRADIENT_PINK_WALL_BLOCK);
        NanbinRegistry.registerBlock("black_marble", Blocks.BLACK_MARBLE);
        NanbinRegistry.registerBlock("white_marble", Blocks.WHITE_MARBLE);
        NanbinRegistry.registerBlock("cement", Blocks.CEMENT);
        NanbinRegistry.registerBlock("terrazzo", Blocks.TERRAZZO);
        NanbinRegistry.registerBlock("black_terrazzo", Blocks.BLACK_TERRAZZO);
        NanbinRegistry.registerBlock("pavement_1", Blocks.PAVEMENT_1);
        NanbinRegistry.registerBlock("pavement_1_half", Blocks.PAVEMENT_1_HALF);
        NanbinRegistry.registerBlock("pavement_2", Blocks.PAVEMENT_2);
        NanbinRegistry.registerBlock("pavement_2_half", Blocks.PAVEMENT_2_HALF);
        NanbinRegistry.registerBlock("pavement_3", Blocks.PAVEMENT_3);
        NanbinRegistry.registerBlock("pavement_3_half", Blocks.PAVEMENT_3_HALF);
        NanbinRegistry.registerBlock("pavement_4", Blocks.PAVEMENT_4);
        NanbinRegistry.registerBlock("pavement_4_half", Blocks.PAVEMENT_4_HALF);
        NanbinRegistry.registerBlock("drain_cover", Blocks.DRAIN_COVER);
        NanbinRegistry.registerBlock("gray_tactile_paving", Blocks.GRAY_TACTILE_BAVING);
        NanbinRegistry.registerBlock("gray_tactile_paving_half", Blocks.GRAY_TACTILE_BAVING_HALF);
        NanbinRegistry.registerBlock("gray_tactile_paving_connect", Blocks.GRAY_TACTILE_BAVING_CONNECT);
        NanbinRegistry.registerBlock("gray_tactile_paving_connect_half", Blocks.GRAY_TACTILE_BAVING_CONNECT_HALF);
        NanbinRegistry.registerBlock("yellow_tactile_paving", Blocks.YELLOW_TACTILE_BAVING);
        NanbinRegistry.registerBlock("yellow_tactile_paving_half", Blocks.YELLOW_TACTILE_BAVING_HALF);
        NanbinRegistry.registerBlock("yellow_tactile_paving_connect", Blocks.YELLOW_TACTILE_BAVING_CONNECT);
        NanbinRegistry.registerBlock("yellow_tactile_paving_connect_half", Blocks.YELLOW_TACTILE_BAVING_CONNECT_HALF);

        // 2. Block items: one plain BlockItem per block, appended to the upstream city_building_blocks tab.
        NanbinRegistry.registerBlockItem("white_block", Blocks.WHITE_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("red_block", Blocks.RED_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("yellow_block", Blocks.YELLOW_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("green_block", Blocks.GREEN_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("blue_block", Blocks.BLUE_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("purple_block", Blocks.PURPLE_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pink_block", Blocks.PINK_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("light_red_block", Blocks.LIGHT_RED_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("light_yellow_block", Blocks.LIGHT_YELLOW_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("light_green_block", Blocks.LIGHT_GREEN_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("light_blue_block", Blocks.LIGHT_BLUE_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("light_purple_block", Blocks.LIGHT_PURPLE_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("light_pink_block", Blocks.LIGHT_PINK_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_red_wall_block", Blocks.CRT_RED_WALL_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_yellow_wall_block", Blocks.CRT_YELLOW_WALL_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_green_wall_block", Blocks.CRT_GREEN_WALL_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_blue_wall_block", Blocks.CRT_BLUE_WALL_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_purple_wall_block", Blocks.CRT_PURPLE_WALL_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_pink_wall_block", Blocks.CRT_PINK_WALL_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_gradient_red_wall_block", Blocks.CRT_GRADIENT_RED_WALL_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_gradient_yellow_wall_block", Blocks.CRT_GRADIENT_YELLOW_WALL_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_gradient_green_wall_block", Blocks.CRT_GRADIENT_GREEN_WALL_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_gradient_blue_wall_block", Blocks.CRT_GRADIENT_BLUE_WALL_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_gradient_purple_wall_block", Blocks.CRT_GRADIENT_PURPLE_WALL_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("crt_gradient_pink_wall_block", Blocks.CRT_GRADIENT_PINK_WALL_BLOCK, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("black_marble", Blocks.BLACK_MARBLE, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("white_marble", Blocks.WHITE_MARBLE, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("cement", Blocks.CEMENT, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("terrazzo", Blocks.TERRAZZO, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("black_terrazzo", Blocks.BLACK_TERRAZZO, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_1", Blocks.PAVEMENT_1, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_1_half", Blocks.PAVEMENT_1_HALF, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_2", Blocks.PAVEMENT_2, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_2_half", Blocks.PAVEMENT_2_HALF, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_3", Blocks.PAVEMENT_3, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_3_half", Blocks.PAVEMENT_3_HALF, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_4", Blocks.PAVEMENT_4, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("pavement_4_half", Blocks.PAVEMENT_4_HALF, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("drain_cover", Blocks.DRAIN_COVER, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("gray_tactile_paving", Blocks.GRAY_TACTILE_BAVING, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("gray_tactile_paving_half", Blocks.GRAY_TACTILE_BAVING_HALF, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("gray_tactile_paving_connect", Blocks.GRAY_TACTILE_BAVING_CONNECT, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("gray_tactile_paving_connect_half", Blocks.GRAY_TACTILE_BAVING_CONNECT_HALF, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("yellow_tactile_paving", Blocks.YELLOW_TACTILE_BAVING, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("yellow_tactile_paving_half", Blocks.YELLOW_TACTILE_BAVING_HALF, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("yellow_tactile_paving_connect", Blocks.YELLOW_TACTILE_BAVING_CONNECT, ItemsGroup.CITY_BUILDING_BLOCKS);
        NanbinRegistry.registerBlockItem("yellow_tactile_paving_connect_half", Blocks.YELLOW_TACTILE_BAVING_CONNECT_HALF, ItemsGroup.CITY_BUILDING_BLOCKS);

        Init.LOGGER.info("Nanbin: registered 47 migrated static building blocks with block items in creative tab nanbin:city_building_blocks");
    }
}

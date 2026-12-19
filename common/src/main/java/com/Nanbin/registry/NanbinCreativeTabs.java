package com.Nanbin.registry;

import com.Nanbin.Init;
import mtr.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

/**
 * Nanbin creative tabs.
 *
 * <p>Only the upstream {@code city_building_blocks} tab is registered in this slice because it is
 * the tab that contains the 47 migrated static building blocks. Upstream registers five tabs in
 * {@code com.Nanbin.ItemsGroup.ItemsGroup}; {@code using_station_building_blocks},
 * {@code using_railway_build}, {@code crt_building_blocks} and {@code nrt_building_blocks}
 * stay pending until their items are migrated.</p>
 *
 * <p>Membership is driven by {@link NanbinContent}: each {@code registerBlockItem} call appends
 * one block item to this tab (Fabric: one {@code CreativeModeTabEvents.MODIFY_OUTPUT_ALL} entry),
 * in the same order as upstream {@code ItemsGroup.CITY_BUILDING_BLOCKS}. Upstream lists
 * {@code bus_ticket_processor}, {@code bluefence}, {@code greenfence}, {@code metalfence} before
 * the building blocks and {@code road_name_block} after them; those belong to other slices and are
 * not registered here.</p>
 *
 * <p>Text key produced by the shared MTR wrapper: {@code itemGroup.nanbin.city_building_blocks}
 * (already present in all nine {@code assets/nanbin/lang} files, identical to upstream).</p>
 *
 * <p>Icon: same as upstream, {@code Items.LIGHT_GREEN_BLOCK}, i.e. the block item of
 * {@code nanbin:light_green_block}. That block is part of this slice and its model chain
 * ({@code nanbin:item/light_green_block} → {@code nanbin:block/light_green_block} →
 * {@code nanbin:block/light_green}) resolves to a texture present in the workspace, so the earlier
 * temporary {@code WHITE_BLOCK} icon is no longer needed.</p>
 */
public final class NanbinCreativeTabs {

    private NanbinCreativeTabs() {
    }

    public static final CreativeModeTabs.Wrapper CITY_BUILDING_BLOCKS = new CreativeModeTabs.Wrapper(
            Init.id("city_building_blocks"),
            () -> new ItemStack(NanbinBlocks.LIGHT_GREEN_BLOCK.get())
    );
}

package com.Nanbin.ItemsGroup;

import com.Nanbin.Init;
import mtr.CreativeModeTabs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import com.Nanbin.Registry.NanbinRegistry;

/** Upstream ItemsGroup ordering is independent of the order in which features register items. */
public final class ItemsGroup {
    private ItemsGroup() {}

    public static final CreativeModeTabs.Wrapper CITY_BUILDING_BLOCKS = tab("city_building_blocks", "light_green_block");
    public static final CreativeModeTabs.Wrapper USING_STATION_BUILDING_BLOCKS = tab("using_station_building_blocks", "logo");
    public static final CreativeModeTabs.Wrapper USING_RAILWAY_BUILD = new CreativeModeTabs.Wrapper(
            Init.id("using_railway_build"), () -> new ItemStack(mtr.Items.RAIL_CONNECTOR_300_ONE_WAY.get()));
    public static final CreativeModeTabs.Wrapper CRT = tab("crt_building_blocks", "crt_logo");
    public static final CreativeModeTabs.Wrapper NRT = tab("nrt_building_blocks", "nrt_barrier_exit_1");

    private static CreativeModeTabs.Wrapper tab(String path, String icon) {
        return new CreativeModeTabs.Wrapper(Init.id(path), () -> stack(icon));
    }

    private static ItemStack stack(String path) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Init.id(path)));
    }

    // Resolve after registry freeze, creating fresh stacks for every creative inventory rebuild.
    private static void contents(CreativeModeTabs.Wrapper tab, String... paths) {
        NanbinRegistry.registerTabContents(tab, () -> Arrays.stream(paths).map(ItemsGroup::stack).toList());
    }

    static {
        contents(CITY_BUILDING_BLOCKS,
                "bus_ticket_processor", "bluefence", "greenfence", "metalfence",
                "white_block", "red_block", "yellow_block", "green_block", "blue_block", "purple_block", "pink_block",
                "light_red_block", "light_yellow_block", "light_green_block", "light_blue_block", "light_purple_block", "light_pink_block",
                "crt_red_wall_block", "crt_yellow_wall_block", "crt_green_wall_block", "crt_blue_wall_block", "crt_purple_wall_block", "crt_pink_wall_block",
                "crt_gradient_red_wall_block", "crt_gradient_yellow_wall_block", "crt_gradient_green_wall_block",
                "crt_gradient_blue_wall_block", "crt_gradient_purple_wall_block", "crt_gradient_pink_wall_block",
                "black_marble", "white_marble", "cement", "terrazzo", "black_terrazzo",
                "pavement_1", "pavement_1_half", "pavement_2", "pavement_2_half", "pavement_3", "pavement_3_half", "pavement_4", "pavement_4_half", "drain_cover",
                "gray_tactile_paving", "gray_tactile_paving_half", "gray_tactile_paving_connect", "gray_tactile_paving_connect_half",
                "yellow_tactile_paving", "yellow_tactile_paving_half", "yellow_tactile_paving_connect", "yellow_tactile_paving_connect_half", "road_name_block");
        contents(USING_STATION_BUILDING_BLOCKS,
                "logo", "ceiling", "ceiling_2", "ceiling_overhead", "ceiling_overhead_2", "station_color_ceiling", "station_color_ceiling_2",
                "ceiling_light", "ceiling_light_2", "psd_top", "ordinary_station_name");
        contents(USING_RAILWAY_BUILD,
                "behavioral_block", "behavioral_block_90", "soundproofnet_top", "soundproofnet_top_2", "soundproofnet_glass",
                "soundproofnet_glass_2", "soundproofnet_base", "soundproofnet", "soundproofnet_up");
        contents(CRT,
                "crt_logo", "crt_platform", "crt_barrier_entrance_1", "crt_barrier_exit_1", "crt_barrier_entrance_2", "crt_barrier_exit_2",
                "crt_barrier_entrance_3", "crt_barrier_exit_3", "crt_ticket_machine_1", "crt_ticket_machine_2", "crt_escalator",
                "crt_station_info_1", "crt_station_info_1_double", "crt_old_wall_1", "crt_old_wall_2", "crt_fence_1", "crt_fence_8",
                "crt_fence_9", "crt_fence_10", "crt_fence_ticket", "crt_fence_ticket_flipped", "crt_lift_tips", "crt_lift_tips_2", "crt_lift_tips_3",
                "crt_psd_cab_door", "crt_apg_cab_door_old", "crt_apg_cab_fence_old", "crt_apg_cab_fence_old_connect",
                "crt_apg_door_1", "crt_apg_glass_1", "crt_apg_glass_end_1", "crt_apg_door_2", "crt_apg_glass_2", "crt_apg_glass_end_2",
                "crt_rigid_catenary_1", "crt_temp_fence_1", "crt_fence_lift_tips_1", "crt_station_name_1", "crt_station_name_2", "crt_railway_sign_pole",
                "crt_railway_sign_3_even", "crt_railway_sign_3_odd", "crt_railway_sign_4_even", "crt_railway_sign_4_odd",
                "crt_railway_sign_5_even", "crt_railway_sign_5_odd", "crt_railway_sign_6_even", "crt_railway_sign_6_odd",
                "crt_railway_sign_7_even", "crt_railway_sign_7_odd", "crt_railway_sign_8_even", "crt_railway_sign_8_odd",
                "crt_railway_sign_9_even", "crt_railway_sign_9_odd", "crt_railway_sign_10_even", "crt_railway_sign_10_odd",
                "crt_railway_sign_11_even", "crt_railway_sign_11_odd", "crt_railway_sign_wall_1", "crt_railway_sign_wall_2",
                "crt_psd_door_1", "crt_psd_glass_1", "crt_psd_glass_end_1", "crt_psd_top_1", "crt_ticket_display_1");
        contents(NRT, "nrt_barrier_entrance_1", "nrt_barrier_exit_1");
        // The two alternate cab doors and the ticket display pole are intentionally hidden upstream.
        contents(CreativeModeTabs.CORE, "phone");
    }
}

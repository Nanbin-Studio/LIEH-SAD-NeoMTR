package com.Nanbin.client.Registry;

import mtr.RegistryClient;
import com.Nanbin.Blocks.Blocks;

/**
 * Client-only initialisation for the Nanbin station slice.
 *
 * <p>Upstream ({@code com.Nanbin.client.Registry.BlockColor}) registered station-colour block
 * colour providers for {@code crt_old_wall_1}, {@code crt_old_wall_2},
 * {@code station_color_ceiling} and {@code station_color_ceiling_2}. On 26.3 the same hook is
 * {@link RegistryClient#registerBlockColors(java.util.function.Supplier)}; it is called here
 * with the same four blocks, in the same order.</p>
 *
 * <p><b>Must be called on the client only</b> (e.g. next to {@code MTRClient.init()}), and
 * only after {@link StationContent#register()} has run. It is safe to omit on dedicated
 * servers; it does not touch world logic.</p>
 */
public final class StationClient {

    private StationClient() {
    }

    public static void init() {
        RegistryClient.registerBlockColors(Blocks.CRT_OLD_WALL_1);
        RegistryClient.registerBlockColors(Blocks.CRT_OLD_WALL_2);
        RegistryClient.registerBlockColors(Blocks.STATION_COLOR_CEILING);
        RegistryClient.registerBlockColors(Blocks.STATION_COLOR_CEILING_2);
    }
}

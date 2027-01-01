package com.Nanbin.Registry.RegBlock;

import mtr.mappings.BlockMapper;

/**
 * Port of upstream {@code com.Nanbin.Registry.RegBlock.BlockStationColor} (1.20.1+mtr3):
 * a plain full cube used by {@code crt_old_wall_1} / {@code crt_old_wall_2}.
 *
 * <p>Upstream's {@code appendTooltip} (key {@code tooltip.mtr.station_color}) is provided by
 * {@link ItemStationEnchantedBlock} on 26.3. The station-colour tint is registered client-side
 * in {@link StationClient#init()}.</p>
 */
public class BlockStationColor extends BlockMapper {

    public BlockStationColor(Properties properties) {
        super(properties);
    }
}

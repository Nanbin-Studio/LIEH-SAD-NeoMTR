package com.Nanbin.station;

import mtr.BrandNewEpicRegistryObject;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Block registry objects for the Nanbin station slice (ceilings, CRT platform, old walls).
 *
 * <p>Upstream (branch {@code 1.20.1+mtr3}, {@code com.Nanbin.Blocks.Blocks}) registered these
 * blocks as follows; the Yarn -> 26.3 property names follow the same mapping already used by
 * the existing Nanbin slice ({@code requiresTool} -> {@code requiresCorrectToolForDrops},
 * {@code nonOpaque} -> {@code noOcclusion}, {@code luminance} -> {@code lightLevel}):</p>
 * <ul>
 *   <li>{@code ceiling}, {@code ceiling_2}, {@code ceiling_overhead}, {@code ceiling_overhead_2}:
 *       {@code new BlockCeiling(mapColor(IRON_GRAY).requiresTool())}</li>
 *   <li>{@code station_color_ceiling}, {@code station_color_ceiling_2}:
 *       {@code new BlockStationColorCeiling(mapColor(IRON_GRAY).requiresTool())}</li>
 *   <li>{@code ceiling_light}, {@code ceiling_light_2}:
 *       {@code new BlockCeilingLight(mapColor(IRON_GRAY).requiresTool().nonOpaque().luminance(state -> 13))}</li>
 *   <li>{@code crt_platform}: {@code new BlockCRTPlatform(mapColor(IRON_GRAY).requiresTool(), true)}</li>
 *   <li>{@code crt_old_wall_1}, {@code crt_old_wall_2}: {@code new BlockStationColor(mapColor(CLEAR))}
 *       (no {@code requiresTool})</li>
 * </ul>
 *
 * <p>Yarn {@code MapColor.IRON_GRAY} is {@link MapColor#METAL} and Yarn {@code MapColor.CLEAR}
 * is {@link MapColor#NONE} in the 26.3 mapping. No strength/destroy time is added, exactly like
 * upstream (the upstream settings never called {@code strength}).</p>
 */
public final class StationBlocks {

    private StationBlocks() {
    }

    public static final BrandNewEpicRegistryObject<Block> CEILING = createCeiling();
    public static final BrandNewEpicRegistryObject<Block> CEILING_2 = createCeiling();
    public static final BrandNewEpicRegistryObject<Block> CEILING_OVERHEAD = createCeiling();
    public static final BrandNewEpicRegistryObject<Block> CEILING_OVERHEAD_2 = createCeiling();
    public static final BrandNewEpicRegistryObject<Block> STATION_COLOR_CEILING = createStationColorCeiling();
    public static final BrandNewEpicRegistryObject<Block> STATION_COLOR_CEILING_2 = createStationColorCeiling();
    public static final BrandNewEpicRegistryObject<Block> CEILING_LIGHT = createCeilingLight();
    public static final BrandNewEpicRegistryObject<Block> CEILING_LIGHT_2 = createCeilingLight();
    public static final BrandNewEpicRegistryObject<Block> CRT_PLATFORM = new BrandNewEpicRegistryObject<>(resourceKey ->
            new BlockCRTPlatform(BlockBehaviour.Properties.of()
                    .setId(resourceKey)
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops(), true));
    public static final BrandNewEpicRegistryObject<Block> CRT_OLD_WALL_1 = createOldWall();
    public static final BrandNewEpicRegistryObject<Block> CRT_OLD_WALL_2 = createOldWall();

    private static BrandNewEpicRegistryObject<Block> createCeiling() {
        return new BrandNewEpicRegistryObject<>(resourceKey -> new BlockCeiling(
                BlockBehaviour.Properties.of()
                        .setId(resourceKey)
                        .mapColor(MapColor.METAL)
                        .requiresCorrectToolForDrops()
        ));
    }

    private static BrandNewEpicRegistryObject<Block> createStationColorCeiling() {
        return new BrandNewEpicRegistryObject<>(resourceKey -> new BlockStationColorCeiling(
                BlockBehaviour.Properties.of()
                        .setId(resourceKey)
                        .mapColor(MapColor.METAL)
                        .requiresCorrectToolForDrops()
        ));
    }

    private static BrandNewEpicRegistryObject<Block> createCeilingLight() {
        return new BrandNewEpicRegistryObject<>(resourceKey -> new BlockCeilingLight(
                BlockBehaviour.Properties.of()
                        .setId(resourceKey)
                        .mapColor(MapColor.METAL)
                        .requiresCorrectToolForDrops()
                        .noOcclusion()
                        .lightLevel(state -> 13)
        ));
    }

    private static BrandNewEpicRegistryObject<Block> createOldWall() {
        return new BrandNewEpicRegistryObject<>(resourceKey -> new BlockStationColor(
                BlockBehaviour.Properties.of()
                        .setId(resourceKey)
                        .mapColor(MapColor.NONE)
        ));
    }
}

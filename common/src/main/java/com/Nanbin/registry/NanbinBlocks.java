package com.Nanbin.registry;

import mtr.BrandNewEpicRegistryObject;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * Nanbin block registry entries: the 47 static building blocks of upstream
 * {@code com.Nanbin.Blocks.Blocks} (1.20.1+mtr3, commit {@code fee20ea}), lines 91-137.
 *
 * <p>Upstream registered every one of them with a settings object built from
 * {@code AbstractBlock.Settings.create().mapColor(...).requiresTool()}; only the block class and
 * (for {@code drain_cover}) the map colour differ. The 26.x equivalents are
 * {@link BlockBehaviour.Properties#of()}, {@code mapColor(MapColor.STONE)} (Yarn
 * {@code MapColor.STONE_GRAY}; Yarn {@code MapColor.IRON_GRAY} → {@link MapColor#METAL}) and
 * {@code requiresCorrectToolForDrops()} (Yarn {@code requiresTool()}). Strength / explosion
 * resistance are left at their defaults, exactly like upstream.</p>
 *
 * <p>Block classes, by upstream line:</p>
 * <ul>
 *     <li>{@code new Block(...)} → {@link #createPlainCube()} (36 entries)</li>
 *     <li>{@code new SlabBlock(...)} → {@link #createSlab()} (7 entries)</li>
 *     <li>{@code new BlockFacingBlock(...)} → {@link #createFacingCube()} (2 entries, see
 *         {@link BlockFacingBlock})</li>
 *     <li>{@code new BlockFacingSlabBlock(...)} → {@link #createFacingSlab()} (2 entries, see
 *         {@link BlockFacingSlabBlock})</li>
 * </ul>
 *
 * <p>Field names keep upstream's names minus the redundant {@code NANBIN_} prefix (as the first
 * slice already did for {@code WHITE_BLOCK}/{@code RED_BLOCK}/{@code WHITE_MARBLE}); upstream's
 * {@code *_TACTILE_BAVING*} spelling is kept on the constants while the registry ids use
 * {@code *_tactile_paving*}.</p>
 */
public final class NanbinBlocks {

    private NanbinBlocks() {
    }

    // ---- Plain cubes: new Block(STONE properties (MapColor.STONE)) ---------------------------------

    /** Upstream line 91: {@code NANBIN_WHITE_BLOCK} → {@code nanbin:white_block}. */
    public static final BrandNewEpicRegistryObject<Block> WHITE_BLOCK = createPlainCube();
    /** Upstream line 92: {@code NANBIN_RED_BLOCK} → {@code nanbin:red_block}. */
    public static final BrandNewEpicRegistryObject<Block> RED_BLOCK = createPlainCube();
    /** Upstream line 93: {@code NANBIN_YELLOW_BLOCK} → {@code nanbin:yellow_block}. */
    public static final BrandNewEpicRegistryObject<Block> YELLOW_BLOCK = createPlainCube();
    /** Upstream line 94: {@code NANBIN_GREEN_BLOCK} → {@code nanbin:green_block}. */
    public static final BrandNewEpicRegistryObject<Block> GREEN_BLOCK = createPlainCube();
    /** Upstream line 95: {@code NANBIN_BLUE_BLOCK} → {@code nanbin:blue_block}. */
    public static final BrandNewEpicRegistryObject<Block> BLUE_BLOCK = createPlainCube();
    /** Upstream line 96: {@code NANBIN_PURPLE_BLOCK} → {@code nanbin:purple_block}. */
    public static final BrandNewEpicRegistryObject<Block> PURPLE_BLOCK = createPlainCube();
    /** Upstream line 97: {@code NANBIN_PINK_BLOCK} → {@code nanbin:pink_block}. */
    public static final BrandNewEpicRegistryObject<Block> PINK_BLOCK = createPlainCube();
    /** Upstream line 98: {@code LIGHT_RED_BLOCK} → {@code nanbin:light_red_block}. */
    public static final BrandNewEpicRegistryObject<Block> LIGHT_RED_BLOCK = createPlainCube();
    /** Upstream line 99: {@code LIGHT_YELLOW_BLOCK} → {@code nanbin:light_yellow_block}. */
    public static final BrandNewEpicRegistryObject<Block> LIGHT_YELLOW_BLOCK = createPlainCube();
    /** Upstream line 100: {@code LIGHT_GREEN_BLOCK} → {@code nanbin:light_green_block}. */
    public static final BrandNewEpicRegistryObject<Block> LIGHT_GREEN_BLOCK = createPlainCube();
    /** Upstream line 101: {@code LIGHT_BLUE_BLOCK} → {@code nanbin:light_blue_block}. */
    public static final BrandNewEpicRegistryObject<Block> LIGHT_BLUE_BLOCK = createPlainCube();
    /** Upstream line 102: {@code LIGHT_PURPLE_BLOCK} → {@code nanbin:light_purple_block}. */
    public static final BrandNewEpicRegistryObject<Block> LIGHT_PURPLE_BLOCK = createPlainCube();
    /** Upstream line 103: {@code LIGHT_PINK_BLOCK} → {@code nanbin:light_pink_block}. */
    public static final BrandNewEpicRegistryObject<Block> LIGHT_PINK_BLOCK = createPlainCube();
    /** Upstream line 104: {@code CRT_RED_WALL_BLOCK} → {@code nanbin:crt_red_wall_block}. */
    public static final BrandNewEpicRegistryObject<Block> CRT_RED_WALL_BLOCK = createPlainCube();
    /** Upstream line 105: {@code CRT_YELLOW_WALL_BLOCK} → {@code nanbin:crt_yellow_wall_block}. */
    public static final BrandNewEpicRegistryObject<Block> CRT_YELLOW_WALL_BLOCK = createPlainCube();
    /** Upstream line 106: {@code CRT_GREEN_WALL_BLOCK} → {@code nanbin:crt_green_wall_block}. */
    public static final BrandNewEpicRegistryObject<Block> CRT_GREEN_WALL_BLOCK = createPlainCube();
    /** Upstream line 107: {@code CRT_BLUE_WALL_BLOCK} → {@code nanbin:crt_blue_wall_block}. */
    public static final BrandNewEpicRegistryObject<Block> CRT_BLUE_WALL_BLOCK = createPlainCube();
    /** Upstream line 108: {@code CRT_PURPLE_WALL_BLOCK} → {@code nanbin:crt_purple_wall_block}. */
    public static final BrandNewEpicRegistryObject<Block> CRT_PURPLE_WALL_BLOCK = createPlainCube();
    /** Upstream line 109: {@code CRT_PINK_WALL_BLOCK} → {@code nanbin:crt_pink_wall_block}. */
    public static final BrandNewEpicRegistryObject<Block> CRT_PINK_WALL_BLOCK = createPlainCube();
    /** Upstream line 110: {@code CRT_GRADIENT_RED_WALL_BLOCK} → {@code nanbin:crt_gradient_red_wall_block}. */
    public static final BrandNewEpicRegistryObject<Block> CRT_GRADIENT_RED_WALL_BLOCK = createPlainCube();
    /** Upstream line 111: {@code CRT_GRADIENT_YELLOW_WALL_BLOCK} → {@code nanbin:crt_gradient_yellow_wall_block}. */
    public static final BrandNewEpicRegistryObject<Block> CRT_GRADIENT_YELLOW_WALL_BLOCK = createPlainCube();
    /** Upstream line 112: {@code CRT_GRADIENT_GREEN_WALL_BLOCK} → {@code nanbin:crt_gradient_green_wall_block}. */
    public static final BrandNewEpicRegistryObject<Block> CRT_GRADIENT_GREEN_WALL_BLOCK = createPlainCube();
    /** Upstream line 113: {@code CRT_GRADIENT_BLUE_WALL_BLOCK} → {@code nanbin:crt_gradient_blue_wall_block}. */
    public static final BrandNewEpicRegistryObject<Block> CRT_GRADIENT_BLUE_WALL_BLOCK = createPlainCube();
    /** Upstream line 114: {@code CRT_GRADIENT_PURPLE_WALL_BLOCK} → {@code nanbin:crt_gradient_purple_wall_block}. */
    public static final BrandNewEpicRegistryObject<Block> CRT_GRADIENT_PURPLE_WALL_BLOCK = createPlainCube();
    /** Upstream line 115: {@code CRT_GRADIENT_PINK_WALL_BLOCK} → {@code nanbin:crt_gradient_pink_wall_block}. */
    public static final BrandNewEpicRegistryObject<Block> CRT_GRADIENT_PINK_WALL_BLOCK = createPlainCube();
    /** Upstream line 116: {@code BLACK_MARBLE} → {@code nanbin:black_marble}. */
    public static final BrandNewEpicRegistryObject<Block> BLACK_MARBLE = createPlainCube();
    /** Upstream line 117: {@code WHITE_MARBLE} → {@code nanbin:white_marble}. */
    public static final BrandNewEpicRegistryObject<Block> WHITE_MARBLE = createPlainCube();
    /** Upstream line 118: {@code CEMENT} → {@code nanbin:cement}. */
    public static final BrandNewEpicRegistryObject<Block> CEMENT = createPlainCube();
    /** Upstream line 119: {@code TERRAZZO} → {@code nanbin:terrazzo}. */
    public static final BrandNewEpicRegistryObject<Block> TERRAZZO = createPlainCube();
    /** Upstream line 120: {@code BLACK_TERRAZZO} → {@code nanbin:black_terrazzo}. */
    public static final BrandNewEpicRegistryObject<Block> BLACK_TERRAZZO = createPlainCube();
    /** Upstream line 121: {@code PAVEMENT_1} → {@code nanbin:pavement_1}. */
    public static final BrandNewEpicRegistryObject<Block> PAVEMENT_1 = createPlainCube();
    /** Upstream line 123: {@code PAVEMENT_2} → {@code nanbin:pavement_2}. */
    public static final BrandNewEpicRegistryObject<Block> PAVEMENT_2 = createPlainCube();
    /** Upstream line 125: {@code PAVEMENT_3} → {@code nanbin:pavement_3}. */
    public static final BrandNewEpicRegistryObject<Block> PAVEMENT_3 = createPlainCube();
    /** Upstream line 127: {@code PAVEMENT_4} → {@code nanbin:pavement_4}. */
    public static final BrandNewEpicRegistryObject<Block> PAVEMENT_4 = createPlainCube();
    /** Upstream line 132: {@code GRAY_TACTILE_BAVING_CONNECT} → {@code nanbin:gray_tactile_paving_connect}. */
    public static final BrandNewEpicRegistryObject<Block> GRAY_TACTILE_BAVING_CONNECT = createPlainCube();
    /** Upstream line 136: {@code YELLOW_TACTILE_BAVING_CONNECT} → {@code nanbin:yellow_tactile_paving_connect}. */
    public static final BrandNewEpicRegistryObject<Block> YELLOW_TACTILE_BAVING_CONNECT = createPlainCube();

    // ---- Plain slabs: new SlabBlock(STONE properties) ----------------------------------------------

    /** Upstream line 122: {@code PAVEMENT_1_HALF} → {@code nanbin:pavement_1_half}. */
    public static final BrandNewEpicRegistryObject<Block> PAVEMENT_1_HALF = createSlab();
    /** Upstream line 124: {@code PAVEMENT_2_HALF} → {@code nanbin:pavement_2_half}. */
    public static final BrandNewEpicRegistryObject<Block> PAVEMENT_2_HALF = createSlab();
    /** Upstream line 126: {@code PAVEMENT_3_HALF} → {@code nanbin:pavement_3_half}. */
    public static final BrandNewEpicRegistryObject<Block> PAVEMENT_3_HALF = createSlab();
    /** Upstream line 128: {@code PAVEMENT_4_HALF} → {@code nanbin:pavement_4_half}. */
    public static final BrandNewEpicRegistryObject<Block> PAVEMENT_4_HALF = createSlab();
    /** Upstream line 129: {@code DRAIN_COVER} → {@code nanbin:drain_cover}; the only one with {@code MapColor.IRON_GRAY} → {@link MapColor#METAL}. */
    public static final BrandNewEpicRegistryObject<Block> DRAIN_COVER = createMetalSlab();
    /** Upstream line 133: {@code GRAY_TACTILE_BAVING_CONNECT_HALF} → {@code nanbin:gray_tactile_paving_connect_half}. */
    public static final BrandNewEpicRegistryObject<Block> GRAY_TACTILE_BAVING_CONNECT_HALF = createSlab();
    /** Upstream line 137: {@code YELLOW_TACTILE_BAVING_CONNECT_HALF} → {@code nanbin:yellow_tactile_paving_connect_half}. */
    public static final BrandNewEpicRegistryObject<Block> YELLOW_TACTILE_BAVING_CONNECT_HALF = createSlab();

    // ---- Facing cubes: new BlockFacingBlock(STONE properties) --------------------------------------

    /** Upstream line 130: {@code GRAY_TACTILE_BAVING} → {@code nanbin:gray_tactile_paving}. */
    public static final BrandNewEpicRegistryObject<Block> GRAY_TACTILE_BAVING = createFacingCube();
    /** Upstream line 134: {@code YELLOW_TACTILE_BAVING} → {@code nanbin:yellow_tactile_paving}. */
    public static final BrandNewEpicRegistryObject<Block> YELLOW_TACTILE_BAVING = createFacingCube();

    // ---- Facing slabs: new BlockFacingSlabBlock(STONE properties) ---------------------------------

    /** Upstream line 131: {@code GRAY_TACTILE_BAVING_HALF} → {@code nanbin:gray_tactile_paving_half}. */
    public static final BrandNewEpicRegistryObject<Block> GRAY_TACTILE_BAVING_HALF = createFacingSlab();
    /** Upstream line 135: {@code YELLOW_TACTILE_BAVING_HALF} → {@code nanbin:yellow_tactile_paving_half}. */
    public static final BrandNewEpicRegistryObject<Block> YELLOW_TACTILE_BAVING_HALF = createFacingSlab();

    private static BlockBehaviour.Properties stoneProperties(ResourceKey<Block> resourceKey) {
        return BlockBehaviour.Properties.of()
                .setId(resourceKey)
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops();
    }

    private static BrandNewEpicRegistryObject<Block> createPlainCube() {
        return new BrandNewEpicRegistryObject<>(resourceKey -> new Block(stoneProperties(resourceKey)));
    }

    private static BrandNewEpicRegistryObject<Block> createSlab() {
        return new BrandNewEpicRegistryObject<>(resourceKey -> new SlabBlock(stoneProperties(resourceKey)));
    }

    private static BrandNewEpicRegistryObject<Block> createMetalSlab() {
        return new BrandNewEpicRegistryObject<>(resourceKey -> new SlabBlock(
                BlockBehaviour.Properties.of()
                        .setId(resourceKey)
                        .mapColor(MapColor.METAL)
                        .requiresCorrectToolForDrops()
        ));
    }

    private static BrandNewEpicRegistryObject<Block> createFacingCube() {
        // Upstream BlockFacingBlock#getPistonBehavior → PistonBehavior.PUSH_ONLY; 26.3 carries the
        // reaction in the properties (PushReaction.PUSH == Yarn PUSH_ONLY).
        return new BrandNewEpicRegistryObject<>(resourceKey -> new BlockFacingBlock(
                stoneProperties(resourceKey).pushReaction(PushReaction.PUSH)));
    }

    private static BrandNewEpicRegistryObject<Block> createFacingSlab() {
        return new BrandNewEpicRegistryObject<>(resourceKey -> new BlockFacingSlabBlock(stoneProperties(resourceKey)));
    }
}

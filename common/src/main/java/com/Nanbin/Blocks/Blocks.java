package com.Nanbin.Blocks;

import com.Nanbin.Registry.RegBlock.TallFence.BlockBlueFence;
import com.Nanbin.Registry.RegBlock.TallFence.BlockBlueFenceTop;
import com.Nanbin.Registry.RegBlock.BlockCRTPlatform;
import com.Nanbin.Registry.RegBlock.BlockCRTTicketBarrier;
import com.Nanbin.Registry.RegBlock.BlockCRTTicketDisplay;
import com.Nanbin.Registry.RegBlock.BlockCRTTicketDisplayPole;
import com.Nanbin.Registry.RegBlock.BlockCRTTicketMachine;
import com.Nanbin.Registry.RegBlock.BlockCeiling;
import com.Nanbin.Registry.RegBlock.BlockCeilingLight;
import com.Nanbin.Registry.RegBlock.BlockFacingBlock;
import com.Nanbin.Registry.RegBlock.BlockFacingSlabBlock;
import com.Nanbin.Registry.RegBlock.BlockGlassFence;
import com.Nanbin.Registry.RegBlock.BlockGlassFenceConnect;
import com.Nanbin.Registry.RegBlock.TallFence.BlockGreenFence;
import com.Nanbin.Registry.RegBlock.TallFence.BlockGreenFenceTop;
import com.Nanbin.Registry.RegBlock.TallFence.BlockMetalFence;
import com.Nanbin.Registry.RegBlock.TallFence.BlockMetalFenceTop;
import com.Nanbin.Registry.RegBlock.SoundproofNet.BlockSoundproofNetBase;
import com.Nanbin.Registry.RegBlock.SoundproofNet.BlockSoundproofNetMiddle;
import com.Nanbin.Registry.RegBlock.SoundproofNet.BlockSoundproofNetTop;
import com.Nanbin.Registry.RegBlock.BlockStationColor;
import com.Nanbin.Registry.RegBlock.BlockStationColorCeiling;
import com.Nanbin.Registry.RegBlock.BlockTempFence;
import com.Nanbin.Registry.RegBlock.TallFence.TallFenceFamily;
import mtr.BrandNewEpicRegistryObject;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import java.util.EnumMap;
import java.util.Map;

/**
 * All Nanbin block registry objects, following the {@code mtr.Blocks} convention.
 *
 * <p>Consolidated from the former {@code NanbinBlocks}, {@code FenceBlocks},
 * {@code StationBlocks} and {@code TicketBlocks} holders. Field names, registry ids and
 * block properties are unchanged.</p>
 */
public final class Blocks {

    private Blocks() {
    }

// ---- Static building blocks (upstream com.Nanbin.Blocks.Blocks.Blocks, lines 91-137) ----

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

// ---- Fences, tall fences and soundproof nets ----

    public static final BrandNewEpicRegistryObject<Block> BLUEFENCE = new BrandNewEpicRegistryObject<>(id ->
            new BlockBlueFence(tallProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> BLUEFENCE_TOP = new BrandNewEpicRegistryObject<>(id ->
            new BlockBlueFenceTop(tallProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> GREENFENCE = new BrandNewEpicRegistryObject<>(id ->
            new BlockGreenFence(tallProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> GREENFENCE_TOP = new BrandNewEpicRegistryObject<>(id ->
            new BlockGreenFenceTop(tallProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> METALFENCE = new BrandNewEpicRegistryObject<>(id ->
            new BlockMetalFence(tallProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> METALFENCE_TOP = new BrandNewEpicRegistryObject<>(id ->
            new BlockMetalFenceTop(tallProperties(id)));

    public static final BrandNewEpicRegistryObject<Block> SOUNDPROOFNET_TOP = new BrandNewEpicRegistryObject<>(id ->
            new BlockSoundproofNetTop(soundproofProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> SOUNDPROOFNET_TOP_2 = new BrandNewEpicRegistryObject<>(id ->
            new BlockSoundproofNetTop(soundproofProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> SOUNDPROOFNET_GLASS = new BrandNewEpicRegistryObject<>(id ->
            new BlockSoundproofNetBase(soundproofProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> SOUNDPROOFNET_GLASS_2 = new BrandNewEpicRegistryObject<>(id ->
            new BlockSoundproofNetBase(soundproofProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> SOUNDPROOFNET_BASE = new BrandNewEpicRegistryObject<>(id ->
            new BlockSoundproofNetBase(soundproofProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> SOUNDPROOFNET = new BrandNewEpicRegistryObject<>(id ->
            new BlockSoundproofNetBase(soundproofProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> SOUNDPROOFNET_UP = new BrandNewEpicRegistryObject<>(id ->
            new BlockSoundproofNetMiddle(soundproofProperties(id)));

    public static final BrandNewEpicRegistryObject<Block> CRT_FENCE_1 = new BrandNewEpicRegistryObject<>(id ->
            new BlockGlassFence(glassFenceProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> CRT_FENCE_8 = new BrandNewEpicRegistryObject<>(id ->
            new BlockGlassFence(glassFenceProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> CRT_FENCE_9 = new BrandNewEpicRegistryObject<>(id ->
            new BlockGlassFence(glassFenceProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> CRT_FENCE_10 = new BrandNewEpicRegistryObject<>(id ->
            new BlockGlassFenceConnect(glassFenceProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> CRT_FENCE_TICKET = new BrandNewEpicRegistryObject<>(id ->
            new BlockGlassFence(glassFenceProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> CRT_FENCE_TICKET_FLIPPED = new BrandNewEpicRegistryObject<>(id ->
            new BlockGlassFence(glassFenceProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> CRT_FENCE_LIFT_TIPS_1 = new BrandNewEpicRegistryObject<>(id ->
            new BlockGlassFence(glassFenceProperties(id)));
    public static final BrandNewEpicRegistryObject<Block> CRT_TEMP_FENCE_1 = new BrandNewEpicRegistryObject<>(id ->
            new BlockTempFence(soundproofProperties(id)));

    private static final Map<TallFenceFamily, BrandNewEpicRegistryObject<Block>> TALL_FENCE_TOPS = new EnumMap<>(TallFenceFamily.class);

    static {
        TALL_FENCE_TOPS.put(TallFenceFamily.BLUE, BLUEFENCE_TOP);
        TALL_FENCE_TOPS.put(TallFenceFamily.GREEN, GREENFENCE_TOP);
        TALL_FENCE_TOPS.put(TallFenceFamily.METAL, METALFENCE_TOP);
    }

    public static Block topOf(TallFenceFamily family) {
        return TALL_FENCE_TOPS.get(family).get();
    }

    private static BlockBehaviour.Properties tallProperties(net.minecraft.resources.ResourceKey<Block> id) {
        return BlockBehaviour.Properties.of()
                .setId(id)
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .noOcclusion();
    }

    private static BlockBehaviour.Properties soundproofProperties(net.minecraft.resources.ResourceKey<Block> id) {
        return BlockBehaviour.Properties.of()
                .setId(id)
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties glassFenceProperties(net.minecraft.resources.ResourceKey<Block> id) {
        return BlockBehaviour.Properties.of()
                .setId(id)
                .mapColor(MapColor.NONE);
    }

// ---- Station slice: ceilings, CRT platform and old walls ----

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

// ---- Ticketing devices ----

    // ---------------------------------------------------------------- barriers
    public static final BrandNewEpicRegistryObject<Block> CRT_BARRIER_ENTRANCE_1 = barrier(BlockCRTTicketBarrier.Style.CRT_1, true);
    public static final BrandNewEpicRegistryObject<Block> CRT_BARRIER_EXIT_1 = barrier(BlockCRTTicketBarrier.Style.CRT_1, false);
    public static final BrandNewEpicRegistryObject<Block> CRT_BARRIER_ENTRANCE_2 = barrier(BlockCRTTicketBarrier.Style.CRT_2, true);
    public static final BrandNewEpicRegistryObject<Block> CRT_BARRIER_EXIT_2 = barrier(BlockCRTTicketBarrier.Style.CRT_2, false);
    public static final BrandNewEpicRegistryObject<Block> CRT_BARRIER_ENTRANCE_3 = barrier(BlockCRTTicketBarrier.Style.CRT_3, true);
    public static final BrandNewEpicRegistryObject<Block> CRT_BARRIER_EXIT_3 = barrier(BlockCRTTicketBarrier.Style.CRT_3, false);
    public static final BrandNewEpicRegistryObject<Block> NRT_BARRIER_ENTRANCE_1 = barrier(BlockCRTTicketBarrier.Style.NRT_1, true);
    public static final BrandNewEpicRegistryObject<Block> NRT_BARRIER_EXIT_1 = barrier(BlockCRTTicketBarrier.Style.NRT_1, false);

    // ---------------------------------------------------------- ticket machines
    public static final BrandNewEpicRegistryObject<Block> CRT_TICKET_MACHINE_1 = new BrandNewEpicRegistryObject<>(key -> new BlockCRTTicketMachine(machineProperties(key)));
    public static final BrandNewEpicRegistryObject<Block> CRT_TICKET_MACHINE_2 = new BrandNewEpicRegistryObject<>(key -> new BlockCRTTicketMachine(machineProperties(key)));

    // ----------------------------------------------------------- ticket display
    public static final BrandNewEpicRegistryObject<Block> CRT_TICKET_DISPLAY_1 = new BrandNewEpicRegistryObject<>(key -> new BlockCRTTicketDisplay(
            BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.METAL).requiresCorrectToolForDrops().noOcclusion().lightLevel(state -> 5)));
    public static final BrandNewEpicRegistryObject<Block> CRT_TICKET_DISPLAY_POLE = new BrandNewEpicRegistryObject<>(key -> new BlockCRTTicketDisplayPole(
            BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.METAL).requiresCorrectToolForDrops()));

    private static BrandNewEpicRegistryObject<Block> barrier(BlockCRTTicketBarrier.Style style, boolean isEntrance) {
        return new BrandNewEpicRegistryObject<>(key -> new BlockCRTTicketBarrier(barrierProperties(key), style, isEntrance));
    }

    /** Upstream: {@code Settings.create().mapColor(MapColor.GRAY).requiresTool().strength(2.0F).luminance(state -> 5).nonOpaque()}. */
    private static BlockBehaviour.Properties barrierProperties(ResourceKey<Block> key) {
        return BlockBehaviour.Properties.of()
                .setId(key)
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(2.0F)
                .lightLevel(state -> 5)
                .noOcclusion();
    }

    /** Upstream: {@code Settings.create().mapColor(MapColor.IRON_GRAY).requiresTool().luminance(state -> 5)}. */
    private static BlockBehaviour.Properties machineProperties(ResourceKey<Block> key) {
        return BlockBehaviour.Properties.of()
                .setId(key)
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .lightLevel(state -> 5);
    }
}

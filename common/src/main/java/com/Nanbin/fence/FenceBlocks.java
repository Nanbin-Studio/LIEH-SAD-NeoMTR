package com.Nanbin.fence;

import mtr.BrandNewEpicRegistryObject;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.EnumMap;
import java.util.Map;

/**
 * Registry entries for the migrated Nanbin fences, tall fences and soundproof nets.
 *
 * <p>Upstream source: {@code com.Nanbin.Blocks.Blocks} on branch {@code 1.20.1+mtr3}. The 26.3
 * names of the Yarn property calls are {@code Properties.of()}, {@code requiresCorrectToolForDrops()}
 * (Yarn {@code requiresTool()}), {@code noOcclusion()} (Yarn {@code nonOpaque()}),
 * {@code MapColor.METAL} (Yarn {@code IRON_GRAY}) and {@code MapColor.NONE} (Yarn {@code CLEAR}).</p>
 */
public final class FenceBlocks {

    private FenceBlocks() {
    }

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

    static Block topOf(TallFenceFamily family) {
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
}

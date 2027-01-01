package com.Nanbin.Registry.RegBlock;

import com.Nanbin.Init;
import com.Nanbin.Registry.NanbinRegistry;
import mtr.BrandNewEpicRegistryObject;
import mtr.CreativeModeTabs;
import mtr.Registry;
import mtr.RegistryObject;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.LinkedHashMap;
import java.util.Map;
import com.Nanbin.Registry.RegBlock.BlockCRTRailwaySign;
import com.Nanbin.packet.LayoutPacket;

public final class SignContent {
    public static final String PREFIX = "crt_railway_sign_";
    public static final Map<String, BrandNewEpicRegistryObject<Block>> BLOCKS = new LinkedHashMap<>();
    public static final Map<String, RegistryObject<BlockEntityType<BlockCRTRailwaySign.Entity>>> TYPES = new LinkedHashMap<>();
    public static final CreativeModeTabs.Wrapper TAB = com.Nanbin.ItemsGroup.ItemsGroup.USING_RAILWAY_BUILD;

    private SignContent() {}

    public static void register() {
        LayoutPacket.register();
        for (int length = 3; length <= 11; length++) {
            add(length + "_even", length, false);
            add(length + "_odd", length, true);
        }
        for (String suffix : new String[]{"common", "odd", "even_1", "even_2"}) add("middle_" + suffix, 0, false);
        add("wall_1", 2, false);
        add("wall_2", 2, false);
        BLOCKS.put("pole", new BrandNewEpicRegistryObject<>(key -> new BlockCRTRailwaySign.Pole(BlockBehaviour.Properties.of().setId(key).requiresCorrectToolForDrops().strength(1).noOcclusion())));
        BLOCKS.forEach((suffix, block) -> NanbinRegistry.registerBlock(PREFIX + suffix, block));
        BLOCKS.forEach((suffix, block) -> {
            if (!suffix.startsWith("middle_")) NanbinRegistry.registerBlockItem(PREFIX + suffix, block, TAB);
        });
        TYPES.forEach((suffix, type) -> NanbinRegistry.registerBlockEntityType(PREFIX + suffix, type));
    }

    private static void add(String suffix, int length, boolean odd) {
        BrandNewEpicRegistryObject<Block> block = new BrandNewEpicRegistryObject<>(key -> {
            BlockBehaviour.Properties p = BlockBehaviour.Properties.of().setId(key).noOcclusion();
            return suffix.startsWith("wall_") ? new BlockCRTRailwaySign.Wall(p, suffix) : new BlockCRTRailwaySign(p, suffix, length, odd);
        });
        BLOCKS.put(suffix, block);
        if (length > 0) TYPES.put(suffix, new RegistryObject<>(() -> Registry.getBlockEntityType(BlockCRTRailwaySign.Entity::new, block.get())));
    }
}

package com.Nanbin.sign;

import com.Nanbin.Init;
import com.Nanbin.registry.NanbinRegistry;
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

public final class SignContent {
    static final String PREFIX = "crt_railway_sign_";
    static final Map<String, BrandNewEpicRegistryObject<Block>> BLOCKS = new LinkedHashMap<>();
    static final Map<String, RegistryObject<BlockEntityType<CrtSign.Entity>>> TYPES = new LinkedHashMap<>();
    public static final CreativeModeTabs.Wrapper TAB = new CreativeModeTabs.Wrapper(Init.id("using_railway_build"),
            () -> new ItemStack(BLOCKS.get("3_even").get().asItem()));

    private SignContent() {}

    public static void register() {
        for (int length = 3; length <= 11; length++) {
            add(length + "_even", length, false);
            add(length + "_odd", length, true);
        }
        for (String suffix : new String[]{"common", "odd", "even_1", "even_2"}) add("middle_" + suffix, 0, false);
        add("wall_1", 2, false);
        add("wall_2", 2, false);
        BLOCKS.put("pole", new BrandNewEpicRegistryObject<>(key -> new CrtSign.Pole(BlockBehaviour.Properties.of().setId(key).requiresCorrectToolForDrops().strength(1).noOcclusion())));
        BLOCKS.forEach((suffix, block) -> NanbinRegistry.registerBlock(PREFIX + suffix, block));
        BLOCKS.forEach((suffix, block) -> {
            if (!suffix.startsWith("middle_")) NanbinRegistry.registerBlockItem(PREFIX + suffix, block, TAB);
        });
        TYPES.forEach((suffix, type) -> NanbinRegistry.registerBlockEntityType(PREFIX + suffix, type));
    }

    private static void add(String suffix, int length, boolean odd) {
        BrandNewEpicRegistryObject<Block> block = new BrandNewEpicRegistryObject<>(key -> {
            BlockBehaviour.Properties p = BlockBehaviour.Properties.of().setId(key).noOcclusion();
            return suffix.startsWith("wall_") ? new CrtSign.Wall(p, suffix) : new CrtSign(p, suffix, length, odd);
        });
        BLOCKS.put(suffix, block);
        if (length > 0) TYPES.put(suffix, new RegistryObject<>(() -> Registry.getBlockEntityType(CrtSign.Entity::new, block.get())));
    }
}

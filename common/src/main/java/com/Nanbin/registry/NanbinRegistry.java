package com.Nanbin.registry;

import dev.architectury.injectables.annotations.ExpectPlatform;
import mtr.BrandNewEpicRegistryObject;
import mtr.CreativeModeTabs;
import mtr.RegistryObject;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Block;

/**
 * Platform bridge for Nanbin's own registry content (mod id {@code nanbin}).
 *
 * <p>Mirrors {@code mtr.Registry} / {@code com.lx862.jcm.loader.JCMRegistry}: the common code
 * declares the operations, and {@code com.Nanbin.registry.fabric.NanbinRegistryImpl} /
 * {@code com.Nanbin.registry.neoforge.NanbinRegistryImpl} provide the loader-specific bodies.</p>
 */
public class NanbinRegistry {

    @ExpectPlatform
    public static void registerTabContents(CreativeModeTabs.Wrapper tab, java.util.function.Supplier<java.util.List<net.minecraft.world.item.ItemStack>> entries) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static void registerBlockEntityType(String path, RegistryObject<? extends BlockEntityType<?>> type) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static void registerItem(String path, BrandNewEpicRegistryObject<Item> item, CreativeModeTabs.Wrapper tab) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static void registerSound(net.minecraft.sounds.SoundEvent sound) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static void registerBlock(String path, BrandNewEpicRegistryObject<Block> block) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static void registerBlockItem(String path, BrandNewEpicRegistryObject<Block> block, CreativeModeTabs.Wrapper tab) {
        throw new AssertionError();
    }
}

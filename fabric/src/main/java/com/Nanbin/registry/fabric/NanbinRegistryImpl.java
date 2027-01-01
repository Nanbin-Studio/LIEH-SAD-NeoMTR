package com.Nanbin.Registry.fabric;

import com.Nanbin.Init;
import mtr.BrandNewEpicRegistryObject;
import mtr.CreativeModeTabs;
import mtr.RegistryObject;
import net.minecraft.world.level.block.entity.BlockEntityType;
import mtr.mappings.FabricRegistryUtilities;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Fabric implementation of {@code com.Nanbin.Registry.NanbinRegistry}.
 * Follows the registration style of {@code mtr.MTRFabric} and {@code JCMRegistryImpl}.
 */
public class NanbinRegistryImpl {

    public static void registerTabContents(CreativeModeTabs.Wrapper tab, java.util.function.Supplier<java.util.List<net.minecraft.world.item.ItemStack>> entries) {
        FabricRegistryUtilities.registerCreativeModeTabStacks(tab.get(), entries);
    }

    public static void registerBlockEntityType(String path, RegistryObject<? extends BlockEntityType<?>> type) {
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Init.id(path), type.get());
    }

    public static void registerItem(String path, BrandNewEpicRegistryObject<Item> item, CreativeModeTabs.Wrapper tab) {
        final Identifier id = Init.id(path);
        item.setResourceKey(ResourceKey.create(Registries.ITEM, id));
        Registry.register(BuiltInRegistries.ITEM, id, item.get());
    }

    public static void registerSound(net.minecraft.sounds.SoundEvent sound) {
        Registry.register(BuiltInRegistries.SOUND_EVENT, sound.location(), sound);
    }

    public static void registerBlock(String path, BrandNewEpicRegistryObject<Block> block) {
        final Identifier id = Init.id(path);
        block.setResourceKey(ResourceKey.create(Registries.BLOCK, id));
        Registry.register(BuiltInRegistries.BLOCK, id, block.get());
    }

    public static void registerBlockItem(String path, BrandNewEpicRegistryObject<Block> block, CreativeModeTabs.Wrapper tab) {
        final Identifier id = Init.id(path);
        final Item.Properties itemProperties = new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, id))
                .useBlockDescriptionPrefix();
        final BlockItem blockItem = new BlockItem(block.get(), itemProperties);
        Registry.register(BuiltInRegistries.ITEM, id, blockItem);
    }
}

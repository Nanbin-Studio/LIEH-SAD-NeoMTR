package com.Nanbin.registry.neoforge;

import com.Nanbin.Init;
import mtr.BrandNewEpicRegistryObject;
import mtr.CreativeModeTabs;
import mtr.RegistryObject;
import net.minecraft.world.level.block.entity.BlockEntityType;
import mtr.neoforge.DeferredRegisterHolder;
import mtr.neoforge.mappings.ForgeUtilities;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;

/**
 * NeoForge implementation of {@code com.Nanbin.registry.NanbinRegistry}.
 * Follows the registration style of {@code MTRForge} and {@code JCMRegistryImpl}.
 *
 * <p>NOTE: the {@code neoforge} Gradle module is currently commented out in settings.gradle, so this
 * class could not be compiled locally; it is written against the existing mtr.neoforge helpers.
 * {@code NanbinRegistryImpl.registerAllDeferred(eventBus)} is invoked from {@code MTRForge}'s
 * constructor.</p>
 */
public class NanbinRegistryImpl {

    public static void registerTabContents(CreativeModeTabs.Wrapper tab, java.util.function.Supplier<java.util.List<net.minecraft.world.item.ItemStack>> entries) {
        ForgeUtilities.registerCreativeModeTabStacks(tab.resourceLocation, entries);
    }

    private static final DeferredRegisterHolder<BlockEntityType<?>> ENTITIES = new DeferredRegisterHolder<>(Init.MOD_ID, Registries.BLOCK_ENTITY_TYPE);

    public static void registerBlockEntityType(String path, RegistryObject<? extends BlockEntityType<?>> type) {
        ENTITIES.register(path, key -> type.get());
    }

    public static void registerItem(String path, BrandNewEpicRegistryObject<Item> item, CreativeModeTabs.Wrapper tab) {
        item.setResourceKey(ResourceKey.create(Registries.ITEM, Init.id(path)));
        ITEMS.register(path, key -> item.get());
    }

    private static final DeferredRegisterHolder<SoundEvent> SOUNDS = new DeferredRegisterHolder<>(Init.MOD_ID, Registries.SOUND_EVENT);

    public static void registerSound(SoundEvent sound) {
        SOUNDS.register(sound.location().getPath(), key -> sound);
    }

    private static final DeferredRegisterHolder<Item> ITEMS = new DeferredRegisterHolder<>(Init.MOD_ID, Registries.ITEM);
    private static final DeferredRegisterHolder<Block> BLOCKS = new DeferredRegisterHolder<>(Init.MOD_ID, Registries.BLOCK);

    public static void registerBlock(String path, BrandNewEpicRegistryObject<Block> block) {
        block.setResourceKey(ResourceKey.create(Registries.BLOCK, Init.id(path)));
        BLOCKS.register(path, key -> block.get());
    }

    public static void registerBlockItem(String path, BrandNewEpicRegistryObject<Block> block, CreativeModeTabs.Wrapper tab) {
        ITEMS.register(path, key -> {
            final Item.Properties itemProperties = new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Init.id(path)))
                    .useBlockDescriptionPrefix();
            return new BlockItem(block.get(), itemProperties);
        });
    }

    public static void registerAllDeferred(IEventBus eventBus) {
        SOUNDS.register(eventBus);
        ENTITIES.register(eventBus);
        BLOCKS.register(eventBus);
        ITEMS.register(eventBus);
    }
}

package com.lx862.jcm.loader.fabric;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.registry.ItemGroups;
import mtr.BrandNewEpicRegistryObject;
import mtr.MTRFabric;
import mtr.RegistryObject;
import mtr.mappings.FabricRegistryUtilities;
import mtr.mappings.NetworkUtilities;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class JCMRegistryImpl {
    public static void registerBlock(String id, BrandNewEpicRegistryObject<Block> block) {
        block.setResourceKey(ResourceKey.create(Registries.BLOCK, Constants.id(id)));
        Registry.register(BuiltInRegistries.BLOCK, Constants.id(id), block.get());
    }

    public static void registerBlockAndItem(String id, BrandNewEpicRegistryObject<Block> block, ItemGroups.Wrapper tab) {
        registerBlock(id, block);

        final Item.Properties itemProperties = new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, Constants.id(id)))
                .useBlockDescriptionPrefix();

        final BlockItem blockItem = new BlockItem(block.get(), itemProperties);
        Registry.register(BuiltInRegistries.ITEM, Constants.id(id), blockItem);
        FabricRegistryUtilities.registerCreativeModeTab(tab.get(), blockItem);
    }

    public static void registerItem(String id, BrandNewEpicRegistryObject<Item> item, ItemGroups.Wrapper creativeTabs) {
        item.setResourceKey(ResourceKey.create(Registries.ITEM, Constants.id(id)));
        Registry.register(BuiltInRegistries.ITEM, Constants.id(id), item.get());
        FabricRegistryUtilities.registerCreativeModeTab(creativeTabs.get(), item.get());
    }

    public static void registerBlockEntityType(String id, RegistryObject<? extends BlockEntityType<? extends BlockEntity>> blockEntityType) {
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Constants.id(id), blockEntityType.get());
    }

    public static Supplier<CreativeModeTab> registerCreativeModeTab(Identifier id, Supplier<ItemStack> supplier) {
        return () -> FabricRegistryUtilities.createCreativeModeTab(id, supplier);
    }

    public static void registerNetworkPacket(Identifier resourceLocation) {
        MTRFabric.PACKET_REGISTRY.registerPacket(resourceLocation);
    }

    public static void registerNetworkReceiver(Identifier resourceLocation, NetworkUtilities.PacketCallback packetCallback) {
        MTRFabric.PACKET_REGISTRY.registerNetworkReceiverC2S(resourceLocation, packetCallback);
    }

    public static void sendToPlayer(ServerPlayer player, Identifier id, FriendlyByteBuf packet) {
        MTRFabric.PACKET_REGISTRY.sendS2C(player, id, packet);
    }

    public static void registerTickEvent(Consumer<MinecraftServer> consumer) {
        ServerTickEvents.START_SERVER_TICK.register(consumer::accept);
    }

    public static Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir();
    }
}

package com.lx862.jcm.loader.neoforge;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.registry.ItemGroups;
import mtr.BrandNewEpicRegistryObject;
import mtr.RegistryObject;
import mtr.mappings.NetworkUtilities;
import mtr.neoforge.DeferredRegisterHolder;
import mtr.neoforge.MTRForge;
import mtr.neoforge.mappings.ForgeUtilities;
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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class JCMRegistryImpl {
    private static final String MOD_ID = Constants.MOD_ID;

    private static final DeferredRegisterHolder<Item> ITEMS = new DeferredRegisterHolder<>(MOD_ID, Registries.ITEM);
    private static final DeferredRegisterHolder<Block> BLOCKS = new DeferredRegisterHolder<>(MOD_ID, Registries.BLOCK);
    private static final DeferredRegisterHolder<BlockEntityType<?>> BLOCK_ENTITY_TYPES = new DeferredRegisterHolder<>(MOD_ID, Registries.BLOCK_ENTITY_TYPE);

    private static final List<Consumer<MinecraftServer>> TICK_EVENTS = new ArrayList<>();

    public static void registerBlock(String id, BrandNewEpicRegistryObject<Block> block) {
        block.setResourceKey(ResourceKey.create(Registries.BLOCK, Constants.id(id)));
        BLOCKS.register(id, key -> block.get());
    }

    public static void registerBlockAndItem(String id, BrandNewEpicRegistryObject<Block> block, ItemGroups.Wrapper tab) {
        registerBlock(id, block);

        ITEMS.register(id, key -> {
            final Item.Properties itemProperties = new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Constants.id(id)))
                    .useBlockDescriptionPrefix();

            final BlockItem blockItem = new BlockItem(block.get(), itemProperties);
            ForgeUtilities.registerCreativeModeTab(tab.resourceLocation, blockItem);
            return blockItem;
        });
    }

    public static void registerItem(String id, BrandNewEpicRegistryObject<Item> item, ItemGroups.Wrapper creativeTabs) {
        item.setResourceKey(ResourceKey.create(Registries.ITEM, Constants.id(id)));
        ITEMS.register(id, key -> {
            final Item itemObject = item.get();
            ForgeUtilities.registerCreativeModeTab(creativeTabs.resourceLocation, itemObject);
            return itemObject;
        });
    }

    public static void registerBlockEntityType(String id, RegistryObject<? extends BlockEntityType<? extends BlockEntity>> blockEntityType) {
        BLOCK_ENTITY_TYPES.register(id, blockEntityType::get);
    }

    public static Supplier<CreativeModeTab> registerCreativeModeTab(Identifier id, Supplier<ItemStack> supplier) {
        String normalizedPath = id.getPath().startsWith(id.getNamespace() + "_")
                ? id.getPath().substring(id.getNamespace().length() + 1) : id.getPath();
        return ForgeUtilities.createCreativeModeTab(id, supplier,
                String.format("itemGroup.%s.%s", id.getNamespace(), normalizedPath));
    }

    public static void registerNetworkPacket(Identifier resourceLocation) {
        MTRForge.PACKET_REGISTRY.registerPacket(resourceLocation);
    }

    public static void registerNetworkReceiver(Identifier resourceLocation, NetworkUtilities.PacketCallback packetCallback) {
        MTRForge.PACKET_REGISTRY.registerNetworkReceiverC2S(resourceLocation, packetCallback);
    }

    public static void sendToPlayer(ServerPlayer player, Identifier id, FriendlyByteBuf packet) {
        packet.resetReaderIndex();
        MTRForge.PACKET_REGISTRY.sendS2C(player, id, packet);
    }

    public static void registerTickEvent(Consumer<MinecraftServer> consumer) {
        TICK_EVENTS.add(consumer);
    }

    public static Path getConfigPath() {
        return FMLPaths.CONFIGDIR.get();
    }

    public static void registerAllDeferred(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        ITEMS.register(eventBus);
        BLOCK_ENTITY_TYPES.register(eventBus);
    }

    public static class ServerForgeEventBusListener {

        @SubscribeEvent
        public static void onServerTick(ServerTickEvent.Pre event) {
            for (Consumer<MinecraftServer> consumer : TICK_EVENTS) {
                consumer.accept(event.getServer());
            }
        }
    }
}

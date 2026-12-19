package top.mcmtr.loader.fabric;

import mtr.BrandNewEpicRegistryObject;
import mtr.MTRFabric;
import mtr.RegistryObject;
import mtr.mappings.FabricRegistryUtilities;
import mtr.mappings.NetworkUtilities;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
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
import top.mcmtr.Constants;
import top.mcmtr.mod.CreativeModeTabs;

import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class MSDRegistryImpl {

	public static void registerBlock(String id, BrandNewEpicRegistryObject<Block> block) {
		block.setResourceKey(ResourceKey.create(Registries.BLOCK, Constants.id(id)));
		Registry.register(BuiltInRegistries.BLOCK, Constants.id(id), block.get());
	}

	public static void registerBlockAndItem(String id, BrandNewEpicRegistryObject<Block> block, CreativeModeTabs.Wrapper tab) {
		registerBlock(id, block);

		final Item.Properties itemProperties = new Item.Properties()
				.setId(ResourceKey.create(Registries.ITEM, Constants.id(id)))
				.useBlockDescriptionPrefix();

		if (block.get() instanceof mtr.block.behaviour.BlockItemDecorator) {
			((mtr.block.behaviour.BlockItemDecorator) block.get()).decorateBlockItem(itemProperties);
		}

		final BlockItem blockItem = new top.mcmtr.mod.items.MSDBlockItem(block.get(), itemProperties);
		Registry.register(BuiltInRegistries.ITEM, Constants.id(id), blockItem);
		FabricRegistryUtilities.registerCreativeModeTab(tab.get(), blockItem);
	}

	public static void registerItem(String id, BrandNewEpicRegistryObject<Item> item, CreativeModeTabs.Wrapper tab) {
		item.setResourceKey(ResourceKey.create(Registries.ITEM, Constants.id(id)));
		Registry.register(BuiltInRegistries.ITEM, Constants.id(id), item.get());
		FabricRegistryUtilities.registerCreativeModeTab(tab.get(), item.get());
	}

	public static void registerBlockEntityType(String id, RegistryObject<? extends BlockEntityType<? extends BlockEntity>> blockEntityType) {
		Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Constants.id(id), blockEntityType.get());
	}

	public static Supplier<CreativeModeTab> registerCreativeModeTab(Identifier id, Supplier<ItemStack> supplier) {
		return () -> FabricRegistryUtilities.createCreativeModeTab(id, supplier);
	}

	public static void registerDataComponentType(String id, RegistryObject<? extends DataComponentType<?>> dataComponentType) {
		Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Constants.id(id), dataComponentType.get());
	}

	public static void registerNetworkPacket(Identifier id) {
		MTRFabric.PACKET_REGISTRY.registerPacket(id);
	}

	public static void registerNetworkReceiver(Identifier id, NetworkUtilities.PacketCallback packetCallback) {
		MTRFabric.PACKET_REGISTRY.registerNetworkReceiverC2S(id, packetCallback);
	}

	public static void sendToPlayer(ServerPlayer player, Identifier id, FriendlyByteBuf packet) {
		MTRFabric.PACKET_REGISTRY.sendS2C(player, id, packet);
	}

	public static void registerServerStartingEvent(Consumer<MinecraftServer> consumer) {
		ServerLifecycleEvents.SERVER_STARTING.register(consumer::accept);
	}

	public static void registerServerStoppingEvent(Consumer<MinecraftServer> consumer) {
		ServerLifecycleEvents.SERVER_STOPPING.register(consumer::accept);
	}

	public static void registerTickEvent(Consumer<MinecraftServer> consumer) {
		ServerTickEvents.START_SERVER_TICK.register(consumer::accept);
	}

	public static void registerPlayerQuitEvent(Consumer<ServerPlayer> consumer) {
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> consumer.accept(handler.player));
	}

	public static Path getGameDirectory() {
		return FabricLoader.getInstance().getGameDir();
	}

	public static void registerAllDeferred(Object eventBus) {
	}
}

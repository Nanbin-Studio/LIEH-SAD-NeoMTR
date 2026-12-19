package top.mcmtr.loader.neoforge;

import mtr.BrandNewEpicRegistryObject;
import mtr.RegistryObject;
import mtr.mappings.NetworkUtilities;
import mtr.neoforge.DeferredRegisterHolder;
import mtr.neoforge.MTRForge;
import mtr.neoforge.mappings.ForgeUtilities;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponentType;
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
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import top.mcmtr.Constants;
import top.mcmtr.mod.CreativeModeTabs;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class MSDRegistryImpl {

	private static final DeferredRegisterHolder<Item> ITEMS = new DeferredRegisterHolder<>(Constants.MOD_ID, Registries.ITEM);
	private static final DeferredRegisterHolder<Block> BLOCKS = new DeferredRegisterHolder<>(Constants.MOD_ID, Registries.BLOCK);
	private static final DeferredRegisterHolder<BlockEntityType<?>> BLOCK_ENTITY_TYPES = new DeferredRegisterHolder<>(Constants.MOD_ID, Registries.BLOCK_ENTITY_TYPE);
	private static final DeferredRegisterHolder<DataComponentType<?>> DATA_COMPONENT_TYPES = new DeferredRegisterHolder<>(Constants.MOD_ID, Registries.DATA_COMPONENT_TYPE);

	private static final List<Consumer<MinecraftServer>> SERVER_STARTING_EVENTS = new ArrayList<>();
	private static final List<Consumer<MinecraftServer>> SERVER_STOPPING_EVENTS = new ArrayList<>();
	private static final List<Consumer<MinecraftServer>> TICK_EVENTS = new ArrayList<>();

	public static void registerBlock(String id, BrandNewEpicRegistryObject<Block> block) {
		block.setResourceKey(ResourceKey.create(Registries.BLOCK, Constants.id(id)));
		BLOCKS.register(id, key -> block.get());
	}

	public static void registerBlockAndItem(String id, BrandNewEpicRegistryObject<Block> block, CreativeModeTabs.Wrapper tab) {
		registerBlock(id, block);

		ITEMS.register(id, key -> {
			final Item.Properties itemProperties = new Item.Properties()
					.setId(ResourceKey.create(Registries.ITEM, Constants.id(id)))
					.useBlockDescriptionPrefix();

			if (block.get() instanceof mtr.block.behaviour.BlockItemDecorator) {
				((mtr.block.behaviour.BlockItemDecorator) block.get()).decorateBlockItem(itemProperties);
			}

			final BlockItem blockItem = new top.mcmtr.mod.items.MSDBlockItem(block.get(), itemProperties);
			ForgeUtilities.registerCreativeModeTab(tab.resourceLocation, blockItem);
			return blockItem;
		});
	}

	public static void registerItem(String id, BrandNewEpicRegistryObject<Item> item, CreativeModeTabs.Wrapper tab) {
		item.setResourceKey(ResourceKey.create(Registries.ITEM, Constants.id(id)));
		ITEMS.register(id, key -> {
			final Item itemObject = item.get();
			ForgeUtilities.registerCreativeModeTab(tab.resourceLocation, itemObject);
			return itemObject;
		});
	}

	public static void registerBlockEntityType(String id, RegistryObject<? extends BlockEntityType<? extends BlockEntity>> blockEntityType) {
		BLOCK_ENTITY_TYPES.register(id, blockEntityType::get);
	}

	public static Supplier<CreativeModeTab> registerCreativeModeTab(Identifier id, Supplier<ItemStack> supplier) {
		final String normalizedPath = id.getPath().startsWith(id.getNamespace() + "_") ? id.getPath().substring(id.getNamespace().length() + 1) : id.getPath();
		return ForgeUtilities.createCreativeModeTab(id, supplier, String.format("itemGroup.%s.%s", id.getNamespace(), normalizedPath));
	}

	public static void registerDataComponentType(String id, RegistryObject<? extends DataComponentType<?>> dataComponentType) {
		DATA_COMPONENT_TYPES.register(id, dataComponentType::get);
	}

	public static void registerNetworkPacket(Identifier id) {
		MTRForge.PACKET_REGISTRY.registerPacket(id);
	}
	public static void registerNetworkReceiver(Identifier id, NetworkUtilities.PacketCallback packetCallback) {
		MTRForge.PACKET_REGISTRY.registerNetworkReceiverC2S(id, packetCallback);
	}

	public static void sendToPlayer(ServerPlayer player, Identifier id, FriendlyByteBuf packet) {
		packet.resetReaderIndex();
		MTRForge.PACKET_REGISTRY.sendS2C(player, id, packet);
	}

	public static void registerServerStartingEvent(Consumer<MinecraftServer> consumer) {
		SERVER_STARTING_EVENTS.add(consumer);
	}

	public static void registerServerStoppingEvent(Consumer<MinecraftServer> consumer) {
		SERVER_STOPPING_EVENTS.add(consumer);
	}

	public static void registerTickEvent(Consumer<MinecraftServer> consumer) {
		TICK_EVENTS.add(consumer);
	}

	public static void registerPlayerQuitEvent(Consumer<ServerPlayer> consumer) {
		// Handled by MTR's own quit event; MSD only needs autosave on quit which server stopping covers.
	}

	public static Path getGameDirectory() {
		return FMLPaths.GAMEDIR.get();
	}

	public static void registerAllDeferred(IEventBus eventBus) {
		BLOCKS.register(eventBus);
		ITEMS.register(eventBus);
		BLOCK_ENTITY_TYPES.register(eventBus);
		DATA_COMPONENT_TYPES.register(eventBus);
	}

	public static void registerAllDeferred(Object eventBus) {
		if (eventBus instanceof IEventBus) {
			registerAllDeferred((IEventBus) eventBus);
		}
	}

	public static class ServerForgeEventBusListener {

		@SubscribeEvent
		public static void onServerStarting(ServerStartingEvent event) {
			SERVER_STARTING_EVENTS.forEach(consumer -> consumer.accept(event.getServer()));
		}

		@SubscribeEvent
		public static void onServerStopping(ServerStoppingEvent event) {
			SERVER_STOPPING_EVENTS.forEach(consumer -> consumer.accept(event.getServer()));
		}

		@SubscribeEvent
		public static void onServerTick(ServerTickEvent.Pre event) {
			TICK_EVENTS.forEach(consumer -> consumer.accept(event.getServer()));
		}
	}
}

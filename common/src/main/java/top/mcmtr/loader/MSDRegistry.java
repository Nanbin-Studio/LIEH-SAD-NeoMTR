package top.mcmtr.loader;

import dev.architectury.injectables.annotations.ExpectPlatform;
import mtr.BrandNewEpicRegistryObject;
import mtr.RegistryObject;
import mtr.mappings.NetworkUtilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class MSDRegistry {

	@ExpectPlatform
	public static void registerBlock(String id, BrandNewEpicRegistryObject<Block> block) {
		throw new AssertionError();
	}

	@ExpectPlatform
	public static void registerBlockAndItem(String id, BrandNewEpicRegistryObject<Block> block, top.mcmtr.mod.CreativeModeTabs.Wrapper tab) {
		throw new AssertionError();
	}

	@ExpectPlatform
	public static void registerItem(String id, BrandNewEpicRegistryObject<Item> item, top.mcmtr.mod.CreativeModeTabs.Wrapper tab) {
		throw new AssertionError();
	}

	@ExpectPlatform
	public static void registerBlockEntityType(String id, RegistryObject<? extends BlockEntityType<? extends BlockEntity>> blockEntityType) {
		throw new AssertionError();
	}

	@ExpectPlatform
	public static Supplier<CreativeModeTab> registerCreativeModeTab(Identifier id, Supplier<ItemStack> supplier) {
		throw new AssertionError();
	}

	@ExpectPlatform
	public static void registerDataComponentType(String id, RegistryObject<? extends DataComponentType<?>> dataComponentType) {
		throw new AssertionError();
	}

	@ExpectPlatform
	public static void registerNetworkPacket(Identifier id) {
		throw new AssertionError();
	}

	@ExpectPlatform
	public static void registerNetworkReceiver(Identifier id, NetworkUtilities.PacketCallback packetCallback) {
		throw new AssertionError();
	}

	@ExpectPlatform
	public static void sendToPlayer(ServerPlayer player, Identifier id, FriendlyByteBuf packet) {
		throw new AssertionError();
	}

	@ExpectPlatform
	public static void registerServerStartingEvent(Consumer<MinecraftServer> consumer) {
		throw new AssertionError();
	}

	@ExpectPlatform
	public static void registerServerStoppingEvent(Consumer<MinecraftServer> consumer) {
		throw new AssertionError();
	}

	@ExpectPlatform
	public static void registerTickEvent(Consumer<MinecraftServer> consumer) {
		throw new AssertionError();
	}

	@ExpectPlatform
	public static void registerPlayerQuitEvent(Consumer<ServerPlayer> consumer) {
		throw new AssertionError();
	}

	@ExpectPlatform
	public static Path getGameDirectory() {
		throw new AssertionError();
	}

	@ExpectPlatform
	public static void registerAllDeferred(Object eventBus) {
		throw new AssertionError();
	}
}

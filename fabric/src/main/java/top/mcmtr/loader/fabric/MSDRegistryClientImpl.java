package top.mcmtr.loader.fabric;

import mtr.MTRFabric;
import mtr.mappings.BlockEntityMapper;
import mtr.mappings.BlockEntityRendererMapper;
import mtr.mappings.FabricRegistryUtilities;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class MSDRegistryClientImpl {

	public static <T extends BlockEntityMapper, S extends BlockEntityRenderState> void registerTileEntityRenderer(Supplier<BlockEntityType<T>> type, Function<BlockEntityRenderDispatcher, BlockEntityRendererMapper<T, S>> function) {
		FabricRegistryUtilities.registerTileEntityRenderer(type.get(), function);
	}

	public static void registerNetworkReceiver(Identifier id, Consumer<FriendlyByteBuf> consumer) {
		MTRFabric.PACKET_REGISTRY.registerNetworkReceiverS2C(id, consumer);
	}

	public static void sendToServer(Identifier id, FriendlyByteBuf packet) {
		MTRFabric.PACKET_REGISTRY.sendC2S(id, packet);
	}

	public static void registerTickEvent(Consumer<Minecraft> consumer) {
		ClientTickEvents.END_CLIENT_TICK.register(consumer::accept);
	}

	public static void registerAllDeferred(Object eventBus) {
	}
}

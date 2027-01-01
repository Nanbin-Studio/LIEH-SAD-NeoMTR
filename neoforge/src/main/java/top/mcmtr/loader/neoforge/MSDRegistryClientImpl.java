package top.mcmtr.loader.neoforge;

import mtr.mappings.BlockEntityMapper;
import mtr.mappings.BlockEntityRendererMapper;
import mtr.neoforge.MTRForge;
import mtr.util.event.Event;
import mtr.util.event.EventFactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class MSDRegistryClientImpl {

	private static final List<Consumer<EntityRenderersEvent.RegisterRenderers>> BLOCK_ENTITY_RENDERERS = new ArrayList<>();

	public static <T extends BlockEntityMapper, S extends BlockEntityRenderState> void registerTileEntityRenderer(Supplier<BlockEntityType<T>> type, Function<BlockEntityRenderDispatcher, BlockEntityRendererMapper<T, S>> function) {
		BLOCK_ENTITY_RENDERERS.add(event -> event.registerBlockEntityRenderer(type.get(), ctx -> function.apply(ctx.blockEntityRenderDispatcher())));
	}

	public static void registerNetworkReceiver(Identifier id, Consumer<FriendlyByteBuf> consumer) {
		MTRForge.PACKET_REGISTRY.registerNetworkReceiverS2C(id, consumer);
	}

	public static void sendToServer(Identifier id, FriendlyByteBuf packet) {
		packet.resetReaderIndex();
		MTRForge.PACKET_REGISTRY.sendC2S(id, packet);
	}

	private static final Event<Consumer<Minecraft>> CLIENT_TICK_EVENT = EventFactory.createLoop();

	public static void registerTickEvent(Consumer<Minecraft> consumer) {
		CLIENT_TICK_EVENT.register(consumer);
	}

	public static void registerAllDeferred(IEventBus eventBus) {
		eventBus.register(ClientModEventBusListener.class);
	}

	public static void registerAllDeferred(Object eventBus) {
		if (eventBus instanceof IEventBus) {
			registerAllDeferred((IEventBus) eventBus);
		}
	}

	public static class ClientModEventBusListener {

		@SubscribeEvent
		public static void onRegisterEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
			for (Consumer<EntityRenderersEvent.RegisterRenderers> consumer : BLOCK_ENTITY_RENDERERS) {
				consumer.accept(event);
			}
		}
	}

	public static class ClientForgeEventBusListener {

		@SubscribeEvent
		public static void onClientTickPost(ClientTickEvent.Post event) {
			CLIENT_TICK_EVENT.invoker().accept(Minecraft.getInstance());
		}
	}
}

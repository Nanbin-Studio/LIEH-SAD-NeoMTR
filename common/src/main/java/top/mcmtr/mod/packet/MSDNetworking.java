package top.mcmtr.mod.packet;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import top.mcmtr.Constants;
import top.mcmtr.loader.MSDRegistry;
import top.mcmtr.loader.MSDRegistryClient;

import java.util.HashMap;
import java.util.function.Function;

public class MSDNetworking {

	private static final HashMap<String, Function<FriendlyByteBuf, ? extends PacketHandler>> packets = new HashMap<>();
	public static final Identifier PACKET_ID = Constants.id("packet");

	public static <T extends PacketHandler> void registerPacket(Class<T> clazz, Function<FriendlyByteBuf, T> packet) {
		packets.put(clazz.getName(), packet);
	}

	public static void setupPacketServer() {
		MSDRegistry.registerNetworkPacket(PACKET_ID);
		MSDRegistry.registerNetworkReceiver(PACKET_ID, (MinecraftServer server, ServerPlayer player, FriendlyByteBuf packet) -> {
			final String className = packet.readUtf();
			final Function<FriendlyByteBuf, ? extends PacketHandler> packetHandlerConstructor = packets.get(className);
			if (packetHandlerConstructor == null) {
				Constants.LOGGER.warn("Unknown C2S packet: " + className);
				return;
			}

			final PacketHandler packetHandler = packetHandlerConstructor.apply(packet);
			server.execute(() -> packetHandler.runServer(server, player));
		});
	}

	public static void setupPacketClient() {
		MSDRegistryClient.registerNetworkReceiver(PACKET_ID, packet -> {
			final String className = packet.readUtf();
			final Function<FriendlyByteBuf, ? extends PacketHandler> packetHandlerConstructor = packets.get(className);
			if (packetHandlerConstructor == null) {
				Constants.LOGGER.warn("Unknown S2C packet: " + className);
				return;
			}

			final PacketHandler packetHandler = packetHandlerConstructor.apply(packet);
			net.minecraft.client.Minecraft.getInstance().execute(packetHandler::runClient);
		});
	}

	public static <T extends PacketHandler> void sendPacketToClient(ServerPlayer player, T packetHandler) {
		final FriendlyByteBuf newPacket = new FriendlyByteBuf(Unpooled.buffer());
		newPacket.writeUtf(packetHandler.getClass().getName());
		packetHandler.write(newPacket);
		MSDRegistry.sendToPlayer(player, PACKET_ID, newPacket);
	}

	public static <T extends PacketHandler> void sendPacketToServer(T packetHandler) {
		final FriendlyByteBuf newPacket = new FriendlyByteBuf(Unpooled.buffer());
		newPacket.writeUtf(packetHandler.getClass().getName());
		packetHandler.write(newPacket);
		MSDRegistryClient.sendToServer(PACKET_ID, newPacket);
	}
}

package top.mcmtr.mod.packet;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;
import top.mcmtr.core.serializer.JsonReader;
import top.mcmtr.core.serializer.SerializedDataBase;
import top.mcmtr.core.tool.Utilities;
import top.mcmtr.mod.Init;

public abstract class MSDPacketRequestResponseBase extends PacketHandler {

	private final String content;

	public MSDPacketRequestResponseBase(FriendlyByteBuf packetBufferReceiver) {
		content = packetBufferReceiver.readUtf();
	}

	public MSDPacketRequestResponseBase(String content) {
		this.content = content;
	}

	@Override
	public void write(FriendlyByteBuf packetBufferSender) {
		packetBufferSender.writeUtf(content);
	}

	@Override
	public void runServer(MinecraftServer minecraftServer, ServerPlayer serverPlayer) {
		runServerOutbound((ServerLevel) serverPlayer.level(), serverPlayer);
	}

	@Override
	public final void runClient() {
		runClientInbound(new JsonReader(Utilities.parseJson(content)));
	}

	public final void runServerOutbound(ServerLevel serverLevel, @Nullable ServerPlayer serverPlayer) {
		Init.sendMessageC2S(getKey(), serverLevel.getServer(), serverLevel, getDataInstance(new JsonReader(Utilities.parseJson(content))), responseType() == ResponseType.NONE ? null : responseData -> {
			final JsonObject responseJson = Utilities.getJsonObjectFromData(responseData);
			if (responseType() == ResponseType.PLAYER) {
				if (serverPlayer != null) {
					MSDNetworking.sendPacketToClient(serverPlayer, getInstance(responseJson.toString()));
				}
			} else {
				serverLevel.getServer().getPlayerList().getPlayers().forEach(player -> MSDNetworking.sendPacketToClient(player, getInstance(responseJson.toString())));
			}
			runServerInbound(serverLevel, responseJson);
		}, SerializedDataBase.class);
	}

	protected abstract void runServerInbound(ServerLevel serverLevel, JsonObject jsonObject);

	protected abstract void runClientInbound(JsonReader jsonReader);

	protected abstract MSDPacketRequestResponseBase getInstance(String content);

	protected abstract SerializedDataBase getDataInstance(JsonReader jsonReader);

	protected abstract String getKey();

	protected abstract ResponseType responseType();

	protected enum ResponseType {
		NONE,
		PLAYER,
		ALL
	}
}

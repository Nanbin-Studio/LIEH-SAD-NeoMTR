package top.mcmtr.mod.packet;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import top.mcmtr.core.operation.MSDDataRequest;
import top.mcmtr.core.operation.MSDDataResponse;
import top.mcmtr.core.serializer.JsonReader;
import top.mcmtr.core.serializer.SerializedDataBase;
import top.mcmtr.core.servlet.OperationType;
import top.mcmtr.core.tool.Utilities;
import top.mcmtr.mod.client.MSDMinecraftClientData;

public final class MSDPacketRequestData extends MSDPacketRequestResponseBase {

	public MSDPacketRequestData(FriendlyByteBuf packetBufferReceiver) {
		super(packetBufferReceiver);
	}

	public MSDPacketRequestData(MSDDataRequest dataRequest) {
		super(Utilities.getJsonObjectFromData(dataRequest).toString());
	}

	public MSDPacketRequestData(String content) {
		super(content);
	}

	@Override
	protected void runServerInbound(ServerLevel serverLevel, JsonObject jsonObject) {
	}

	@Override
	protected void runClientInbound(JsonReader jsonReader) {
		new MSDDataResponse(jsonReader, MSDMinecraftClientData.getInstance()).write();
	}

	@Override
	protected MSDPacketRequestResponseBase getInstance(String content) {
		return new MSDPacketRequestData(content);
	}

	@Override
	protected SerializedDataBase getDataInstance(JsonReader jsonReader) {
		return new MSDDataRequest(jsonReader);
	}

	@Override
	protected String getKey() {
		return OperationType.GET_DATA;
	}

	@Override
	protected ResponseType responseType() {
		return ResponseType.PLAYER;
	}
}

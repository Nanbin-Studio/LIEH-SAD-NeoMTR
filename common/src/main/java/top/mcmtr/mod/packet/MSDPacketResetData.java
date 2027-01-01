package top.mcmtr.mod.packet;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import top.mcmtr.core.operation.MSDResetDataRequest;
import top.mcmtr.core.operation.MSDResetDataResponse;
import top.mcmtr.core.serializer.JsonReader;
import top.mcmtr.core.serializer.SerializedDataBase;
import top.mcmtr.core.servlet.OperationType;
import top.mcmtr.core.tool.Utilities;
import top.mcmtr.mod.client.MSDMinecraftClientData;

public final class MSDPacketResetData extends MSDPacketRequestResponseBase {

	public MSDPacketResetData(FriendlyByteBuf packetBufferReceiver) {
		super(packetBufferReceiver);
	}

	public MSDPacketResetData(MSDResetDataRequest resetDataRequest) {
		super(Utilities.getJsonObjectFromData(resetDataRequest).toString());
	}

	public MSDPacketResetData(String content) {
		super(content);
	}

	@Override
	protected void runServerInbound(ServerLevel serverLevel, JsonObject jsonObject) {
	}

	@Override
	protected void runClientInbound(JsonReader jsonReader) {
		new MSDResetDataResponse(jsonReader, MSDMinecraftClientData.getInstance()).write();
	}

	@Override
	protected MSDPacketRequestResponseBase getInstance(String content) {
		return new MSDPacketResetData(content);
	}

	@Override
	protected SerializedDataBase getDataInstance(JsonReader jsonReader) {
		return new MSDResetDataRequest(jsonReader, MSDMinecraftClientData.getInstance());
	}

	@Override
	protected String getKey() {
		return OperationType.RESET_DATA;
	}

	@Override
	protected ResponseType responseType() {
		return ResponseType.ALL;
	}
}

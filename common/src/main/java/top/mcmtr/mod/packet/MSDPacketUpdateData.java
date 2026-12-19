package top.mcmtr.mod.packet;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import top.mcmtr.core.data.Catenary;
import top.mcmtr.core.data.RigidCatenary;
import top.mcmtr.core.operation.MSDUpdateDataRequest;
import top.mcmtr.core.operation.MSDUpdateDataResponse;
import top.mcmtr.core.serializer.JsonReader;
import top.mcmtr.core.serializer.SerializedDataBase;
import top.mcmtr.core.servlet.OperationType;
import top.mcmtr.core.tool.Utilities;
import top.mcmtr.mod.client.MSDMinecraftClientData;

public final class MSDPacketUpdateData extends MSDPacketRequestResponseBase {

	public MSDPacketUpdateData(FriendlyByteBuf packetBufferReceiver) {
		super(packetBufferReceiver);
	}

	public MSDPacketUpdateData(MSDUpdateDataRequest updateDataRequest) {
		super(Utilities.getJsonObjectFromData(updateDataRequest).toString());
	}

	public MSDPacketUpdateData(String content) {
		super(content);
	}

	@Override
	protected void runServerInbound(ServerLevel serverLevel, JsonObject jsonObject) {
	}

	@Override
	protected void runClientInbound(JsonReader jsonReader) {
		new MSDUpdateDataResponse(jsonReader, MSDMinecraftClientData.getInstance()).write();
	}

	@Override
	protected MSDPacketRequestResponseBase getInstance(String content) {
		return new MSDPacketUpdateData(content);
	}

	@Override
	protected SerializedDataBase getDataInstance(JsonReader jsonReader) {
		return new MSDUpdateDataRequest(jsonReader, MSDMinecraftClientData.getInstance());
	}

	@Override
	protected String getKey() {
		return OperationType.UPDATE_DATA;
	}

	@Override
	protected ResponseType responseType() {
		return ResponseType.ALL;
	}

	public static void sendDirectlyToServerCatenary(ServerLevel serverLevel, Catenary catenary) {
		new MSDPacketUpdateData(new MSDUpdateDataRequest(MSDMinecraftClientData.getInstance()).addCatenary(catenary)).runServerOutbound(serverLevel, null);
	}

	public static void sendDirectlyToServerRigidCatenary(ServerLevel serverLevel, RigidCatenary rigidCatenary) {
		new MSDPacketUpdateData(new MSDUpdateDataRequest(MSDMinecraftClientData.getInstance()).addRigidCatenary(rigidCatenary)).runServerOutbound(serverLevel, null);
	}
}

package top.mcmtr.mod.packet;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import top.mcmtr.core.data.Position;
import top.mcmtr.core.operation.MSDDeleteDataRequest;
import top.mcmtr.core.operation.MSDDeleteDataResponse;
import top.mcmtr.core.serializer.JsonReader;
import top.mcmtr.core.serializer.SerializedDataBase;
import top.mcmtr.core.servlet.OperationType;
import top.mcmtr.core.tool.Utilities;
import top.mcmtr.mod.blocks.BlockNodeBase;
import top.mcmtr.mod.client.MSDMinecraftClientData;

public final class MSDPacketDeleteData extends MSDPacketRequestResponseBase {

	public MSDPacketDeleteData(FriendlyByteBuf packetBufferReceiver) {
		super(packetBufferReceiver);
	}

	public MSDPacketDeleteData(MSDDeleteDataRequest deleteDataRequest) {
		super(Utilities.getJsonObjectFromData(deleteDataRequest).toString());
	}

	public MSDPacketDeleteData(String content) {
		super(content);
	}

	@Override
	protected void runServerInbound(ServerLevel serverLevel, JsonObject jsonObject) {
		new MSDDeleteDataResponse(new JsonReader(jsonObject)).iterateCatenaryNodePosition(position -> BlockNodeBase.resetCatenaryNode(serverLevel, new net.minecraft.core.BlockPos((int) position.getX(), (int) position.getY(), (int) position.getZ())));
	}

	@Override
	protected void runClientInbound(JsonReader jsonReader) {
		new MSDDeleteDataResponse(jsonReader).write(MSDMinecraftClientData.getInstance());
	}

	@Override
	protected MSDPacketRequestResponseBase getInstance(String content) {
		return new MSDPacketDeleteData(content);
	}

	@Override
	protected SerializedDataBase getDataInstance(JsonReader jsonReader) {
		return new MSDDeleteDataRequest(jsonReader);
	}

	@Override
	protected String getKey() {
		return OperationType.DELETE_DATA;
	}

	@Override
	protected ResponseType responseType() {
		return ResponseType.ALL;
	}

	public static void sendDirectlyToServerCatenaryNodePosition(ServerLevel serverLevel, Position catenaryNodePosition) {
		new MSDPacketDeleteData(new MSDDeleteDataRequest().addCatenaryNodePosition(catenaryNodePosition)).runServerOutbound(serverLevel, null);
	}

	public static void sendDirectlyToServerCatenaryId(ServerLevel serverLevel, String catenaryId) {
		new MSDPacketDeleteData(new MSDDeleteDataRequest().addCatenaryId(catenaryId)).runServerOutbound(serverLevel, null);
	}

	public static void sendDirectlyToServerRigidCatenaryId(ServerLevel serverLevel, String rigidCatenaryId) {
		new MSDPacketDeleteData(new MSDDeleteDataRequest().addRigidCatenaryId(rigidCatenaryId)).runServerOutbound(serverLevel, null);
	}
}

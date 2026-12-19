package top.mcmtr.mod.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public final class MSDPacketOpenCatenaryWithModelScreen extends PacketHandler {

	private final BlockPos blockPos;
	private final boolean isConnected;

	public MSDPacketOpenCatenaryWithModelScreen(FriendlyByteBuf packetBufferReceiver) {
		blockPos = BlockPos.of(packetBufferReceiver.readLong());
		isConnected = packetBufferReceiver.readBoolean();
	}

	public MSDPacketOpenCatenaryWithModelScreen(BlockPos blockPos, boolean isConnected) {
		this.blockPos = blockPos;
		this.isConnected = isConnected;
	}

	@Override
	public void write(FriendlyByteBuf packetBufferSender) {
		packetBufferSender.writeLong(blockPos.asLong());
		packetBufferSender.writeBoolean(isConnected);
	}

	@Override
	public void runClient() {
		MSDClientPacketHelper.openCatenaryWithModelScreen(blockPos, isConnected);
	}
}

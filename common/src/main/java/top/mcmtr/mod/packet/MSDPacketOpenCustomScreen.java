package top.mcmtr.mod.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public class MSDPacketOpenCustomScreen extends PacketHandler {

	private final BlockPos blockPos;
	private final int maxArrivals;

	public MSDPacketOpenCustomScreen(FriendlyByteBuf packetBufferReceiver) {
		blockPos = BlockPos.of(packetBufferReceiver.readLong());
		maxArrivals = packetBufferReceiver.readInt();
	}

	public MSDPacketOpenCustomScreen(BlockPos blockPos, int maxArrivals) {
		this.blockPos = blockPos;
		this.maxArrivals = maxArrivals;
	}

	@Override
	public void write(FriendlyByteBuf packetBufferSender) {
		packetBufferSender.writeLong(blockPos.asLong());
		packetBufferSender.writeInt(maxArrivals);
	}

	@Override
	public void runClient() {
		MSDClientPacketHelper.openCustomTextScreen(blockPos, maxArrivals);
	}
}

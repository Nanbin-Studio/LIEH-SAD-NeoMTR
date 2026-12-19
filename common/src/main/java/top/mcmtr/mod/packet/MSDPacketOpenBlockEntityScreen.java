package top.mcmtr.mod.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public final class MSDPacketOpenBlockEntityScreen extends PacketHandler {

	private final BlockPos blockPos;

	public MSDPacketOpenBlockEntityScreen(FriendlyByteBuf packetBufferReceiver) {
		blockPos = BlockPos.of(packetBufferReceiver.readLong());
	}

	public MSDPacketOpenBlockEntityScreen(BlockPos blockPos) {
		this.blockPos = blockPos;
	}

	@Override
	public void write(FriendlyByteBuf packetBufferSender) {
		packetBufferSender.writeLong(blockPos.asLong());
	}

	@Override
	public void runClient() {
		MSDClientPacketHelper.openMSDBlockEntityScreen(blockPos);
	}
}

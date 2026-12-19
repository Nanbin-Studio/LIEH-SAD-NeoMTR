package top.mcmtr.mod.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import top.mcmtr.core.data.OffsetPosition;
import top.mcmtr.mod.blocks.BlockCatenaryNode;

public final class MSDPacketUpdateCatenaryNode extends PacketHandler {

	private final BlockPos blockPos;
	private final OffsetPosition offsetPosition;

	public MSDPacketUpdateCatenaryNode(FriendlyByteBuf packetBufferReceiver) {
		blockPos = BlockPos.of(packetBufferReceiver.readLong());
		offsetPosition = new OffsetPosition(packetBufferReceiver.readDouble(), packetBufferReceiver.readDouble(), packetBufferReceiver.readDouble());
	}

	public MSDPacketUpdateCatenaryNode(BlockPos blockPos, OffsetPosition offsetPosition) {
		this.blockPos = blockPos;
		this.offsetPosition = offsetPosition;
	}

	@Override
	public void write(FriendlyByteBuf packetBufferSender) {
		packetBufferSender.writeLong(blockPos.asLong());
		packetBufferSender.writeDouble(offsetPosition.getX());
		packetBufferSender.writeDouble(offsetPosition.getY());
		packetBufferSender.writeDouble(offsetPosition.getZ());
	}

	@Override
	public void runServer(MinecraftServer minecraftServer, ServerPlayer serverPlayer) {
		final BlockEntity blockEntity = serverPlayer.level().getBlockEntity(blockPos);
		if (blockEntity instanceof BlockCatenaryNode.BlockCatenaryNodeEntity) {
			((BlockCatenaryNode.BlockCatenaryNodeEntity) blockEntity).setOffsetPosition(offsetPosition);
		}
	}
}

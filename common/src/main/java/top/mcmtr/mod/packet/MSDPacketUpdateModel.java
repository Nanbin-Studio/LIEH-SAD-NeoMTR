package top.mcmtr.mod.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import top.mcmtr.core.data.OffsetPosition;
import top.mcmtr.mod.blocks.BlockCatenaryWithModel;

public final class MSDPacketUpdateModel extends PacketHandler {

	private final BlockPos blockPos;
	private final OffsetPosition offsetPosition;
	private final OffsetPosition rotationPosition;

	public MSDPacketUpdateModel(FriendlyByteBuf packetBufferReceiver) {
		blockPos = BlockPos.of(packetBufferReceiver.readLong());
		offsetPosition = new OffsetPosition(packetBufferReceiver.readDouble(), packetBufferReceiver.readDouble(), packetBufferReceiver.readDouble());
		rotationPosition = new OffsetPosition(packetBufferReceiver.readDouble(), packetBufferReceiver.readDouble(), packetBufferReceiver.readDouble());
	}

	public MSDPacketUpdateModel(BlockPos blockPos, OffsetPosition offsetPosition, OffsetPosition rotationPosition) {
		this.blockPos = blockPos;
		this.offsetPosition = offsetPosition;
		this.rotationPosition = rotationPosition;
	}

	@Override
	public void write(FriendlyByteBuf packetBufferSender) {
		packetBufferSender.writeLong(blockPos.asLong());
		packetBufferSender.writeDouble(offsetPosition.getX());
		packetBufferSender.writeDouble(offsetPosition.getY());
		packetBufferSender.writeDouble(offsetPosition.getZ());
		packetBufferSender.writeDouble(rotationPosition.getX());
		packetBufferSender.writeDouble(rotationPosition.getY());
		packetBufferSender.writeDouble(rotationPosition.getZ());
	}

	@Override
	public void runServer(MinecraftServer minecraftServer, ServerPlayer serverPlayer) {
		final BlockEntity blockEntity = serverPlayer.level().getBlockEntity(blockPos);
		if (blockEntity instanceof BlockCatenaryWithModel.BlockCatenaryWithModelEntity) {
			((BlockCatenaryWithModel.BlockCatenaryWithModelEntity) blockEntity).setOffsetPosition(offsetPosition, rotationPosition);
		}
	}
}

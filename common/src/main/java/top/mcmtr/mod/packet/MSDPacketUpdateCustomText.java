package top.mcmtr.mod.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import top.mcmtr.mod.blocks.BlockCustomTextBase;

public class MSDPacketUpdateCustomText extends PacketHandler {

	private final BlockPos blockPos;
	private final String[] messages;

	public MSDPacketUpdateCustomText(FriendlyByteBuf packetBufferReceiver) {
		blockPos = BlockPos.of(packetBufferReceiver.readLong());
		final int length = packetBufferReceiver.readInt();
		messages = new String[length];
		for (int i = 0; i < length; i++) {
			messages[i] = packetBufferReceiver.readUtf();
		}
	}

	public MSDPacketUpdateCustomText(BlockPos blockPos, String[] messages) {
		this.blockPos = blockPos;
		this.messages = messages;
	}

	@Override
	public void write(FriendlyByteBuf packetBufferSender) {
		packetBufferSender.writeLong(blockPos.asLong());
		packetBufferSender.writeInt(messages.length);
		for (final String message : messages) {
			packetBufferSender.writeUtf(message == null ? "" : message);
		}
	}

	@Override
	public void runServer(MinecraftServer minecraftServer, ServerPlayer serverPlayer) {
		final BlockEntity blockEntity = serverPlayer.level().getBlockEntity(blockPos);
		if (blockEntity instanceof BlockCustomTextBase.BlockCustomTextEntity) {
			((BlockCustomTextBase.BlockCustomTextEntity) blockEntity).setMessages(messages);
		}
	}
}

package top.mcmtr.mod.items;

import it.unimi.dsi.fastutil.objects.ObjectObjectImmutablePair;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.context.UseOnContext;
import org.jspecify.annotations.Nullable;
import top.mcmtr.core.data.CatenaryType;
import top.mcmtr.core.data.Position;
import top.mcmtr.core.data.RigidCatenary;
import top.mcmtr.core.data.TwoPositionsBase;
import top.mcmtr.core.tool.Angle;
import top.mcmtr.mod.blocks.BlockNodeBase;
import top.mcmtr.mod.blocks.BlockRigidCatenaryNode;
import top.mcmtr.mod.packet.MSDPacketDeleteData;
import top.mcmtr.mod.packet.MSDPacketUpdateData;

public final class ItemRigidCatenaryConnector extends ItemBlockClickingBase {

	public ItemRigidCatenaryConnector(Properties properties, boolean isConnector) {
		super(properties, isConnector, CatenaryType.RIGID_CATENARY);
	}

	@Override
	protected void onConnect(Level world, ItemStack stack, BlockState stateStart, BlockState stateEnd, BlockPos posStart, BlockPos posEnd, @Nullable ServerPlayer player) {
		if (!(world instanceof ServerLevel)) {
			return;
		}

		final Position positionStart = new Position(posStart.getX(), posStart.getY(), posStart.getZ());
		final Position positionEnd = new Position(posEnd.getX(), posEnd.getY(), posEnd.getZ());
		if (RigidCatenary.verifyPosition(positionStart, positionEnd)) {
			final ObjectObjectImmutablePair<Angle, Angle> angles = getAngles(posStart, BlockRigidCatenaryNode.getAngle(stateStart), posEnd, BlockRigidCatenaryNode.getAngle(stateEnd));
			final RigidCatenary rigidCatenary = new RigidCatenary(positionStart, angles.left(), positionEnd, angles.right(), RigidCatenary.Shape.QUADRATIC, 0);
			world.setBlockAndUpdate(posStart, stateStart.setValue(BlockNodeBase.IS_CONNECTED, true));
			world.setBlockAndUpdate(posEnd, stateEnd.setValue(BlockNodeBase.IS_CONNECTED, true));
			MSDPacketUpdateData.sendDirectlyToServerRigidCatenary((ServerLevel) world, rigidCatenary);
		}
	}

	@Override
	protected void onRemove(Level world, BlockPos posStart, BlockPos posEnd, @Nullable ServerPlayer player) {
		if (world instanceof ServerLevel) {
			MSDPacketDeleteData.sendDirectlyToServerRigidCatenaryId((ServerLevel) world, TwoPositionsBase.getHexId(new Position(posStart.getX(), posStart.getY(), posStart.getZ()), new Position(posEnd.getX(), posEnd.getY(), posEnd.getZ())));
		}
	}

	@Override
	protected boolean clickCondition(UseOnContext context) {
		return context.getLevel().getBlockState(context.getClickedPos()).getBlock() instanceof BlockRigidCatenaryNode;
	}

	public static ObjectObjectImmutablePair<Angle, Angle> getAngles(BlockPos posStart, float angle1, BlockPos posEnd, float angle2) {
		final float angleDifference = (float) Math.toDegrees(Math.atan2(posEnd.getZ() - posStart.getZ(), posEnd.getX() - posStart.getX()));
		return new ObjectObjectImmutablePair<>(
				Angle.fromAngle(angle1 + (Angle.similarFacing(angleDifference, angle1) ? 0 : 180)),
				Angle.fromAngle(angle2 + (Angle.similarFacing(angleDifference, angle2) ? 180 : 0))
		);
	}
}

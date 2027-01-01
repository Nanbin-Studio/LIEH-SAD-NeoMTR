package top.mcmtr.mod.blocks;

import mtr.block.IBlock;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import top.mcmtr.core.data.Position;
import top.mcmtr.core.data.RigidCatenary;
import top.mcmtr.core.tool.Angle;
import top.mcmtr.mod.BlockEntityTypes;
import top.mcmtr.mod.client.MSDMinecraftClientData;
import top.mcmtr.mod.packet.MSDClientPacketHelper;
import top.mcmtr.mod.packet.MSDPacketDeleteData;

public final class BlockRigidCatenaryNode extends BlockNodeBase {

	public static final BooleanProperty FACING = BooleanProperty.create("facing");
	public static final BooleanProperty IS_22_5 = BooleanProperty.create("is_22_5");
	public static final BooleanProperty IS_45 = BooleanProperty.create("is_45");

	public BlockRigidCatenaryNode(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(IS_CONNECTED, false).setValue(FACING, false).setValue(IS_22_5, false).setValue(IS_45, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(IS_CONNECTED);
		builder.add(FACING);
		builder.add(IS_22_5);
		builder.add(IS_45);
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state;
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		final int quadrant = Angle.getQuadrant(ctx.getHorizontalDirection().toYRot(), true);
		return defaultBlockState().setValue(FACING, quadrant % 8 >= 4).setValue(IS_45, quadrant % 4 >= 2).setValue(IS_22_5, quadrant % 2 >= 1).setValue(IS_CONNECTED, false);
	}

	@Override
	public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
		if (world instanceof ServerLevel) {
			MSDPacketDeleteData.sendDirectlyToServerCatenaryNodePosition((ServerLevel) world, new Position(pos.getX(), pos.getY(), pos.getZ()));
		}
		return super.playerWillDestroy(world, pos, state, player);
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult blockHitResult) {
		if (world.isClientSide() && player.isHolding(mtr.Items.BRUSH.get())) {
			final RigidCatenary rigidCatenary = MSDMinecraftClientData.getInstance().getFacingRigidCatenary(pos);
			if (rigidCatenary == null) {
				return InteractionResult.FAIL;
			} else {
				MSDClientPacketHelper.openRigidCatenaryShapeModifierScreen(rigidCatenary.getHexId());
				return InteractionResult.SUCCESS;
			}
		} else {
			return InteractionResult.FAIL;
		}
	}

	public static float getAngle(BlockState state) {
		return (IBlock.getStatePropertySafe(state, FACING) ? 0 : 90) + (IBlock.getStatePropertySafe(state, IS_22_5) ? 22.5F : 0) + (IBlock.getStatePropertySafe(state, IS_45) ? 45 : 0);
	}

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new BlockRigidCatenaryNodeEntity(pos, state);
	}

	public static class BlockRigidCatenaryNodeEntity extends BlockNodeBaseEntity {

		public BlockRigidCatenaryNodeEntity(BlockPos pos, BlockState state) {
			super(BlockEntityTypes.RIGID_CATENARY_NODE.get(), pos, state);
		}
	}
}

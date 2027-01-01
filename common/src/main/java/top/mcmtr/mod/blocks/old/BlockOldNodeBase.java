package top.mcmtr.mod.blocks.old;

import top.mcmtr.mod.blocks.MSDTooltipProvider;

import mtr.block.IBlock;
import mtr.mappings.BlockDirectionalMapper;
import mtr.mappings.BlockEntityMapper;
import mtr.mappings.EntityBlockMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import top.mcmtr.core.data.Position;
import top.mcmtr.mod.blocks.BlockNodeBase;
import top.mcmtr.mod.packet.MSDPacketDeleteData;

import java.util.List;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

public abstract class BlockOldNodeBase extends BlockNodeBase implements MSDTooltipProvider {

	public static final EnumProperty<Direction> FACING_NORMAL = BlockStateProperties.FACING;

	public BlockOldNodeBase(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(IS_CONNECTED, false).setValue(FACING_NORMAL, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(IS_CONNECTED);
		builder.add(FACING_NORMAL);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING_NORMAL, ctx.getHorizontalDirection()).setValue(IS_CONNECTED, false);
	}

	@Override
	public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
		if (world instanceof ServerLevel) {
			MSDPacketDeleteData.sendDirectlyToServerCatenaryNodePosition((ServerLevel) world, new Position(pos.getX(), pos.getY(), pos.getZ()));
		}
		return super.playerWillDestroy(world, pos, state, player);
	}

	@Override
	public java.util.List<net.minecraft.network.chat.Component> getTooltips() {
		return MSDTooltipProvider.deprecated();
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		return Shapes.empty();
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		return Shapes.block();
	}
}

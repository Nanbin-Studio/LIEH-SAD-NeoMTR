package top.mcmtr.mod.blocks.old;

import top.mcmtr.mod.blocks.MSDTooltipProvider;

import mtr.block.behaviour.BlockItemDecorator;

import mtr.block.IBlock;
import mtr.mappings.BlockDirectionalMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockOldRailingStair extends BlockDirectionalMapper implements BlockItemDecorator, MSDTooltipProvider, IBlock {

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final IntegerProperty TYPE = IntegerProperty.create("type", 0, 5);

	private final boolean isMirror;
	private final int index;
	private final int metal;

	public BlockOldRailingStair(Properties properties, boolean isMirror, int index, int metal) {
		super(properties);
		this.isMirror = isMirror;
		this.index = index;
		this.metal = metal;
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(TYPE, index));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
		builder.add(TYPE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection()).setValue(TYPE, index);
	}

	@Override
	public java.util.List<net.minecraft.network.chat.Component> getTooltips() {
		final java.util.List<net.minecraft.network.chat.Component> tooltips = new java.util.ArrayList<>();
		if (isMirror) {
			tooltips.add(MSDTooltipProvider.gold("tooltip.msd.mirror"));
		}
		switch (metal) {
			case 0:
				tooltips.add(MSDTooltipProvider.gray("tooltip.msd.metal_iron"));
				break;
			case 1:
				tooltips.add(MSDTooltipProvider.gray("tooltip.msd.metal_glass"));
				break;
			default:
				break;
		}
		switch (index) {
			case 1:
				tooltips.add(MSDTooltipProvider.gray("tooltip.msd.part_start"));
				break;
			case 2:
				tooltips.add(MSDTooltipProvider.gray("tooltip.msd.part_middle"));
				break;
			case 3:
				tooltips.add(MSDTooltipProvider.gray("tooltip.msd.part_end"));
				break;
			case 4:
				tooltips.add(MSDTooltipProvider.gray("tooltip.msd.part_corner_1"));
				break;
			case 5:
				tooltips.add(MSDTooltipProvider.gray("tooltip.msd.part_corner_2"));
				break;
			default:
				break;
		}
		return tooltips;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		final Direction facing = IBlock.getStatePropertySafe(state, FACING);
		if (index == 4) {
			return isMirror
					? IBlock.getVoxelShapeByDirection(13, 0, 0, 16, 24, 3, facing)
					: IBlock.getVoxelShapeByDirection(0, 0, 0, 3, 24, 3, facing);
		}
		if (index == 5) {
			final VoxelShape voxelShape1;
			final VoxelShape voxelShape2;
			if (isMirror) {
				voxelShape1 = IBlock.getVoxelShapeByDirection(1, 0, 1, 16, 24, 3, facing);
				voxelShape2 = IBlock.getVoxelShapeByDirection(1, 0, 1, 3, 24, 16, facing);
			} else {
				voxelShape1 = IBlock.getVoxelShapeByDirection(0, 0, 1, 15, 24, 3, facing);
				voxelShape2 = IBlock.getVoxelShapeByDirection(13, 0, 1, 15, 24, 16, facing);
			}
			return Shapes.or(voxelShape1, voxelShape2);
		}
		return IBlock.getVoxelShapeByDirection(0, 0, 1, 16, 24, 3, facing);
	}
	@Override
	public void decorateBlockItem(net.minecraft.world.item.Item.Properties properties) {
		properties.overrideDescription("block.msd.railing_stair");
	}

}

package top.mcmtr.mod.blocks;

import mtr.block.behaviour.BlockItemDecorator;

import mtr.block.IBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockRailingStair extends BlockChangeModelBase implements BlockItemDecorator {

	private final boolean isMirror;

	public BlockRailingStair(Properties properties, boolean isMirror) {
		super(properties, 5);
		this.isMirror = isMirror;
	}

	@Override
	public java.util.List<net.minecraft.network.chat.Component> getTooltips() {
		final java.util.List<net.minecraft.network.chat.Component> tooltips = new java.util.ArrayList<>(super.getTooltips());
		if (isMirror) {
			tooltips.add(MSDTooltipProvider.gold("tooltip.msd.mirror"));
		}
		return tooltips;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		final int index = IBlock.getStatePropertySafe(state, TYPE);
		final net.minecraft.core.Direction facing = IBlock.getStatePropertySafe(state, FACING);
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

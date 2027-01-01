package top.mcmtr.mod.blocks;

import mtr.mappings.BlockDirectionalMapper;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import top.mcmtr.mod.DataComponentTypes;

public abstract class BlockChangeModelBase extends BlockDirectionalMapper implements MSDTooltipProvider {

	public static final IntegerProperty TYPE = IntegerProperty.create("type", 0, 5);

	private final int count;

	public BlockChangeModelBase(Properties properties, int maxModelNum) {
		super(properties);
		count = maxModelNum;
		registerDefaultState(defaultBlockState().setValue(FACING, net.minecraft.core.Direction.NORTH).setValue(TYPE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BlockStateProperties.HORIZONTAL_FACING);
		builder.add(TYPE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		final int index = ctx.getItemInHand().getOrDefault(DataComponentTypes.HOLD_NUM.get(), 0);
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection()).setValue(TYPE, index < count ? index : 0);
	}

	public int getCount() {
		return count;
	}

	@Override
	public java.util.List<net.minecraft.network.chat.Component> getTooltips() {
		return java.util.Collections.singletonList(MSDTooltipProvider.gold("tooltip.msd.model_count", count));
	}
}

package top.mcmtr.mod.items;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import top.mcmtr.mod.blocks.BlockChangeModelBase;

import java.util.function.Consumer;

public class ItemModelChangeStick extends Item {

	public ItemModelChangeStick(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		final Level world = context.getLevel();
		if (!world.isClientSide()) {
			final BlockPos pos = context.getClickedPos();
			final BlockState state = world.getBlockState(pos);
			if (state.getBlock() instanceof BlockChangeModelBase block) {
				final int value = state.getValue(BlockChangeModelBase.TYPE);
				final int count = block.getCount();
				world.setBlockAndUpdate(pos, state.setValue(BlockChangeModelBase.TYPE, value == count - 1 ? 0 : value + 1));
				return InteractionResult.SUCCESS_SERVER;
			}
		}
		return InteractionResult.FAIL;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
		tooltipAdder.accept(mtr.mappings.Text.translatable("tooltip.msd.can_change_model").setStyle(Style.EMPTY.withColor(ChatFormatting.GOLD)));
	}
}

package top.mcmtr.mod.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import top.mcmtr.mod.blocks.MSDTooltipProvider;

import java.util.function.Consumer;

public class MSDBlockItem extends BlockItem {

	public MSDBlockItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
		super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, tooltipFlag);
		if (getBlock() instanceof MSDTooltipProvider) {
			((MSDTooltipProvider) getBlock()).getTooltips().forEach(tooltipAdder);
		}
	}
}

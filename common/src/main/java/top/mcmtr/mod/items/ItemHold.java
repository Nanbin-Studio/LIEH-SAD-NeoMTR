package top.mcmtr.mod.items;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import top.mcmtr.mod.DataComponentTypes;
import top.mcmtr.mod.blocks.MSDTooltipProvider;

import java.util.function.Consumer;

public class ItemHold extends BlockItem {

	private final int maxCount;

	public ItemHold(Block block, Properties properties, int maxCount) {
		super(block, properties);
		this.maxCount = maxCount;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide()) {
			final ItemStack itemStack = player.getItemInHand(hand);
			final int current = itemStack.getOrDefault(DataComponentTypes.HOLD_NUM.get(), -1);
			final int next = current + 1 >= maxCount ? 0 : current + 1;
			itemStack.set(DataComponentTypes.HOLD_NUM.get(), next);
			// mirrored into the vanilla component so the item model (range_dispatch on custom_model_data) matches the selected model
			itemStack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(java.util.List.of((float) next), java.util.List.of(), java.util.List.of(), java.util.List.of()));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
		super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, tooltipFlag);
		if (getBlock() instanceof MSDTooltipProvider) {
			((MSDTooltipProvider) getBlock()).getTooltips().forEach(tooltipAdder);
		}
	}
}
